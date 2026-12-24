import 'package:miser_api/src/model/account_response.dart';
import 'package:miser_api/src/model/bank.dart';
import 'package:miser_api/src/model/brand_spend.dart';
import 'package:miser_api/src/model/budget_request.dart';
import 'package:miser_api/src/model/budget_response.dart';
import 'package:miser_api/src/model/budget_status.dart';
import 'package:miser_api/src/model/cashflow.dart';
import 'package:miser_api/src/model/category.dart';
import 'package:miser_api/src/model/category_breakdown.dart';
import 'package:miser_api/src/model/category_change.dart';
import 'package:miser_api/src/model/category_comparison.dart';
import 'package:miser_api/src/model/category_line.dart';
import 'package:miser_api/src/model/category_spend.dart';
import 'package:miser_api/src/model/change.dart';
import 'package:miser_api/src/model/client_config.dart';
import 'package:miser_api/src/model/contribution_request.dart';
import 'package:miser_api/src/model/create_account_request.dart';
import 'package:miser_api/src/model/create_credit_card_request.dart';
import 'package:miser_api/src/model/create_goal_request.dart';
import 'package:miser_api/src/model/credit_card_response.dart';
import 'package:miser_api/src/model/evidence.dart';
import 'package:miser_api/src/model/feedback_request.dart';
import 'package:miser_api/src/model/feedback_response.dart';
import 'package:miser_api/src/model/forecast_accuracy.dart';
import 'package:miser_api/src/model/forecast_point.dart';
import 'package:miser_api/src/model/goal_eta.dart';
import 'package:miser_api/src/model/goal_response.dart';
import 'package:miser_api/src/model/health_item.dart';
import 'package:miser_api/src/model/health_label_request.dart';
import 'package:miser_api/src/model/health_label_response.dart';
import 'package:miser_api/src/model/health_spending.dart';
import 'package:miser_api/src/model/me_response.dart';
import 'package:miser_api/src/model/merchant_spend.dart';
import 'package:miser_api/src/model/method_spend.dart';
import 'package:miser_api/src/model/month_source_spend.dart';
import 'package:miser_api/src/model/monthly_by_source.dart';
import 'package:miser_api/src/model/monthly_flow.dart';
import 'package:miser_api/src/model/monthly_series.dart';
import 'package:miser_api/src/model/networth.dart';
import 'package:miser_api/src/model/one_off.dart';
import 'package:miser_api/src/model/page_transaction_response.dart';
import 'package:miser_api/src/model/pageable_object.dart';
import 'package:miser_api/src/model/payee_rule_preview.dart';
import 'package:miser_api/src/model/payee_rule_request.dart';
import 'package:miser_api/src/model/payee_rule_response.dart';
import 'package:miser_api/src/model/payee_rule_result.dart';
import 'package:miser_api/src/model/period_comparison_response.dart';
import 'package:miser_api/src/model/period_point.dart';
import 'package:miser_api/src/model/period_totals.dart';
import 'package:miser_api/src/model/projected_month.dart';
import 'package:miser_api/src/model/reconciliation_result.dart';
import 'package:miser_api/src/model/recurring_payment.dart';
import 'package:miser_api/src/model/scenario.dart';
import 'package:miser_api/src/model/series_forecast.dart';
import 'package:miser_api/src/model/sort_object.dart';
import 'package:miser_api/src/model/source_month_spend.dart';
import 'package:miser_api/src/model/source_usage.dart';
import 'package:miser_api/src/model/spend_source.dart';
import 'package:miser_api/src/model/spending_breakdown.dart';
import 'package:miser_api/src/model/spending_forecast.dart';
import 'package:miser_api/src/model/spending_history.dart';
import 'package:miser_api/src/model/statement_response.dart';
import 'package:miser_api/src/model/store_links.dart';
import 'package:miser_api/src/model/sub_category.dart';
import 'package:miser_api/src/model/sub_category_comparison.dart';
import 'package:miser_api/src/model/sub_category_spend.dart';
import 'package:miser_api/src/model/suggestion.dart';
import 'package:miser_api/src/model/summary.dart';
import 'package:miser_api/src/model/timeline.dart';
import 'package:miser_api/src/model/timeline_bucket.dart';
import 'package:miser_api/src/model/tip.dart';
import 'package:miser_api/src/model/transaction_response.dart';
import 'package:miser_api/src/model/update_account_request.dart';
import 'package:miser_api/src/model/update_credit_card_request.dart';
import 'package:miser_api/src/model/update_goal_request.dart';
import 'package:miser_api/src/model/update_transaction_category_request.dart';
import 'package:miser_api/src/model/upi_handle.dart';
import 'package:miser_api/src/model/upi_id_request.dart';
import 'package:miser_api/src/model/upi_id_response.dart';
import 'package:miser_api/src/model/upi_source_spend.dart';
import 'package:miser_api/src/model/what_if_request.dart';
import 'package:miser_api/src/model/what_if_response.dart';

final _regList = RegExp(r'^List<(.*)>$');
final _regSet = RegExp(r'^Set<(.*)>$');
final _regMap = RegExp(r'^Map<String,(.*)>$');

  ReturnType deserialize<ReturnType, BaseType>(dynamic value, String targetType, {bool growable= true}) {
      switch (targetType) {
        case 'String':
          return '$value' as ReturnType;
        case 'int':
          return (value is int ? value : int.parse('$value')) as ReturnType;
        case 'bool':
          if (value is bool) {
            return value as ReturnType;
          }
          final valueString = '$value'.toLowerCase();
          return (valueString == 'true' || valueString == '1') as ReturnType;
        case 'double':
          return (value is double ? value : double.parse('$value')) as ReturnType;
        case 'AccountResponse':
          return AccountResponse.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'Bank':
          return Bank.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'BrandSpend':
          return BrandSpend.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'BudgetRequest':
          return BudgetRequest.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'BudgetResponse':
          return BudgetResponse.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'BudgetStatus':
          return BudgetStatus.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'Cashflow':
          return Cashflow.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'Category':
          return Category.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'CategoryBreakdown':
          return CategoryBreakdown.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'CategoryChange':
          return CategoryChange.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'CategoryComparison':
          return CategoryComparison.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'CategoryLine':
          return CategoryLine.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'CategorySpend':
          return CategorySpend.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'Change':
          return Change.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'ClientConfig':
          return ClientConfig.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'ContributionRequest':
          return ContributionRequest.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'CreateAccountRequest':
          return CreateAccountRequest.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'CreateCreditCardRequest':
          return CreateCreditCardRequest.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'CreateGoalRequest':
          return CreateGoalRequest.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'CreditCardResponse':
          return CreditCardResponse.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'Evidence':
          return Evidence.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'FeedbackRequest':
          return FeedbackRequest.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'FeedbackResponse':
          return FeedbackResponse.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'ForecastAccuracy':
          return ForecastAccuracy.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'ForecastPoint':
          return ForecastPoint.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'GoalEta':
          return GoalEta.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'GoalResponse':
          return GoalResponse.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'HealthItem':
          return HealthItem.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'HealthLabelRequest':
          return HealthLabelRequest.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'HealthLabelResponse':
          return HealthLabelResponse.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'HealthSpending':
          return HealthSpending.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'MeResponse':
          return MeResponse.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'MerchantSpend':
          return MerchantSpend.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'MethodSpend':
          return MethodSpend.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'MonthSourceSpend':
          return MonthSourceSpend.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'MonthlyBySource':
          return MonthlyBySource.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'MonthlyFlow':
          return MonthlyFlow.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'MonthlySeries':
          return MonthlySeries.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'Networth':
          return Networth.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'OneOff':
          return OneOff.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'PageTransactionResponse':
          return PageTransactionResponse.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'PageableObject':
          return PageableObject.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'PayeeRulePreview':
          return PayeeRulePreview.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'PayeeRuleRequest':
          return PayeeRuleRequest.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'PayeeRuleResponse':
          return PayeeRuleResponse.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'PayeeRuleResult':
          return PayeeRuleResult.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'PeriodComparisonResponse':
          return PeriodComparisonResponse.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'PeriodPoint':
          return PeriodPoint.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'PeriodTotals':
          return PeriodTotals.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'ProjectedMonth':
          return ProjectedMonth.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'ReconciliationResult':
          return ReconciliationResult.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'RecurringPayment':
          return RecurringPayment.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'Scenario':
          return Scenario.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'SeriesForecast':
          return SeriesForecast.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'SortObject':
          return SortObject.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'SourceMonthSpend':
          return SourceMonthSpend.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'SourceUsage':
          return SourceUsage.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'SpendSource':
          return SpendSource.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'SpendingBreakdown':
          return SpendingBreakdown.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'SpendingForecast':
          return SpendingForecast.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'SpendingHistory':
          return SpendingHistory.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'StatementResponse':
          return StatementResponse.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'StoreLinks':
          return StoreLinks.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'SubCategory':
          return SubCategory.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'SubCategoryComparison':
          return SubCategoryComparison.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'SubCategorySpend':
          return SubCategorySpend.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'Suggestion':
          return Suggestion.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'Summary':
          return Summary.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'Timeline':
          return Timeline.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'TimelineBucket':
          return TimelineBucket.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'Tip':
          return Tip.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'TransactionResponse':
          return TransactionResponse.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'UpdateAccountRequest':
          return UpdateAccountRequest.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'UpdateCreditCardRequest':
          return UpdateCreditCardRequest.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'UpdateGoalRequest':
          return UpdateGoalRequest.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'UpdateTransactionCategoryRequest':
          return UpdateTransactionCategoryRequest.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'UpiHandle':
          return UpiHandle.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'UpiIdRequest':
          return UpiIdRequest.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'UpiIdResponse':
          return UpiIdResponse.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'UpiSourceSpend':
          return UpiSourceSpend.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'WhatIfRequest':
          return WhatIfRequest.fromJson(value as Map<String, dynamic>) as ReturnType;
        case 'WhatIfResponse':
          return WhatIfResponse.fromJson(value as Map<String, dynamic>) as ReturnType;
        default:
          RegExpMatch? match;

          if (value is List && (match = _regList.firstMatch(targetType)) != null) {
            targetType = match![1]!; // ignore: parameter_assignments
            return value
              .map<BaseType>((dynamic v) => deserialize<BaseType, BaseType>(v, targetType, growable: growable))
              .toList(growable: growable) as ReturnType;
          }
          if (value is Set && (match = _regSet.firstMatch(targetType)) != null) {
            targetType = match![1]!; // ignore: parameter_assignments
            return value
              .map<BaseType>((dynamic v) => deserialize<BaseType, BaseType>(v, targetType, growable: growable))
              .toSet() as ReturnType;
          }
          if (value is Map && (match = _regMap.firstMatch(targetType)) != null) {
            targetType = match![1]!.trim(); // ignore: parameter_assignments
            return Map<String, BaseType>.fromIterables(
              value.keys as Iterable<String>,
              value.values.map((dynamic v) => deserialize<BaseType, BaseType>(v, targetType, growable: growable)),
            ) as ReturnType;
          }
          break;
    }
    throw Exception('Cannot deserialize');
  }