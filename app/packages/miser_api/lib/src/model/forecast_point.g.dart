// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'forecast_point.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$ForecastPointCWProxy {
  ForecastPoint month(String? month);

  ForecastPoint amount(num? amount);

  ForecastPoint low(num? low);

  ForecastPoint high(num? high);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `ForecastPoint(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// ForecastPoint(...).copyWith(id: 12, name: "My name")
  /// ```
  ForecastPoint call({String? month, num? amount, num? low, num? high});
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfForecastPoint.copyWith(...)` or call `instanceOfForecastPoint.copyWith.fieldName(value)` for a single field.
class _$ForecastPointCWProxyImpl implements _$ForecastPointCWProxy {
  const _$ForecastPointCWProxyImpl(this._value);

  final ForecastPoint _value;

  @override
  ForecastPoint month(String? month) => call(month: month);

  @override
  ForecastPoint amount(num? amount) => call(amount: amount);

  @override
  ForecastPoint low(num? low) => call(low: low);

  @override
  ForecastPoint high(num? high) => call(high: high);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `ForecastPoint(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// ForecastPoint(...).copyWith(id: 12, name: "My name")
  /// ```
  ForecastPoint call({
    Object? month = const $CopyWithPlaceholder(),
    Object? amount = const $CopyWithPlaceholder(),
    Object? low = const $CopyWithPlaceholder(),
    Object? high = const $CopyWithPlaceholder(),
  }) {
    return ForecastPoint(
      month: month == const $CopyWithPlaceholder()
          ? _value.month
          // ignore: cast_nullable_to_non_nullable
          : month as String?,
      amount: amount == const $CopyWithPlaceholder()
          ? _value.amount
          // ignore: cast_nullable_to_non_nullable
          : amount as num?,
      low: low == const $CopyWithPlaceholder()
          ? _value.low
          // ignore: cast_nullable_to_non_nullable
          : low as num?,
      high: high == const $CopyWithPlaceholder()
          ? _value.high
          // ignore: cast_nullable_to_non_nullable
          : high as num?,
    );
  }
}

extension $ForecastPointCopyWith on ForecastPoint {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfForecastPoint.copyWith(...)` or `instanceOfForecastPoint.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$ForecastPointCWProxy get copyWith => _$ForecastPointCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

ForecastPoint _$ForecastPointFromJson(Map<String, dynamic> json) =>
    $checkedCreate('ForecastPoint', json, ($checkedConvert) {
      final val = ForecastPoint(
        month: $checkedConvert('month', (v) => v as String?),
        amount: $checkedConvert('amount', (v) => v as num?),
        low: $checkedConvert('low', (v) => v as num?),
        high: $checkedConvert('high', (v) => v as num?),
      );
      return val;
    });

Map<String, dynamic> _$ForecastPointToJson(ForecastPoint instance) =>
    <String, dynamic>{
      'month': ?instance.month,
      'amount': ?instance.amount,
      'low': ?instance.low,
      'high': ?instance.high,
    };
