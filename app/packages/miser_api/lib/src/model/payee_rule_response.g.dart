// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'payee_rule_response.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$PayeeRuleResponseCWProxy {
  PayeeRuleResponse id(int? id);

  PayeeRuleResponse pattern(String? pattern);

  PayeeRuleResponse categoryId(int? categoryId);

  PayeeRuleResponse category(String? category);

  PayeeRuleResponse subCategoryId(int? subCategoryId);

  PayeeRuleResponse subCategory(String? subCategory);

  PayeeRuleResponse brand(String? brand);

  PayeeRuleResponse updatedAt(DateTime? updatedAt);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `PayeeRuleResponse(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// PayeeRuleResponse(...).copyWith(id: 12, name: "My name")
  /// ```
  PayeeRuleResponse call({
    int? id,
    String? pattern,
    int? categoryId,
    String? category,
    int? subCategoryId,
    String? subCategory,
    String? brand,
    DateTime? updatedAt,
  });
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfPayeeRuleResponse.copyWith(...)` or call `instanceOfPayeeRuleResponse.copyWith.fieldName(value)` for a single field.
class _$PayeeRuleResponseCWProxyImpl implements _$PayeeRuleResponseCWProxy {
  const _$PayeeRuleResponseCWProxyImpl(this._value);

  final PayeeRuleResponse _value;

  @override
  PayeeRuleResponse id(int? id) => call(id: id);

  @override
  PayeeRuleResponse pattern(String? pattern) => call(pattern: pattern);

  @override
  PayeeRuleResponse categoryId(int? categoryId) => call(categoryId: categoryId);

  @override
  PayeeRuleResponse category(String? category) => call(category: category);

  @override
  PayeeRuleResponse subCategoryId(int? subCategoryId) =>
      call(subCategoryId: subCategoryId);

  @override
  PayeeRuleResponse subCategory(String? subCategory) =>
      call(subCategory: subCategory);

  @override
  PayeeRuleResponse brand(String? brand) => call(brand: brand);

  @override
  PayeeRuleResponse updatedAt(DateTime? updatedAt) =>
      call(updatedAt: updatedAt);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `PayeeRuleResponse(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// PayeeRuleResponse(...).copyWith(id: 12, name: "My name")
  /// ```
  PayeeRuleResponse call({
    Object? id = const $CopyWithPlaceholder(),
    Object? pattern = const $CopyWithPlaceholder(),
    Object? categoryId = const $CopyWithPlaceholder(),
    Object? category = const $CopyWithPlaceholder(),
    Object? subCategoryId = const $CopyWithPlaceholder(),
    Object? subCategory = const $CopyWithPlaceholder(),
    Object? brand = const $CopyWithPlaceholder(),
    Object? updatedAt = const $CopyWithPlaceholder(),
  }) {
    return PayeeRuleResponse(
      id: id == const $CopyWithPlaceholder()
          ? _value.id
          // ignore: cast_nullable_to_non_nullable
          : id as int?,
      pattern: pattern == const $CopyWithPlaceholder()
          ? _value.pattern
          // ignore: cast_nullable_to_non_nullable
          : pattern as String?,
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
      brand: brand == const $CopyWithPlaceholder()
          ? _value.brand
          // ignore: cast_nullable_to_non_nullable
          : brand as String?,
      updatedAt: updatedAt == const $CopyWithPlaceholder()
          ? _value.updatedAt
          // ignore: cast_nullable_to_non_nullable
          : updatedAt as DateTime?,
    );
  }
}

extension $PayeeRuleResponseCopyWith on PayeeRuleResponse {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfPayeeRuleResponse.copyWith(...)` or `instanceOfPayeeRuleResponse.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$PayeeRuleResponseCWProxy get copyWith =>
      _$PayeeRuleResponseCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

PayeeRuleResponse _$PayeeRuleResponseFromJson(Map<String, dynamic> json) =>
    $checkedCreate('PayeeRuleResponse', json, ($checkedConvert) {
      final val = PayeeRuleResponse(
        id: $checkedConvert('id', (v) => (v as num?)?.toInt()),
        pattern: $checkedConvert('pattern', (v) => v as String?),
        categoryId: $checkedConvert('categoryId', (v) => (v as num?)?.toInt()),
        category: $checkedConvert('category', (v) => v as String?),
        subCategoryId: $checkedConvert(
          'subCategoryId',
          (v) => (v as num?)?.toInt(),
        ),
        subCategory: $checkedConvert('subCategory', (v) => v as String?),
        brand: $checkedConvert('brand', (v) => v as String?),
        updatedAt: $checkedConvert(
          'updatedAt',
          (v) => v == null ? null : DateTime.parse(v as String),
        ),
      );
      return val;
    });

Map<String, dynamic> _$PayeeRuleResponseToJson(PayeeRuleResponse instance) =>
    <String, dynamic>{
      'id': ?instance.id,
      'pattern': ?instance.pattern,
      'categoryId': ?instance.categoryId,
      'category': ?instance.category,
      'subCategoryId': ?instance.subCategoryId,
      'subCategory': ?instance.subCategory,
      'brand': ?instance.brand,
      'updatedAt': ?instance.updatedAt?.toIso8601String(),
    };
