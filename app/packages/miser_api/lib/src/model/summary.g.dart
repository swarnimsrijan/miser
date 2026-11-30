// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'summary.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$SummaryCWProxy {
  Summary from(DateTime? from);

  Summary to(DateTime? to);

  Summary totalIncome(num? totalIncome);

  Summary totalExpense(num? totalExpense);

  Summary net(num? net);

  Summary savingsRatePercent(num? savingsRatePercent);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `Summary(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// Summary(...).copyWith(id: 12, name: "My name")
  /// ```
  Summary call({
    DateTime? from,
    DateTime? to,
    num? totalIncome,
    num? totalExpense,
    num? net,
    num? savingsRatePercent,
  });
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfSummary.copyWith(...)` or call `instanceOfSummary.copyWith.fieldName(value)` for a single field.
class _$SummaryCWProxyImpl implements _$SummaryCWProxy {
  const _$SummaryCWProxyImpl(this._value);

  final Summary _value;

  @override
  Summary from(DateTime? from) => call(from: from);

  @override
  Summary to(DateTime? to) => call(to: to);

  @override
  Summary totalIncome(num? totalIncome) => call(totalIncome: totalIncome);

  @override
  Summary totalExpense(num? totalExpense) => call(totalExpense: totalExpense);

  @override
  Summary net(num? net) => call(net: net);

  @override
  Summary savingsRatePercent(num? savingsRatePercent) =>
      call(savingsRatePercent: savingsRatePercent);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `Summary(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// Summary(...).copyWith(id: 12, name: "My name")
  /// ```
  Summary call({
    Object? from = const $CopyWithPlaceholder(),
    Object? to = const $CopyWithPlaceholder(),
    Object? totalIncome = const $CopyWithPlaceholder(),
    Object? totalExpense = const $CopyWithPlaceholder(),
    Object? net = const $CopyWithPlaceholder(),
    Object? savingsRatePercent = const $CopyWithPlaceholder(),
  }) {
    return Summary(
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
    );
  }
}

extension $SummaryCopyWith on Summary {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfSummary.copyWith(...)` or `instanceOfSummary.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$SummaryCWProxy get copyWith => _$SummaryCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

Summary _$SummaryFromJson(Map<String, dynamic> json) =>
    $checkedCreate('Summary', json, ($checkedConvert) {
      final val = Summary(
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
      );
      return val;
    });

Map<String, dynamic> _$SummaryToJson(Summary instance) => <String, dynamic>{
  'from': ?instance.from?.toIso8601String(),
  'to': ?instance.to?.toIso8601String(),
  'totalIncome': ?instance.totalIncome,
  'totalExpense': ?instance.totalExpense,
  'net': ?instance.net,
  'savingsRatePercent': ?instance.savingsRatePercent,
};
