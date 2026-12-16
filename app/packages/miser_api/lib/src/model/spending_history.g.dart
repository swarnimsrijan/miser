// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'spending_history.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$SpendingHistoryCWProxy {
  SpendingHistory from(String? from);

  SpendingHistory to(String? to);

  SpendingHistory lastMonthPartial(bool? lastMonthPartial);

  SpendingHistory income(MonthlySeries? income);

  SpendingHistory expense(MonthlySeries? expense);

  SpendingHistory categories(List<MonthlySeries>? categories);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `SpendingHistory(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// SpendingHistory(...).copyWith(id: 12, name: "My name")
  /// ```
  SpendingHistory call({
    String? from,
    String? to,
    bool? lastMonthPartial,
    MonthlySeries? income,
    MonthlySeries? expense,
    List<MonthlySeries>? categories,
  });
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfSpendingHistory.copyWith(...)` or call `instanceOfSpendingHistory.copyWith.fieldName(value)` for a single field.
class _$SpendingHistoryCWProxyImpl implements _$SpendingHistoryCWProxy {
  const _$SpendingHistoryCWProxyImpl(this._value);

  final SpendingHistory _value;

  @override
  SpendingHistory from(String? from) => call(from: from);

  @override
  SpendingHistory to(String? to) => call(to: to);

  @override
  SpendingHistory lastMonthPartial(bool? lastMonthPartial) =>
      call(lastMonthPartial: lastMonthPartial);

  @override
  SpendingHistory income(MonthlySeries? income) => call(income: income);

  @override
  SpendingHistory expense(MonthlySeries? expense) => call(expense: expense);

  @override
  SpendingHistory categories(List<MonthlySeries>? categories) =>
      call(categories: categories);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `SpendingHistory(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// SpendingHistory(...).copyWith(id: 12, name: "My name")
  /// ```
  SpendingHistory call({
    Object? from = const $CopyWithPlaceholder(),
    Object? to = const $CopyWithPlaceholder(),
    Object? lastMonthPartial = const $CopyWithPlaceholder(),
    Object? income = const $CopyWithPlaceholder(),
    Object? expense = const $CopyWithPlaceholder(),
    Object? categories = const $CopyWithPlaceholder(),
  }) {
    return SpendingHistory(
      from: from == const $CopyWithPlaceholder()
          ? _value.from
          // ignore: cast_nullable_to_non_nullable
          : from as String?,
      to: to == const $CopyWithPlaceholder()
          ? _value.to
          // ignore: cast_nullable_to_non_nullable
          : to as String?,
      lastMonthPartial: lastMonthPartial == const $CopyWithPlaceholder()
          ? _value.lastMonthPartial
          // ignore: cast_nullable_to_non_nullable
          : lastMonthPartial as bool?,
      income: income == const $CopyWithPlaceholder()
          ? _value.income
          // ignore: cast_nullable_to_non_nullable
          : income as MonthlySeries?,
      expense: expense == const $CopyWithPlaceholder()
          ? _value.expense
          // ignore: cast_nullable_to_non_nullable
          : expense as MonthlySeries?,
      categories: categories == const $CopyWithPlaceholder()
          ? _value.categories
          // ignore: cast_nullable_to_non_nullable
          : categories as List<MonthlySeries>?,
    );
  }
}

extension $SpendingHistoryCopyWith on SpendingHistory {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfSpendingHistory.copyWith(...)` or `instanceOfSpendingHistory.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$SpendingHistoryCWProxy get copyWith => _$SpendingHistoryCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

SpendingHistory _$SpendingHistoryFromJson(
  Map<String, dynamic> json,
) => $checkedCreate('SpendingHistory', json, ($checkedConvert) {
  final val = SpendingHistory(
    from: $checkedConvert('from', (v) => v as String?),
    to: $checkedConvert('to', (v) => v as String?),
    lastMonthPartial: $checkedConvert('lastMonthPartial', (v) => v as bool?),
    income: $checkedConvert(
      'income',
      (v) =>
          v == null ? null : MonthlySeries.fromJson(v as Map<String, dynamic>),
    ),
    expense: $checkedConvert(
      'expense',
      (v) =>
          v == null ? null : MonthlySeries.fromJson(v as Map<String, dynamic>),
    ),
    categories: $checkedConvert(
      'categories',
      (v) => (v as List<dynamic>?)
          ?.map((e) => MonthlySeries.fromJson(e as Map<String, dynamic>))
          .toList(),
    ),
  );
  return val;
});

Map<String, dynamic> _$SpendingHistoryToJson(SpendingHistory instance) =>
    <String, dynamic>{
      'from': ?instance.from,
      'to': ?instance.to,
      'lastMonthPartial': ?instance.lastMonthPartial,
      'income': ?instance.income?.toJson(),
      'expense': ?instance.expense?.toJson(),
      'categories': ?instance.categories?.map((e) => e.toJson()).toList(),
    };
