# Predictions and suggestions: design

Goal: tell each user, with evidence, **what they'll likely spend** and **which concrete changes would
save the most**. Everything runs in the backend with open-source code and no paid service. An LLM
(local first, see the AI chat plan) can later *explain* these results, but it never computes them.

## Layers

```
transactions (parsed, categorized, transfers linked)
        │
        ▼
1. Series:      SpendingSeriesService (ml/)              monthly income, spend, per-category; zero-filled
        │                                                transfers excluded, refunds netted, partial-month flag
        ▼
2. Forecasting: Forecaster interface + models            moving average, seasonal naive, Holt-Winters ...
                Backtester (rolling origin)              MAE / MAPE per series → pick best model per series
                → /api/predictions/spending              point forecast and range per category, next N months
        │
        ▼
3. Suggestions: SuggestionRule plugins                   e.g. category above own baseline, unused subscriptions,
                SuggestionEngine (rank)                  dining → groceries shift, budget pace, goal gap
                → /api/suggestions                       each: estimated ₹/month saving, confidence, evidence
                feedback (accepted / dismissed / done)   stored → later ranking or learning
        │
        ▼
4. Explanation (later): LLM / chat                      reads layers 1–3 through read-only tools
```

## Principles

- **Numbers come from code, not models that make things up.** Every suggestion carries its evidence
  (the series values, transactions or budget it's based on) and an estimated saving the user can check.
- **Measure before trusting.** Forecast models compete in a rolling-origin backtest on the user's own
  history, and the winner is chosen per series. With too little history (< 6 complete months),
  fall back to the simplest model and widen the range.
- **Partial months are not low months.** `SpendingHistory.lastMonthPartial` must be respected by
  forecasting (exclude it from training) and by rules (pro-rate it).
- **Explainable first, learned later.** Start with transparent statistics and rules. Collect
  accept/dismiss feedback from the start, so a learned ranker (or per-user weights) can be added once
  there's data.
- **Synthetic data for development.** `SyntheticLedger` (test sources) generates realistic fake bank and
  card statements with known ground truth. Use it for tests, demos and the dev cloud account; never
  real statements.

## Observability (required in each PR)

Same stack as the rest of the app (`deploy/observability`, Micrometer, GlitchTip):

| Signal | Where |
|---|---|
| `miser_forecast_runs_total{model,outcome}`, `miser_forecast_backtest_error{model,metric=mae\|mape}` (summary), `miser_forecast_model_selected_total{model}` | `MiserMetrics`, low-cardinality tags only (no user or category ids) |
| `miser_suggestions_generated_total{rule}`, `miser_suggestions_feedback_total{rule,action=accepted\|dismissed\|done}`, `miser_suggestions_estimated_saving_rupees{rule}` (summary) | `MiserMetrics` |
| Latency of `/api/predictions/**` and `/api/suggestions` | existing `http_server_requests` histograms |
| Grafana row "Predictions and suggestions": model mix, backtest error by model, acceptance rate by rule | `deploy/observability/grafana/dashboards/` |
| Alerts: forecast failures above 5%; a rule whose acceptance rate stays under 5% over 30 days (review or drop it) | `deploy/observability/prometheus/rules.yml` |
| Errors in model code | GlitchTip via the backend Sentry SDK (already scrubbed) |
| Structured log line per run (model, n months, error), **no amounts or user data** | ECS JSON logs → Loki |

CI: the backend Jenkinsfile (shared library `gradle_build`) runs the forecasting backtests and
suggestion tests on every PR; the synthetic ledger gives them reproducible data.

## Plan (one PR each)

1. `feat(ml-foundation)`: series service and endpoint, synthetic ledger, the `syntheticStatements`
   Gradle task, an end-to-end ground-truth test, and this doc.
2. `feat(forecasting)` (done): `Forecaster` interface; moving average, seasonal naive and Holt-Winters
   (additive) models; rolling-origin backtest with MAE/MAPE; per-series model selection; prediction
   ranges from backtest residuals; `GET /api/predictions/spending?months=3`.
3. `feat(suggestions)` (done): `SuggestionRule` interface, engine and ranking by expected saving × confidence;
   first rules (overspend vs own baseline, recurring payments with no recent use, delivery vs grocery
   shift, budget pace, goal gap); `GET /api/suggestions`; `POST /api/suggestions/{key}/feedback`
   (migration `V7`).
4. UI in the web and mobile apps, then the LLM explanation layer.

## Forecasting as built

Code: `forecast/` (`Forecaster` models, `Backtester`, `ModelSelector`, `ForecastMath`; pure functions) and
`service/impl/SpendingForecastServiceImpl` (service behind `GET /api/predictions/spending?months=1..12`).

- **Training data**: up to 36 complete months from the series service, starting at the first month
  with any activity. A partial current month is never trained on; it's the first forecast month.
- **Models**: `moving_average` (last 3 months), `seasonal_naive` (same month last year, needs 12
  months), `holt_winters` (additive, damped trend φ = 0.9, grid-searched α/β/γ, needs 24 months).
- **Backtest**: one-month-ahead forecasts at each of the last 6 months (at least 3). A model is a
  candidate only if it has enough history for 3 origins, so Holt-Winters joins at 27 months and
  seasonal naive at 15.
- **Selection**: lowest MAE wins per series; ties go to the simpler model.
- **Range**: 80% range = point ± the 80th percentile of the winner's backtest errors × √h, floored at 0.
- **Little history** (< 6 months): `fallback_average`, the 3-month average with a range of at least
  ±40%. No transactions at all: `no_data` with zeros.
- **Checked by** `ForecastingTest` (models, backtest, selection, ranges, failing model) and
  `SpendingForecastE2ETest`: 24 synthetic months uploaded through the real pipeline; months 25–27
  forecast within 15% on average with at least 2 of 3 actuals inside the range; another user sees
  nothing.

## Suggestions as built

Code: `suggestion/rules/` (the `SuggestionRule` implementations and `SuggestionEngine`; pure functions of a
`SuggestionContext`) and `service/impl/SuggestionServiceImpl` (context, feedback store, `GET /api/suggestions`,
`POST /api/suggestions/{key}/feedback` with `{"action": "ACCEPTED" | "DISMISSED" | "DONE"}`).

| Rule | Fires when | Estimated ₹/month | Confidence |
|---|---|---|---|
| `category_overspend` | last 3 complete months average ≥ 20% and ≥ ₹500 above the usual level: the median of the 6 months before, or the same 3 months last year if higher (so yearly festive spikes aren't flagged). Needs 9 months; skips Investment, Salary, Transfer | the excess over the usual level | 0.6 |
| `subscription_review` | an active monthly or quarterly recurring payment ≥ ₹100/month in Entertainment, Shopping, Travel, Education, Other or uncategorized (weekly charges and Food, like groceries, are habits, not subscriptions) | its monthly cost | 0.3 (usage is unknown) |
| `delivery_to_groceries` | food delivery (sub-category Delivery) averages ≥ ₹2,000 over the last 3 complete months | 30% of it (half the meals, home-cooked at ~40% of the price) | 0.5 |
| `budget_pace` | this month's budget is projected to be exceeded | the projected overrun | 0.8 |
| `goal_gap` | an active goal is off track for its date | the monthly amount it needs (money to redirect) | 0.7 |

- **Ranking**: saving × confidence, top 20. A rule that throws is skipped (and reported); the others
  still answer.
- **Feedback** (`suggestion_feedback`, migration V7): keyed by rule + subject. Dismissed and done
  suggestions are hidden for 90 days, then come back if they still apply; accepted ones stay with
  `status: ACCEPTED`. Feedback is only accepted for the user's current suggestions (else 404). It's
  included in the data export and deleted with the account.
- **Acceptance rate** for alerts and the dashboard = (accepted + done) / all feedback for the rule.
  "Shown" counts every time a suggestion is returned, so it isn't used as the denominator.

## Generating synthetic statements

```sh
cd moneyTracker
./gradlew syntheticStatements -Pmonths=18 -Pseed=42   # → build/synthetic/bank.csv, card.csv
```

Upload `bank.csv` to a bank account and `card.csv` to a credit card in the app.
