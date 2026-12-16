// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'series_forecast.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$SeriesForecastCWProxy {
  SeriesForecast key(String? key);

  SeriesForecast label(String? label);

  SeriesForecast categoryId(int? categoryId);

  SeriesForecast model(String? model);

  SeriesForecast historyMonths(int? historyMonths);

  SeriesForecast accuracy(ForecastAccuracy? accuracy);

  SeriesForecast points(List<ForecastPoint>? points);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `SeriesForecast(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// SeriesForecast(...).copyWith(id: 12, name: "My name")
  /// ```
  SeriesForecast call({
    String? key,
    String? label,
    int? categoryId,
    String? model,
    int? historyMonths,
    ForecastAccuracy? accuracy,
    List<ForecastPoint>? points,
  });
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfSeriesForecast.copyWith(...)` or call `instanceOfSeriesForecast.copyWith.fieldName(value)` for a single field.
class _$SeriesForecastCWProxyImpl implements _$SeriesForecastCWProxy {
  const _$SeriesForecastCWProxyImpl(this._value);

  final SeriesForecast _value;

  @override
  SeriesForecast key(String? key) => call(key: key);

  @override
  SeriesForecast label(String? label) => call(label: label);

  @override
  SeriesForecast categoryId(int? categoryId) => call(categoryId: categoryId);

  @override
  SeriesForecast model(String? model) => call(model: model);

  @override
  SeriesForecast historyMonths(int? historyMonths) =>
      call(historyMonths: historyMonths);

  @override
  SeriesForecast accuracy(ForecastAccuracy? accuracy) =>
      call(accuracy: accuracy);

  @override
  SeriesForecast points(List<ForecastPoint>? points) => call(points: points);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `SeriesForecast(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// SeriesForecast(...).copyWith(id: 12, name: "My name")
  /// ```
  SeriesForecast call({
    Object? key = const $CopyWithPlaceholder(),
    Object? label = const $CopyWithPlaceholder(),
    Object? categoryId = const $CopyWithPlaceholder(),
    Object? model = const $CopyWithPlaceholder(),
    Object? historyMonths = const $CopyWithPlaceholder(),
    Object? accuracy = const $CopyWithPlaceholder(),
    Object? points = const $CopyWithPlaceholder(),
  }) {
    return SeriesForecast(
      key: key == const $CopyWithPlaceholder()
          ? _value.key
          // ignore: cast_nullable_to_non_nullable
          : key as String?,
      label: label == const $CopyWithPlaceholder()
          ? _value.label
          // ignore: cast_nullable_to_non_nullable
          : label as String?,
      categoryId: categoryId == const $CopyWithPlaceholder()
          ? _value.categoryId
          // ignore: cast_nullable_to_non_nullable
          : categoryId as int?,
      model: model == const $CopyWithPlaceholder()
          ? _value.model
          // ignore: cast_nullable_to_non_nullable
          : model as String?,
      historyMonths: historyMonths == const $CopyWithPlaceholder()
          ? _value.historyMonths
          // ignore: cast_nullable_to_non_nullable
          : historyMonths as int?,
      accuracy: accuracy == const $CopyWithPlaceholder()
          ? _value.accuracy
          // ignore: cast_nullable_to_non_nullable
          : accuracy as ForecastAccuracy?,
      points: points == const $CopyWithPlaceholder()
          ? _value.points
          // ignore: cast_nullable_to_non_nullable
          : points as List<ForecastPoint>?,
    );
  }
}

extension $SeriesForecastCopyWith on SeriesForecast {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfSeriesForecast.copyWith(...)` or `instanceOfSeriesForecast.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$SeriesForecastCWProxy get copyWith => _$SeriesForecastCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

SeriesForecast _$SeriesForecastFromJson(Map<String, dynamic> json) =>
    $checkedCreate('SeriesForecast', json, ($checkedConvert) {
      final val = SeriesForecast(
        key: $checkedConvert('key', (v) => v as String?),
        label: $checkedConvert('label', (v) => v as String?),
        categoryId: $checkedConvert('categoryId', (v) => (v as num?)?.toInt()),
        model: $checkedConvert('model', (v) => v as String?),
        historyMonths: $checkedConvert(
          'historyMonths',
          (v) => (v as num?)?.toInt(),
        ),
        accuracy: $checkedConvert(
          'accuracy',
          (v) => v == null
              ? null
              : ForecastAccuracy.fromJson(v as Map<String, dynamic>),
        ),
        points: $checkedConvert(
          'points',
          (v) => (v as List<dynamic>?)
              ?.map((e) => ForecastPoint.fromJson(e as Map<String, dynamic>))
              .toList(),
        ),
      );
      return val;
    });

Map<String, dynamic> _$SeriesForecastToJson(SeriesForecast instance) =>
    <String, dynamic>{
      'key': ?instance.key,
      'label': ?instance.label,
      'categoryId': ?instance.categoryId,
      'model': ?instance.model,
      'historyMonths': ?instance.historyMonths,
      'accuracy': ?instance.accuracy?.toJson(),
      'points': ?instance.points?.map((e) => e.toJson()).toList(),
    };
