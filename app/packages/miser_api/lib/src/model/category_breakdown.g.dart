// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'category_breakdown.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$CategoryBreakdownCWProxy {
  CategoryBreakdown categoryId(int? categoryId);

  CategoryBreakdown category(String? category);

  CategoryBreakdown spent(num? spent);

  CategoryBreakdown transactionCount(int? transactionCount);

  CategoryBreakdown subCategories(List<SubCategorySpend>? subCategories);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `CategoryBreakdown(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// CategoryBreakdown(...).copyWith(id: 12, name: "My name")
  /// ```
  CategoryBreakdown call({
    int? categoryId,
    String? category,
    num? spent,
    int? transactionCount,
    List<SubCategorySpend>? subCategories,
  });
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfCategoryBreakdown.copyWith(...)` or call `instanceOfCategoryBreakdown.copyWith.fieldName(value)` for a single field.
class _$CategoryBreakdownCWProxyImpl implements _$CategoryBreakdownCWProxy {
  const _$CategoryBreakdownCWProxyImpl(this._value);

  final CategoryBreakdown _value;

  @override
  CategoryBreakdown categoryId(int? categoryId) => call(categoryId: categoryId);

  @override
  CategoryBreakdown category(String? category) => call(category: category);

  @override
  CategoryBreakdown spent(num? spent) => call(spent: spent);

  @override
  CategoryBreakdown transactionCount(int? transactionCount) =>
      call(transactionCount: transactionCount);

  @override
  CategoryBreakdown subCategories(List<SubCategorySpend>? subCategories) =>
      call(subCategories: subCategories);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `CategoryBreakdown(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// CategoryBreakdown(...).copyWith(id: 12, name: "My name")
  /// ```
  CategoryBreakdown call({
    Object? categoryId = const $CopyWithPlaceholder(),
    Object? category = const $CopyWithPlaceholder(),
    Object? spent = const $CopyWithPlaceholder(),
    Object? transactionCount = const $CopyWithPlaceholder(),
    Object? subCategories = const $CopyWithPlaceholder(),
  }) {
    return CategoryBreakdown(
      categoryId: categoryId == const $CopyWithPlaceholder()
          ? _value.categoryId
          // ignore: cast_nullable_to_non_nullable
          : categoryId as int?,
      category: category == const $CopyWithPlaceholder()
          ? _value.category
          // ignore: cast_nullable_to_non_nullable
          : category as String?,
      spent: spent == const $CopyWithPlaceholder()
          ? _value.spent
          // ignore: cast_nullable_to_non_nullable
          : spent as num?,
      transactionCount: transactionCount == const $CopyWithPlaceholder()
          ? _value.transactionCount
          // ignore: cast_nullable_to_non_nullable
          : transactionCount as int?,
      subCategories: subCategories == const $CopyWithPlaceholder()
          ? _value.subCategories
          // ignore: cast_nullable_to_non_nullable
          : subCategories as List<SubCategorySpend>?,
    );
  }
}

extension $CategoryBreakdownCopyWith on CategoryBreakdown {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfCategoryBreakdown.copyWith(...)` or `instanceOfCategoryBreakdown.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$CategoryBreakdownCWProxy get copyWith =>
      _$CategoryBreakdownCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

CategoryBreakdown _$CategoryBreakdownFromJson(Map<String, dynamic> json) =>
    $checkedCreate('CategoryBreakdown', json, ($checkedConvert) {
      final val = CategoryBreakdown(
        categoryId: $checkedConvert('categoryId', (v) => (v as num?)?.toInt()),
        category: $checkedConvert('category', (v) => v as String?),
        spent: $checkedConvert('spent', (v) => v as num?),
        transactionCount: $checkedConvert(
          'transactionCount',
          (v) => (v as num?)?.toInt(),
        ),
        subCategories: $checkedConvert(
          'subCategories',
          (v) => (v as List<dynamic>?)
              ?.map((e) => SubCategorySpend.fromJson(e as Map<String, dynamic>))
              .toList(),
        ),
      );
      return val;
    });

Map<String, dynamic> _$CategoryBreakdownToJson(CategoryBreakdown instance) =>
    <String, dynamic>{
      'categoryId': ?instance.categoryId,
      'category': ?instance.category,
      'spent': ?instance.spent,
      'transactionCount': ?instance.transactionCount,
      'subCategories': ?instance.subCategories?.map((e) => e.toJson()).toList(),
    };
