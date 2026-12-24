// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'health_item.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$HealthItemCWProxy {
  HealthItem categoryId(int? categoryId);

  HealthItem category(String? category);

  HealthItem subCategoryId(int? subCategoryId);

  HealthItem subCategory(String? subCategory);

  HealthItem spent(num? spent);

  HealthItem previous(num? previous);

  HealthItem transactionCount(int? transactionCount);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `HealthItem(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// HealthItem(...).copyWith(id: 12, name: "My name")
  /// ```
  HealthItem call({
    int? categoryId,
    String? category,
    int? subCategoryId,
    String? subCategory,
    num? spent,
    num? previous,
    int? transactionCount,
  });
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfHealthItem.copyWith(...)` or call `instanceOfHealthItem.copyWith.fieldName(value)` for a single field.
class _$HealthItemCWProxyImpl implements _$HealthItemCWProxy {
  const _$HealthItemCWProxyImpl(this._value);

  final HealthItem _value;

  @override
  HealthItem categoryId(int? categoryId) => call(categoryId: categoryId);

  @override
  HealthItem category(String? category) => call(category: category);

  @override
  HealthItem subCategoryId(int? subCategoryId) =>
      call(subCategoryId: subCategoryId);

  @override
  HealthItem subCategory(String? subCategory) => call(subCategory: subCategory);

  @override
  HealthItem spent(num? spent) => call(spent: spent);

  @override
  HealthItem previous(num? previous) => call(previous: previous);

  @override
  HealthItem transactionCount(int? transactionCount) =>
      call(transactionCount: transactionCount);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `HealthItem(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// HealthItem(...).copyWith(id: 12, name: "My name")
  /// ```
  HealthItem call({
    Object? categoryId = const $CopyWithPlaceholder(),
    Object? category = const $CopyWithPlaceholder(),
    Object? subCategoryId = const $CopyWithPlaceholder(),
    Object? subCategory = const $CopyWithPlaceholder(),
    Object? spent = const $CopyWithPlaceholder(),
    Object? previous = const $CopyWithPlaceholder(),
    Object? transactionCount = const $CopyWithPlaceholder(),
  }) {
    return HealthItem(
      categoryId: categoryId == const $CopyWithPlaceholder()
          ? _value.categoryId
          // ignore: cast_nullable_to_non_nullable
          : categoryId as int?,
      category: category == const $CopyWithPlaceholder()
          ? _value.category
          // ignore: cast_nullable_to_non_nullable
          : category as String?,
      subCategoryId: subCategoryId == const $CopyWithPlaceholder()
          ? _value.subCategoryId
          // ignore: cast_nullable_to_non_nullable
          : subCategoryId as int?,
      subCategory: subCategory == const $CopyWithPlaceholder()
          ? _value.subCategory
          // ignore: cast_nullable_to_non_nullable
          : subCategory as String?,
      spent: spent == const $CopyWithPlaceholder()
          ? _value.spent
          // ignore: cast_nullable_to_non_nullable
          : spent as num?,
      previous: previous == const $CopyWithPlaceholder()
          ? _value.previous
          // ignore: cast_nullable_to_non_nullable
          : previous as num?,
      transactionCount: transactionCount == const $CopyWithPlaceholder()
          ? _value.transactionCount
          // ignore: cast_nullable_to_non_nullable
          : transactionCount as int?,
    );
  }
}

extension $HealthItemCopyWith on HealthItem {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfHealthItem.copyWith(...)` or `instanceOfHealthItem.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$HealthItemCWProxy get copyWith => _$HealthItemCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

HealthItem _$HealthItemFromJson(Map<String, dynamic> json) =>
    $checkedCreate('HealthItem', json, ($checkedConvert) {
      final val = HealthItem(
        categoryId: $checkedConvert('categoryId', (v) => (v as num?)?.toInt()),
        category: $checkedConvert('category', (v) => v as String?),
        subCategoryId: $checkedConvert(
          'subCategoryId',
          (v) => (v as num?)?.toInt(),
        ),
        subCategory: $checkedConvert('subCategory', (v) => v as String?),
        spent: $checkedConvert('spent', (v) => v as num?),
        previous: $checkedConvert('previous', (v) => v as num?),
        transactionCount: $checkedConvert(
          'transactionCount',
          (v) => (v as num?)?.toInt(),
        ),
      );
      return val;
    });

Map<String, dynamic> _$HealthItemToJson(HealthItem instance) =>
    <String, dynamic>{
      'categoryId': ?instance.categoryId,
      'category': ?instance.category,
      'subCategoryId': ?instance.subCategoryId,
      'subCategory': ?instance.subCategory,
      'spent': ?instance.spent,
      'previous': ?instance.previous,
      'transactionCount': ?instance.transactionCount,
    };
