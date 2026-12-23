package com.miser.moneyTracker.service.impl;

import com.miser.moneyTracker.dto.response.ForecastAccuracy;
import com.miser.moneyTracker.dto.response.ForecastPoint;
import com.miser.moneyTracker.dto.response.MonthlySeries;
import com.miser.moneyTracker.dto.response.SeriesForecast;
import com.miser.moneyTracker.dto.response.SpendingForecast;
import com.miser.moneyTracker.dto.response.SpendingHistory;
import com.miser.moneyTracker.forecast.ModelSelector;
import com.miser.moneyTracker.metrics.MiserMetrics;
import com.miser.moneyTracker.model.BacktestScore;
import com.miser.moneyTracker.model.ModelRun;
import com.miser.moneyTracker.model.SeriesPrediction;
import com.miser.moneyTracker.service.CurrentUserService;
import com.miser.moneyTracker.service.SpendingForecastService;
import com.miser.moneyTracker.service.SpendingSeriesService;
import com.miser.moneyTracker.util.MoneyUtils;

import io.micrometer.core.annotation.Timed;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Timed(value = "miser.query", description = "Service method latency (reads and reports)")
@Slf4j
@Service
@RequiredArgsConstructor
public class SpendingForecastServiceImpl implements SpendingForecastService {

    private final SpendingSeriesService spendingSeriesService;
    private final MiserMetrics metrics;
    private final CurrentUserService currentUserService;
    private final ModelSelector selector = new ModelSelector();

    @Transactional(readOnly = true)
    @Override
    public SpendingForecast forecast(int horizon) {
        return forecast(currentUserService.getCurrentUserId(), horizon, LocalDate.now());
    }

    @Transactional(readOnly = true)
    @Override
    public SpendingForecast forecast(long userId, int horizon, LocalDate today) {
        if (horizon < 1 || horizon > 12) throw new IllegalArgumentException("horizon must be between 1 and 12");
        SpendingHistory history = spendingSeriesService.history(userId, TRAINING_MONTHS, today);
        // Train on complete months only, starting at the first month with any activity
        // (leading empty months are "before the user's statements", not zero spend).
        int complete = history.completeMonths();
        int first = -1;
        for (int i = 0; i < complete; i++) {
            if (history.income().values().get(i) != 0.0 || history.expense().values().get(i) != 0.0) {
                first = i;
                break;
            }
        }
        // Training months are [trainFrom, complete); empty when there is no activity.
        int trainFrom = first == -1 ? complete : first;
        // The training window is 36 months, so there is always at least one complete month.
        YearMonth nextMonth = history.income().months().get(complete - 1).plusMonths(1);
        List<YearMonth> horizonMonths = new ArrayList<>();
        for (int i = 0; i < horizon; i++) horizonMonths.add(nextMonth.plusMonths(i));

        Map<String, Integer> models = new LinkedHashMap<>();
        boolean trained = first != -1;
        SeriesForecast income = predict(history.income(), trainFrom, complete, horizon, horizonMonths, models);
        SeriesForecast expense = predict(history.expense(), trainFrom, complete, horizon, horizonMonths, models);
        List<SeriesForecast> categories = new ArrayList<>();
        for (MonthlySeries c : history.categories()) {
            categories.add(predict(c, trainFrom, complete, horizon, horizonMonths, models));
        }
        SpendingForecast result = SpendingForecast.builder()
                .trainedFrom(trained ? history.income().months().get(trainFrom) : null)
                .trainedTo(trained ? history.income().months().get(complete - 1) : null)
                .historyMonths(complete - trainFrom)
                .lastMonthPartial(history.lastMonthPartial())
                .income(income)
                .expense(expense)
                .categories(categories)
                .build();
        // One line per request: shape only, never amounts or category names.
        log.info("Spending forecast: {} series, {} months of history, models {}",
                2 + result.categories().size(), result.historyMonths(), new TreeMap<>(models));
        return result;
    }

    private SeriesForecast predict(MonthlySeries s, int trainFrom, int trainTo, int horizon,
                                   List<YearMonth> horizonMonths, Map<String, Integer> models) {
        double[] y = new double[trainTo - trainFrom];
        for (int i = trainFrom; i < trainTo; i++) y[i - trainFrom] = s.values().get(i);
        SeriesPrediction p = selector.predict(y, horizon);
        for (ModelRun run : p.runs()) {
            metrics.forecastRun(run.model(), run.ok() ? "ok" : "failed");
            if (run.score() != null) {
                metrics.forecastBacktestError(run.model(), run.score().mae(), run.score().mape());
            }
            if (run.error() != null) log.error("Forecast model {} failed", run.model(), run.error());
        }
        metrics.forecastModelSelected(p.model());
        models.merge(p.model(), 1, Integer::sum);
        List<ForecastPoint> points = new ArrayList<>();
        for (int h = 0; h < horizonMonths.size(); h++) {
            points.add(new ForecastPoint(horizonMonths.get(h), money(p.values().get(h)), money(p.low().get(h)),
                    money(p.high().get(h))));
        }
        return SeriesForecast.builder()
                .key(s.key())
                .label(s.label())
                .categoryId(s.categoryId())
                .model(p.model())
                .historyMonths(y.length)
                .accuracy(accuracy(p.score()))
                .points(points)
                .build();
    }

    private static ForecastAccuracy accuracy(BacktestScore score) {
        if (score == null) return null;
        return new ForecastAccuracy(money(score.mae()),
                score.mape() == null ? null : BigDecimal.valueOf(score.mape()).setScale(1, RoundingMode.HALF_UP),
                score.origins());
    }

    /** Kotlin's {@code Double.toBigDecimal()} (the double's decimal string) rounded to paise. */
    private static BigDecimal money(double value) {
        return MoneyUtils.money(BigDecimal.valueOf(value));
    }
}
