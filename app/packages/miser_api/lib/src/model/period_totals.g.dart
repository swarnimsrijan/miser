// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'period_totals.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$PeriodTotalsCWProxy {
  PeriodTotals from(DateTime? from);

  PeriodTotals to(DateTime? to);

  PeriodTotals spent(num? spent);

  PeriodTotals income(num? income);

  PeriodTotals transactionCount(int? transactionCount);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `PeriodTotals(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// PeriodTotals(...).copyWith(id: 12, name: "My name")
  /// ```
  PeriodTotals call({
    DateTime? from,
    DateTime? to,
    num? spent,
    num? income,
    int? transactionCount,
  });
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfPeriodTotals.copyWith(...)` or call `instanceOfPeriodTotals.copyWith.fieldName(value)` for a single field.
class _$PeriodTotalsCWProxyImpl implements _$PeriodTotalsCWProxy {
  const _$PeriodTotalsCWProxyImpl(this._value);

  final PeriodTotals _value;

  @override
  PeriodTotals from(DateTime? from) => call(from: from);

  @override
  PeriodTotals to(DateTime? to) => call(to: to);

  @override
  PeriodTotals spent(num? spent) => call(spent: spent);

  @override
  PeriodTotals income(num? income) => call(income: income);

  @override
  PeriodTotals transactionCount(int? transactionCount) =>
      call(transactionCount: transactionCount);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `PeriodTotals(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// PeriodTotals(...).copyWith(id: 12, name: "My name")
  /// ```
  PeriodTotals call({
    Object? from = const $CopyWithPlaceholder(),
    Object? to = const $CopyWithPlaceholder(),
    Object? spent = const $CopyWithPlaceholder(),
    Object? income = const $CopyWithPlaceholder(),
    Object? transactionCount = const $CopyWithPlaceholder(),
  }) {
    return PeriodTotals(
      from: from == const $CopyWithPlaceholder()
          ? _value.from
          // ignore: cast_nullable_to_non_nullable
          : from as DateTime?,
      to: to == const $CopyWithPlaceholder()
          ? _value.to
          // ignore: cast_nullable_to_non_nullable
          : to as DateTime?,
      spent: spent == const $CopyWithPlaceholder()
          ? _value.spent
          // ignore: cast_nullable_to_non_nullable
          : spent as num?,
      income: income == const $CopyWithPlaceholder()
          ? _value.income
          // ignore: cast_nullable_to_non_nullable
          : income as num?,
      transactionCount: transactionCount == const $CopyWithPlaceholder()
          ? _value.transactionCount
          // ignore: cast_nullable_to_non_nullable
          : transactionCount as int?,
    );
  }
}

extension $PeriodTotalsCopyWith on PeriodTotals {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfPeriodTotals.copyWith(...)` or `instanceOfPeriodTotals.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$PeriodTotalsCWProxy get copyWith => _$PeriodTotalsCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

PeriodTotals _$PeriodTotalsFromJson(Map<String, dynamic> json) =>
    $checkedCreate('PeriodTotals', json, ($checkedConvert) {
      final val = PeriodTotals(
        from: $checkedConvert(
          'from',
          (v) => v == null ? null : DateTime.parse(v as String),
        ),
        to: $checkedConvert(
          'to',
          (v) => v == null ? null : DateTime.parse(v as String),
        ),
        spent: $checkedConvert('spent', (v) => v as num?),
        income: $checkedConvert('income', (v) => v as num?),
        transactionCount: $checkedConvert(
          'transactionCount',
          (v) => (v as num?)?.toInt(),
        ),
      );
      return val;
    });

Map<String, dynamic> _$PeriodTotalsToJson(PeriodTotals instance) =>
    <String, dynamic>{
      'from': ?instance.from?.toIso8601String(),
      'to': ?instance.to?.toIso8601String(),
      'spent': ?instance.spent,
      'income': ?instance.income,
      'transactionCount': ?instance.transactionCount,
    };
