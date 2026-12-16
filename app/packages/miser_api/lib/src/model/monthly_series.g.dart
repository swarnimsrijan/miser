// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'monthly_series.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$MonthlySeriesCWProxy {
  MonthlySeries key(String? key);

  MonthlySeries label(String? label);

  MonthlySeries categoryId(int? categoryId);

  MonthlySeries months(List<String>? months);

  MonthlySeries values(List<double>? values);

  MonthlySeries nonZeroMonths(int? nonZeroMonths);

  MonthlySeries total(double? total);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `MonthlySeries(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// MonthlySeries(...).copyWith(id: 12, name: "My name")
  /// ```
  MonthlySeries call({
    String? key,
    String? label,
    int? categoryId,
    List<String>? months,
    List<double>? values,
    int? nonZeroMonths,
    double? total,
  });
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfMonthlySeries.copyWith(...)` or call `instanceOfMonthlySeries.copyWith.fieldName(value)` for a single field.
class _$MonthlySeriesCWProxyImpl implements _$MonthlySeriesCWProxy {
  const _$MonthlySeriesCWProxyImpl(this._value);

  final MonthlySeries _value;

  @override
  MonthlySeries key(String? key) => call(key: key);

  @override
  MonthlySeries label(String? label) => call(label: label);

  @override
  MonthlySeries categoryId(int? categoryId) => call(categoryId: categoryId);

  @override
  MonthlySeries months(List<String>? months) => call(months: months);

  @override
  MonthlySeries values(List<double>? values) => call(values: values);

  @override
  MonthlySeries nonZeroMonths(int? nonZeroMonths) =>
      call(nonZeroMonths: nonZeroMonths);

  @override
  MonthlySeries total(double? total) => call(total: total);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `MonthlySeries(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// MonthlySeries(...).copyWith(id: 12, name: "My name")
  /// ```
  MonthlySeries call({
    Object? key = const $CopyWithPlaceholder(),
    Object? label = const $CopyWithPlaceholder(),
    Object? categoryId = const $CopyWithPlaceholder(),
    Object? months = const $CopyWithPlaceholder(),
    Object? values = const $CopyWithPlaceholder(),
    Object? nonZeroMonths = const $CopyWithPlaceholder(),
    Object? total = const $CopyWithPlaceholder(),
  }) {
    return MonthlySeries(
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
      months: months == const $CopyWithPlaceholder()
          ? _value.months
          // ignore: cast_nullable_to_non_nullable
          : months as List<String>?,
      values: values == const $CopyWithPlaceholder()
          ? _value.values
          // ignore: cast_nullable_to_non_nullable
          : values as List<double>?,
      nonZeroMonths: nonZeroMonths == const $CopyWithPlaceholder()
          ? _value.nonZeroMonths
          // ignore: cast_nullable_to_non_nullable
          : nonZeroMonths as int?,
      total: total == const $CopyWithPlaceholder()
          ? _value.total
          // ignore: cast_nullable_to_non_nullable
          : total as double?,
    );
  }
}

extension $MonthlySeriesCopyWith on MonthlySeries {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfMonthlySeries.copyWith(...)` or `instanceOfMonthlySeries.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$MonthlySeriesCWProxy get copyWith => _$MonthlySeriesCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

MonthlySeries _$MonthlySeriesFromJson(Map<String, dynamic> json) =>
    $checkedCreate('MonthlySeries', json, ($checkedConvert) {
      final val = MonthlySeries(
        key: $checkedConvert('key', (v) => v as String?),
        label: $checkedConvert('label', (v) => v as String?),
        categoryId: $checkedConvert('categoryId', (v) => (v as num?)?.toInt()),
        months: $checkedConvert(
          'months',
          (v) => (v as List<dynamic>?)?.map((e) => e as String).toList(),
        ),
        values: $checkedConvert(
          'values',
          (v) =>
              (v as List<dynamic>?)?.map((e) => (e as num).toDouble()).toList(),
        ),
        nonZeroMonths: $checkedConvert(
          'nonZeroMonths',
          (v) => (v as num?)?.toInt(),
        ),
        total: $checkedConvert('total', (v) => (v as num?)?.toDouble()),
      );
      return val;
    });

Map<String, dynamic> _$MonthlySeriesToJson(MonthlySeries instance) =>
    <String, dynamic>{
      'key': ?instance.key,
      'label': ?instance.label,
      'categoryId': ?instance.categoryId,
      'months': ?instance.months,
      'values': ?instance.values,
      'nonZeroMonths': ?instance.nonZeroMonths,
      'total': ?instance.total,
    };
