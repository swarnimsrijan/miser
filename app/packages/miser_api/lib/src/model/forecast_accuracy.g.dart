// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'forecast_accuracy.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$ForecastAccuracyCWProxy {
  ForecastAccuracy mae(num? mae);

  ForecastAccuracy mapePercent(num? mapePercent);

  ForecastAccuracy backtestMonths(int? backtestMonths);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `ForecastAccuracy(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// ForecastAccuracy(...).copyWith(id: 12, name: "My name")
  /// ```
  ForecastAccuracy call({num? mae, num? mapePercent, int? backtestMonths});
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfForecastAccuracy.copyWith(...)` or call `instanceOfForecastAccuracy.copyWith.fieldName(value)` for a single field.
class _$ForecastAccuracyCWProxyImpl implements _$ForecastAccuracyCWProxy {
  const _$ForecastAccuracyCWProxyImpl(this._value);

  final ForecastAccuracy _value;

  @override
  ForecastAccuracy mae(num? mae) => call(mae: mae);

  @override
  ForecastAccuracy mapePercent(num? mapePercent) =>
      call(mapePercent: mapePercent);

  @override
  ForecastAccuracy backtestMonths(int? backtestMonths) =>
      call(backtestMonths: backtestMonths);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `ForecastAccuracy(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// ForecastAccuracy(...).copyWith(id: 12, name: "My name")
  /// ```
  ForecastAccuracy call({
    Object? mae = const $CopyWithPlaceholder(),
    Object? mapePercent = const $CopyWithPlaceholder(),
    Object? backtestMonths = const $CopyWithPlaceholder(),
  }) {
    return ForecastAccuracy(
      mae: mae == const $CopyWithPlaceholder()
          ? _value.mae
          // ignore: cast_nullable_to_non_nullable
          : mae as num?,
      mapePercent: mapePercent == const $CopyWithPlaceholder()
          ? _value.mapePercent
          // ignore: cast_nullable_to_non_nullable
          : mapePercent as num?,
      backtestMonths: backtestMonths == const $CopyWithPlaceholder()
          ? _value.backtestMonths
          // ignore: cast_nullable_to_non_nullable
          : backtestMonths as int?,
    );
  }
}

extension $ForecastAccuracyCopyWith on ForecastAccuracy {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfForecastAccuracy.copyWith(...)` or `instanceOfForecastAccuracy.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$ForecastAccuracyCWProxy get copyWith => _$ForecastAccuracyCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

ForecastAccuracy _$ForecastAccuracyFromJson(Map<String, dynamic> json) =>
    $checkedCreate('ForecastAccuracy', json, ($checkedConvert) {
      final val = ForecastAccuracy(
        mae: $checkedConvert('mae', (v) => v as num?),
        mapePercent: $checkedConvert('mapePercent', (v) => v as num?),
        backtestMonths: $checkedConvert(
          'backtestMonths',
          (v) => (v as num?)?.toInt(),
        ),
      );
      return val;
    });

Map<String, dynamic> _$ForecastAccuracyToJson(ForecastAccuracy instance) =>
    <String, dynamic>{
      'mae': ?instance.mae,
      'mapePercent': ?instance.mapePercent,
      'backtestMonths': ?instance.backtestMonths,
    };
