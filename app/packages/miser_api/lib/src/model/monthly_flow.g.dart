// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'monthly_flow.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$MonthlyFlowCWProxy {
  MonthlyFlow month(String? month);

  MonthlyFlow income(num? income);

  MonthlyFlow expense(num? expense);

  MonthlyFlow net(num? net);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `MonthlyFlow(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// MonthlyFlow(...).copyWith(id: 12, name: "My name")
  /// ```
  MonthlyFlow call({String? month, num? income, num? expense, num? net});
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfMonthlyFlow.copyWith(...)` or call `instanceOfMonthlyFlow.copyWith.fieldName(value)` for a single field.
class _$MonthlyFlowCWProxyImpl implements _$MonthlyFlowCWProxy {
  const _$MonthlyFlowCWProxyImpl(this._value);

  final MonthlyFlow _value;

  @override
  MonthlyFlow month(String? month) => call(month: month);

  @override
  MonthlyFlow income(num? income) => call(income: income);

  @override
  MonthlyFlow expense(num? expense) => call(expense: expense);

  @override
  MonthlyFlow net(num? net) => call(net: net);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `MonthlyFlow(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// MonthlyFlow(...).copyWith(id: 12, name: "My name")
  /// ```
  MonthlyFlow call({
    Object? month = const $CopyWithPlaceholder(),
    Object? income = const $CopyWithPlaceholder(),
    Object? expense = const $CopyWithPlaceholder(),
    Object? net = const $CopyWithPlaceholder(),
  }) {
    return MonthlyFlow(
      month: month == const $CopyWithPlaceholder()
          ? _value.month
          // ignore: cast_nullable_to_non_nullable
          : month as String?,
      income: income == const $CopyWithPlaceholder()
          ? _value.income
          // ignore: cast_nullable_to_non_nullable
          : income as num?,
      expense: expense == const $CopyWithPlaceholder()
          ? _value.expense
          // ignore: cast_nullable_to_non_nullable
          : expense as num?,
      net: net == const $CopyWithPlaceholder()
          ? _value.net
          // ignore: cast_nullable_to_non_nullable
          : net as num?,
    );
  }
}

extension $MonthlyFlowCopyWith on MonthlyFlow {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfMonthlyFlow.copyWith(...)` or `instanceOfMonthlyFlow.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$MonthlyFlowCWProxy get copyWith => _$MonthlyFlowCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

MonthlyFlow _$MonthlyFlowFromJson(Map<String, dynamic> json) =>
    $checkedCreate('MonthlyFlow', json, ($checkedConvert) {
      final val = MonthlyFlow(
        month: $checkedConvert('month', (v) => v as String?),
        income: $checkedConvert('income', (v) => v as num?),
        expense: $checkedConvert('expense', (v) => v as num?),
        net: $checkedConvert('net', (v) => v as num?),
      );
      return val;
    });

Map<String, dynamic> _$MonthlyFlowToJson(MonthlyFlow instance) =>
    <String, dynamic>{
      'month': ?instance.month,
      'income': ?instance.income,
      'expense': ?instance.expense,
      'net': ?instance.net,
    };
