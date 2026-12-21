// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'sub_category_comparison.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$SubCategoryComparisonCWProxy {
  SubCategoryComparison subCategoryId(int? subCategoryId);

  SubCategoryComparison subCategory(String? subCategory);

  SubCategoryComparison current(num? current);

  SubCategoryComparison previous(num? previous);

  SubCategoryComparison change(Change? change);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `SubCategoryComparison(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// SubCategoryComparison(...).copyWith(id: 12, name: "My name")
  /// ```
  SubCategoryComparison call({
    int? subCategoryId,
    String? subCategory,
    num? current,
    num? previous,
    Change? change,
  });
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfSubCategoryComparison.copyWith(...)` or call `instanceOfSubCategoryComparison.copyWith.fieldName(value)` for a single field.
class _$SubCategoryComparisonCWProxyImpl
    implements _$SubCategoryComparisonCWProxy {
  const _$SubCategoryComparisonCWProxyImpl(this._value);

  final SubCategoryComparison _value;

  @override
  SubCategoryComparison subCategoryId(int? subCategoryId) =>
      call(subCategoryId: subCategoryId);

  @override
  SubCategoryComparison subCategory(String? subCategory) =>
      call(subCategory: subCategory);

  @override
  SubCategoryComparison current(num? current) => call(current: current);

  @override
  SubCategoryComparison previous(num? previous) => call(previous: previous);

  @override
  SubCategoryComparison change(Change? change) => call(change: change);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `SubCategoryComparison(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// SubCategoryComparison(...).copyWith(id: 12, name: "My name")
  /// ```
  SubCategoryComparison call({
    Object? subCategoryId = const $CopyWithPlaceholder(),
    Object? subCategory = const $CopyWithPlaceholder(),
    Object? current = const $CopyWithPlaceholder(),
    Object? previous = const $CopyWithPlaceholder(),
    Object? change = const $CopyWithPlaceholder(),
  }) {
    return SubCategoryComparison(
      subCategoryId: subCategoryId == const $CopyWithPlaceholder()
          ? _value.subCategoryId
          // ignore: cast_nullable_to_non_nullable
          : subCategoryId as int?,
      subCategory: subCategory == const $CopyWithPlaceholder()
          ? _value.subCategory
          // ignore: cast_nullable_to_non_nullable
          : subCategory as String?,
      current: current == const $CopyWithPlaceholder()
          ? _value.current
          // ignore: cast_nullable_to_non_nullable
          : current as num?,
      previous: previous == const $CopyWithPlaceholder()
          ? _value.previous
          // ignore: cast_nullable_to_non_nullable
          : previous as num?,
      change: change == const $CopyWithPlaceholder()
          ? _value.change
          // ignore: cast_nullable_to_non_nullable
          : change as Change?,
    );
  }
}

extension $SubCategoryComparisonCopyWith on SubCategoryComparison {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfSubCategoryComparison.copyWith(...)` or `instanceOfSubCategoryComparison.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$SubCategoryComparisonCWProxy get copyWith =>
      _$SubCategoryComparisonCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

SubCategoryComparison _$SubCategoryComparisonFromJson(
  Map<String, dynamic> json,
) => $checkedCreate('SubCategoryComparison', json, ($checkedConvert) {
  final val = SubCategoryComparison(
    subCategoryId: $checkedConvert(
      'subCategoryId',
      (v) => (v as num?)?.toInt(),
    ),
    subCategory: $checkedConvert('subCategory', (v) => v as String?),
    current: $checkedConvert('current', (v) => v as num?),
    previous: $checkedConvert('previous', (v) => v as num?),
    change: $checkedConvert(
      'change',
      (v) => v == null ? null : Change.fromJson(v as Map<String, dynamic>),
    ),
  );
  return val;
});

Map<String, dynamic> _$SubCategoryComparisonToJson(
  SubCategoryComparison instance,
) => <String, dynamic>{
  'subCategoryId': ?instance.subCategoryId,
  'subCategory': ?instance.subCategory,
  'current': ?instance.current,
  'previous': ?instance.previous,
  'change': ?instance.change?.toJson(),
};
