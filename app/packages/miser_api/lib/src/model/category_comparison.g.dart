// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'category_comparison.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$CategoryComparisonCWProxy {
  CategoryComparison categoryId(int? categoryId);

  CategoryComparison category(String? category);

  CategoryComparison current(num? current);

  CategoryComparison previous(num? previous);

  CategoryComparison change(Change? change);

  CategoryComparison subCategories(List<SubCategoryComparison>? subCategories);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `CategoryComparison(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// CategoryComparison(...).copyWith(id: 12, name: "My name")
  /// ```
  CategoryComparison call({
    int? categoryId,
    String? category,
    num? current,
    num? previous,
    Change? change,
    List<SubCategoryComparison>? subCategories,
  });
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfCategoryComparison.copyWith(...)` or call `instanceOfCategoryComparison.copyWith.fieldName(value)` for a single field.
class _$CategoryComparisonCWProxyImpl implements _$CategoryComparisonCWProxy {
  const _$CategoryComparisonCWProxyImpl(this._value);

  final CategoryComparison _value;

  @override
  CategoryComparison categoryId(int? categoryId) =>
      call(categoryId: categoryId);

  @override
  CategoryComparison category(String? category) => call(category: category);

  @override
  CategoryComparison current(num? current) => call(current: current);

  @override
  CategoryComparison previous(num? previous) => call(previous: previous);

  @override
  CategoryComparison change(Change? change) => call(change: change);

  @override
  CategoryComparison subCategories(
    List<SubCategoryComparison>? subCategories,
  ) => call(subCategories: subCategories);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `CategoryComparison(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// CategoryComparison(...).copyWith(id: 12, name: "My name")
  /// ```
  CategoryComparison call({
    Object? categoryId = const $CopyWithPlaceholder(),
    Object? category = const $CopyWithPlaceholder(),
    Object? current = const $CopyWithPlaceholder(),
    Object? previous = const $CopyWithPlaceholder(),
    Object? change = const $CopyWithPlaceholder(),
    Object? subCategories = const $CopyWithPlaceholder(),
  }) {
    return CategoryComparison(
      categoryId: categoryId == const $CopyWithPlaceholder()
          ? _value.categoryId
          // ignore: cast_nullable_to_non_nullable
          : categoryId as int?,
      category: category == const $CopyWithPlaceholder()
          ? _value.category
          // ignore: cast_nullable_to_non_nullable
          : category as String?,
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
      subCategories: subCategories == const $CopyWithPlaceholder()
          ? _value.subCategories
          // ignore: cast_nullable_to_non_nullable
          : subCategories as List<SubCategoryComparison>?,
    );
  }
}

extension $CategoryComparisonCopyWith on CategoryComparison {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfCategoryComparison.copyWith(...)` or `instanceOfCategoryComparison.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$CategoryComparisonCWProxy get copyWith =>
      _$CategoryComparisonCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

CategoryComparison _$CategoryComparisonFromJson(Map<String, dynamic> json) =>
    $checkedCreate('CategoryComparison', json, ($checkedConvert) {
      final val = CategoryComparison(
        categoryId: $checkedConvert('categoryId', (v) => (v as num?)?.toInt()),
        category: $checkedConvert('category', (v) => v as String?),
        current: $checkedConvert('current', (v) => v as num?),
        previous: $checkedConvert('previous', (v) => v as num?),
        change: $checkedConvert(
          'change',
          (v) => v == null ? null : Change.fromJson(v as Map<String, dynamic>),
        ),
        subCategories: $checkedConvert(
          'subCategories',
          (v) => (v as List<dynamic>?)
              ?.map(
                (e) =>
                    SubCategoryComparison.fromJson(e as Map<String, dynamic>),
              )
              .toList(),
        ),
      );
      return val;
    });

Map<String, dynamic> _$CategoryComparisonToJson(CategoryComparison instance) =>
    <String, dynamic>{
      'categoryId': ?instance.categoryId,
      'category': ?instance.category,
      'current': ?instance.current,
      'previous': ?instance.previous,
      'change': ?instance.change?.toJson(),
      'subCategories': ?instance.subCategories?.map((e) => e.toJson()).toList(),
    };
