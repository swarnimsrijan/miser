// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'period_comparison_response.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$PeriodComparisonResponseCWProxy {
  PeriodComparisonResponse period(PeriodComparisonResponsePeriodEnum? period);

  PeriodComparisonResponse current(PeriodTotals? current);

  PeriodComparisonResponse previous(PeriodTotals? previous);

  PeriodComparisonResponse spentChange(Change? spentChange);

  PeriodComparisonResponse incomeChange(Change? incomeChange);

  PeriodComparisonResponse categories(List<CategoryComparison>? categories);

  PeriodComparisonResponse history(List<PeriodPoint>? history);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `PeriodComparisonResponse(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// PeriodComparisonResponse(...).copyWith(id: 12, name: "My name")
  /// ```
  PeriodComparisonResponse call({
    PeriodComparisonResponsePeriodEnum? period,
    PeriodTotals? current,
    PeriodTotals? previous,
    Change? spentChange,
    Change? incomeChange,
    List<CategoryComparison>? categories,
    List<PeriodPoint>? history,
  });
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfPeriodComparisonResponse.copyWith(...)` or call `instanceOfPeriodComparisonResponse.copyWith.fieldName(value)` for a single field.
class _$PeriodComparisonResponseCWProxyImpl
    implements _$PeriodComparisonResponseCWProxy {
  const _$PeriodComparisonResponseCWProxyImpl(this._value);

  final PeriodComparisonResponse _value;

  @override
  PeriodComparisonResponse period(PeriodComparisonResponsePeriodEnum? period) =>
      call(period: period);

  @override
  PeriodComparisonResponse current(PeriodTotals? current) =>
      call(current: current);

  @override
  PeriodComparisonResponse previous(PeriodTotals? previous) =>
      call(previous: previous);

  @override
  PeriodComparisonResponse spentChange(Change? spentChange) =>
      call(spentChange: spentChange);

  @override
  PeriodComparisonResponse incomeChange(Change? incomeChange) =>
      call(incomeChange: incomeChange);

  @override
  PeriodComparisonResponse categories(List<CategoryComparison>? categories) =>
      call(categories: categories);

  @override
  PeriodComparisonResponse history(List<PeriodPoint>? history) =>
      call(history: history);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `PeriodComparisonResponse(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// PeriodComparisonResponse(...).copyWith(id: 12, name: "My name")
  /// ```
  PeriodComparisonResponse call({
    Object? period = const $CopyWithPlaceholder(),
    Object? current = const $CopyWithPlaceholder(),
    Object? previous = const $CopyWithPlaceholder(),
    Object? spentChange = const $CopyWithPlaceholder(),
    Object? incomeChange = const $CopyWithPlaceholder(),
    Object? categories = const $CopyWithPlaceholder(),
    Object? history = const $CopyWithPlaceholder(),
  }) {
    return PeriodComparisonResponse(
      period: period == const $CopyWithPlaceholder()
          ? _value.period
          // ignore: cast_nullable_to_non_nullable
          : period as PeriodComparisonResponsePeriodEnum?,
      current: current == const $CopyWithPlaceholder()
          ? _value.current
          // ignore: cast_nullable_to_non_nullable
          : current as PeriodTotals?,
      previous: previous == const $CopyWithPlaceholder()
          ? _value.previous
          // ignore: cast_nullable_to_non_nullable
          : previous as PeriodTotals?,
      spentChange: spentChange == const $CopyWithPlaceholder()
          ? _value.spentChange
          // ignore: cast_nullable_to_non_nullable
          : spentChange as Change?,
      incomeChange: incomeChange == const $CopyWithPlaceholder()
          ? _value.incomeChange
          // ignore: cast_nullable_to_non_nullable
          : incomeChange as Change?,
      categories: categories == const $CopyWithPlaceholder()
          ? _value.categories
          // ignore: cast_nullable_to_non_nullable
          : categories as List<CategoryComparison>?,
      history: history == const $CopyWithPlaceholder()
          ? _value.history
          // ignore: cast_nullable_to_non_nullable
          : history as List<PeriodPoint>?,
    );
  }
}

extension $PeriodComparisonResponseCopyWith on PeriodComparisonResponse {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfPeriodComparisonResponse.copyWith(...)` or `instanceOfPeriodComparisonResponse.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$PeriodComparisonResponseCWProxy get copyWith =>
      _$PeriodComparisonResponseCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

PeriodComparisonResponse _$PeriodComparisonResponseFromJson(
  Map<String, dynamic> json,
) => $checkedCreate('PeriodComparisonResponse', json, ($checkedConvert) {
  final val = PeriodComparisonResponse(
    period: $checkedConvert(
      'period',
      (v) =>
          $enumDecodeNullable(_$PeriodComparisonResponsePeriodEnumEnumMap, v),
    ),
    current: $checkedConvert(
      'current',
      (v) =>
          v == null ? null : PeriodTotals.fromJson(v as Map<String, dynamic>),
    ),
    previous: $checkedConvert(
      'previous',
      (v) =>
          v == null ? null : PeriodTotals.fromJson(v as Map<String, dynamic>),
    ),
    spentChange: $checkedConvert(
      'spentChange',
      (v) => v == null ? null : Change.fromJson(v as Map<String, dynamic>),
    ),
    incomeChange: $checkedConvert(
      'incomeChange',
      (v) => v == null ? null : Change.fromJson(v as Map<String, dynamic>),
    ),
    categories: $checkedConvert(
      'categories',
      (v) => (v as List<dynamic>?)
          ?.map((e) => CategoryComparison.fromJson(e as Map<String, dynamic>))
          .toList(),
    ),
    history: $checkedConvert(
      'history',
      (v) => (v as List<dynamic>?)
          ?.map((e) => PeriodPoint.fromJson(e as Map<String, dynamic>))
          .toList(),
    ),
  );
  return val;
});

Map<String, dynamic> _$PeriodComparisonResponseToJson(
  PeriodComparisonResponse instance,
) => <String, dynamic>{
  'period': ?_$PeriodComparisonResponsePeriodEnumEnumMap[instance.period],
  'current': ?instance.current?.toJson(),
  'previous': ?instance.previous?.toJson(),
  'spentChange': ?instance.spentChange?.toJson(),
  'incomeChange': ?instance.incomeChange?.toJson(),
  'categories': ?instance.categories?.map((e) => e.toJson()).toList(),
  'history': ?instance.history?.map((e) => e.toJson()).toList(),
};

const _$PeriodComparisonResponsePeriodEnumEnumMap = {
  PeriodComparisonResponsePeriodEnum.WEEK: 'WEEK',
  PeriodComparisonResponsePeriodEnum.MONTH: 'MONTH',
  PeriodComparisonResponsePeriodEnum.YEAR: 'YEAR',
};
