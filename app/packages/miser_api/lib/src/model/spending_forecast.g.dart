// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'spending_forecast.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$SpendingForecastCWProxy {
  SpendingForecast trainedFrom(String? trainedFrom);

  SpendingForecast trainedTo(String? trainedTo);

  SpendingForecast historyMonths(int? historyMonths);

  SpendingForecast lastMonthPartial(bool? lastMonthPartial);

  SpendingForecast income(SeriesForecast? income);

  SpendingForecast expense(SeriesForecast? expense);

  SpendingForecast categories(List<SeriesForecast>? categories);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `SpendingForecast(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// SpendingForecast(...).copyWith(id: 12, name: "My name")
  /// ```
  SpendingForecast call({
    String? trainedFrom,
    String? trainedTo,
    int? historyMonths,
    bool? lastMonthPartial,
    SeriesForecast? income,
    SeriesForecast? expense,
    List<SeriesForecast>? categories,
  });
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfSpendingForecast.copyWith(...)` or call `instanceOfSpendingForecast.copyWith.fieldName(value)` for a single field.
class _$SpendingForecastCWProxyImpl implements _$SpendingForecastCWProxy {
  const _$SpendingForecastCWProxyImpl(this._value);

  final SpendingForecast _value;

  @override
  SpendingForecast trainedFrom(String? trainedFrom) =>
      call(trainedFrom: trainedFrom);

  @override
  SpendingForecast trainedTo(String? trainedTo) => call(trainedTo: trainedTo);

  @override
  SpendingForecast historyMonths(int? historyMonths) =>
      call(historyMonths: historyMonths);

  @override
  SpendingForecast lastMonthPartial(bool? lastMonthPartial) =>
      call(lastMonthPartial: lastMonthPartial);

  @override
  SpendingForecast income(SeriesForecast? income) => call(income: income);

  @override
  SpendingForecast expense(SeriesForecast? expense) => call(expense: expense);

  @override
  SpendingForecast categories(List<SeriesForecast>? categories) =>
      call(categories: categories);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `SpendingForecast(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// SpendingForecast(...).copyWith(id: 12, name: "My name")
  /// ```
  SpendingForecast call({
    Object? trainedFrom = const $CopyWithPlaceholder(),
    Object? trainedTo = const $CopyWithPlaceholder(),
    Object? historyMonths = const $CopyWithPlaceholder(),
    Object? lastMonthPartial = const $CopyWithPlaceholder(),
    Object? income = const $CopyWithPlaceholder(),
    Object? expense = const $CopyWithPlaceholder(),
    Object? categories = const $CopyWithPlaceholder(),
  }) {
    return SpendingForecast(
      trainedFrom: trainedFrom == const $CopyWithPlaceholder()
          ? _value.trainedFrom
          // ignore: cast_nullable_to_non_nullable
          : trainedFrom as String?,
      trainedTo: trainedTo == const $CopyWithPlaceholder()
          ? _value.trainedTo
          // ignore: cast_nullable_to_non_nullable
          : trainedTo as String?,
      historyMonths: historyMonths == const $CopyWithPlaceholder()
          ? _value.historyMonths
          // ignore: cast_nullable_to_non_nullable
          : historyMonths as int?,
      lastMonthPartial: lastMonthPartial == const $CopyWithPlaceholder()
          ? _value.lastMonthPartial
          // ignore: cast_nullable_to_non_nullable
          : lastMonthPartial as bool?,
      income: income == const $CopyWithPlaceholder()
          ? _value.income
          // ignore: cast_nullable_to_non_nullable
          : income as SeriesForecast?,
      expense: expense == const $CopyWithPlaceholder()
          ? _value.expense
          // ignore: cast_nullable_to_non_nullable
          : expense as SeriesForecast?,
      categories: categories == const $CopyWithPlaceholder()
          ? _value.categories
          // ignore: cast_nullable_to_non_nullable
          : categories as List<SeriesForecast>?,
    );
  }
}

extension $SpendingForecastCopyWith on SpendingForecast {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfSpendingForecast.copyWith(...)` or `instanceOfSpendingForecast.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$SpendingForecastCWProxy get copyWith => _$SpendingForecastCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

SpendingForecast _$SpendingForecastFromJson(
  Map<String, dynamic> json,
) => $checkedCreate('SpendingForecast', json, ($checkedConvert) {
  final val = SpendingForecast(
    trainedFrom: $checkedConvert('trainedFrom', (v) => v as String?),
    trainedTo: $checkedConvert('trainedTo', (v) => v as String?),
    historyMonths: $checkedConvert(
      'historyMonths',
      (v) => (v as num?)?.toInt(),
    ),
    lastMonthPartial: $checkedConvert('lastMonthPartial', (v) => v as bool?),
    income: $checkedConvert(
      'income',
      (v) =>
          v == null ? null : SeriesForecast.fromJson(v as Map<String, dynamic>),
    ),
    expense: $checkedConvert(
      'expense',
      (v) =>
          v == null ? null : SeriesForecast.fromJson(v as Map<String, dynamic>),
    ),
    categories: $checkedConvert(
      'categories',
      (v) => (v as List<dynamic>?)
          ?.map((e) => SeriesForecast.fromJson(e as Map<String, dynamic>))
          .toList(),
    ),
  );
  return val;
});

Map<String, dynamic> _$SpendingForecastToJson(SpendingForecast instance) =>
    <String, dynamic>{
      'trainedFrom': ?instance.trainedFrom,
      'trainedTo': ?instance.trainedTo,
      'historyMonths': ?instance.historyMonths,
      'lastMonthPartial': ?instance.lastMonthPartial,
      'income': ?instance.income?.toJson(),
      'expense': ?instance.expense?.toJson(),
      'categories': ?instance.categories?.map((e) => e.toJson()).toList(),
    };
