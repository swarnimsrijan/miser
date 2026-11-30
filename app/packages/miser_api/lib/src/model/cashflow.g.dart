// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'cashflow.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$CashflowCWProxy {
  Cashflow from(DateTime? from);

  Cashflow to(DateTime? to);

  Cashflow totalIncome(num? totalIncome);

  Cashflow totalExpense(num? totalExpense);

  Cashflow net(num? net);

  Cashflow savingsRatePercent(num? savingsRatePercent);

  Cashflow monthly(List<MonthlyFlow>? monthly);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `Cashflow(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// Cashflow(...).copyWith(id: 12, name: "My name")
  /// ```
  Cashflow call({
    DateTime? from,
    DateTime? to,
    num? totalIncome,
    num? totalExpense,
    num? net,
    num? savingsRatePercent,
    List<MonthlyFlow>? monthly,
  });
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfCashflow.copyWith(...)` or call `instanceOfCashflow.copyWith.fieldName(value)` for a single field.
class _$CashflowCWProxyImpl implements _$CashflowCWProxy {
  const _$CashflowCWProxyImpl(this._value);

  final Cashflow _value;

  @override
  Cashflow from(DateTime? from) => call(from: from);

  @override
  Cashflow to(DateTime? to) => call(to: to);

  @override
  Cashflow totalIncome(num? totalIncome) => call(totalIncome: totalIncome);

  @override
  Cashflow totalExpense(num? totalExpense) => call(totalExpense: totalExpense);

  @override
  Cashflow net(num? net) => call(net: net);

  @override
  Cashflow savingsRatePercent(num? savingsRatePercent) =>
      call(savingsRatePercent: savingsRatePercent);

  @override
  Cashflow monthly(List<MonthlyFlow>? monthly) => call(monthly: monthly);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `Cashflow(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// Cashflow(...).copyWith(id: 12, name: "My name")
  /// ```
  Cashflow call({
    Object? from = const $CopyWithPlaceholder(),
    Object? to = const $CopyWithPlaceholder(),
    Object? totalIncome = const $CopyWithPlaceholder(),
    Object? totalExpense = const $CopyWithPlaceholder(),
    Object? net = const $CopyWithPlaceholder(),
    Object? savingsRatePercent = const $CopyWithPlaceholder(),
    Object? monthly = const $CopyWithPlaceholder(),
  }) {
    return Cashflow(
      from: from == const $CopyWithPlaceholder()
          ? _value.from
          // ignore: cast_nullable_to_non_nullable
          : from as DateTime?,
      to: to == const $CopyWithPlaceholder()
          ? _value.to
          // ignore: cast_nullable_to_non_nullable
          : to as DateTime?,
      totalIncome: totalIncome == const $CopyWithPlaceholder()
          ? _value.totalIncome
          // ignore: cast_nullable_to_non_nullable
          : totalIncome as num?,
      totalExpense: totalExpense == const $CopyWithPlaceholder()
          ? _value.totalExpense
          // ignore: cast_nullable_to_non_nullable
          : totalExpense as num?,
      net: net == const $CopyWithPlaceholder()
          ? _value.net
          // ignore: cast_nullable_to_non_nullable
          : net as num?,
      savingsRatePercent: savingsRatePercent == const $CopyWithPlaceholder()
          ? _value.savingsRatePercent
          // ignore: cast_nullable_to_non_nullable
          : savingsRatePercent as num?,
      monthly: monthly == const $CopyWithPlaceholder()
          ? _value.monthly
          // ignore: cast_nullable_to_non_nullable
          : monthly as List<MonthlyFlow>?,
    );
  }
}

extension $CashflowCopyWith on Cashflow {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfCashflow.copyWith(...)` or `instanceOfCashflow.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$CashflowCWProxy get copyWith => _$CashflowCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

Cashflow _$CashflowFromJson(Map<String, dynamic> json) =>
    $checkedCreate('Cashflow', json, ($checkedConvert) {
      final val = Cashflow(
        from: $checkedConvert(
          'from',
          (v) => v == null ? null : DateTime.parse(v as String),
        ),
        to: $checkedConvert(
          'to',
          (v) => v == null ? null : DateTime.parse(v as String),
        ),
        totalIncome: $checkedConvert('totalIncome', (v) => v as num?),
        totalExpense: $checkedConvert('totalExpense', (v) => v as num?),
        net: $checkedConvert('net', (v) => v as num?),
        savingsRatePercent: $checkedConvert(
          'savingsRatePercent',
          (v) => v as num?,
        ),
        monthly: $checkedConvert(
          'monthly',
          (v) => (v as List<dynamic>?)
              ?.map((e) => MonthlyFlow.fromJson(e as Map<String, dynamic>))
              .toList(),
        ),
      );
      return val;
    });

Map<String, dynamic> _$CashflowToJson(Cashflow instance) => <String, dynamic>{
  'from': ?instance.from?.toIso8601String(),
  'to': ?instance.to?.toIso8601String(),
  'totalIncome': ?instance.totalIncome,
  'totalExpense': ?instance.totalExpense,
  'net': ?instance.net,
  'savingsRatePercent': ?instance.savingsRatePercent,
  'monthly': ?instance.monthly?.map((e) => e.toJson()).toList(),
};
