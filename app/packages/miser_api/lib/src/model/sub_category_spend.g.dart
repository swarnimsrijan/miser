// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'sub_category_spend.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$SubCategorySpendCWProxy {
  SubCategorySpend subCategoryId(int? subCategoryId);

  SubCategorySpend subCategory(String? subCategory);

  SubCategorySpend spent(num? spent);

  SubCategorySpend transactionCount(int? transactionCount);

  SubCategorySpend brands(List<BrandSpend>? brands);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `SubCategorySpend(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// SubCategorySpend(...).copyWith(id: 12, name: "My name")
  /// ```
  SubCategorySpend call({
    int? subCategoryId,
    String? subCategory,
    num? spent,
    int? transactionCount,
    List<BrandSpend>? brands,
  });
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfSubCategorySpend.copyWith(...)` or call `instanceOfSubCategorySpend.copyWith.fieldName(value)` for a single field.
class _$SubCategorySpendCWProxyImpl implements _$SubCategorySpendCWProxy {
  const _$SubCategorySpendCWProxyImpl(this._value);

  final SubCategorySpend _value;

  @override
  SubCategorySpend subCategoryId(int? subCategoryId) =>
      call(subCategoryId: subCategoryId);

  @override
  SubCategorySpend subCategory(String? subCategory) =>
      call(subCategory: subCategory);

  @override
  SubCategorySpend spent(num? spent) => call(spent: spent);

  @override
  SubCategorySpend transactionCount(int? transactionCount) =>
      call(transactionCount: transactionCount);

  @override
  SubCategorySpend brands(List<BrandSpend>? brands) => call(brands: brands);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `SubCategorySpend(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// SubCategorySpend(...).copyWith(id: 12, name: "My name")
  /// ```
  SubCategorySpend call({
    Object? subCategoryId = const $CopyWithPlaceholder(),
    Object? subCategory = const $CopyWithPlaceholder(),
    Object? spent = const $CopyWithPlaceholder(),
    Object? transactionCount = const $CopyWithPlaceholder(),
    Object? brands = const $CopyWithPlaceholder(),
  }) {
    return SubCategorySpend(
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
      transactionCount: transactionCount == const $CopyWithPlaceholder()
          ? _value.transactionCount
          // ignore: cast_nullable_to_non_nullable
          : transactionCount as int?,
      brands: brands == const $CopyWithPlaceholder()
          ? _value.brands
          // ignore: cast_nullable_to_non_nullable
          : brands as List<BrandSpend>?,
    );
  }
}

extension $SubCategorySpendCopyWith on SubCategorySpend {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfSubCategorySpend.copyWith(...)` or `instanceOfSubCategorySpend.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$SubCategorySpendCWProxy get copyWith => _$SubCategorySpendCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

SubCategorySpend _$SubCategorySpendFromJson(Map<String, dynamic> json) =>
    $checkedCreate('SubCategorySpend', json, ($checkedConvert) {
      final val = SubCategorySpend(
        subCategoryId: $checkedConvert(
          'subCategoryId',
          (v) => (v as num?)?.toInt(),
        ),
        subCategory: $checkedConvert('subCategory', (v) => v as String?),
        spent: $checkedConvert('spent', (v) => v as num?),
        transactionCount: $checkedConvert(
          'transactionCount',
          (v) => (v as num?)?.toInt(),
        ),
        brands: $checkedConvert(
          'brands',
          (v) => (v as List<dynamic>?)
              ?.map((e) => BrandSpend.fromJson(e as Map<String, dynamic>))
              .toList(),
        ),
      );
      return val;
    });

Map<String, dynamic> _$SubCategorySpendToJson(SubCategorySpend instance) =>
    <String, dynamic>{
      'subCategoryId': ?instance.subCategoryId,
      'subCategory': ?instance.subCategory,
      'spent': ?instance.spent,
      'transactionCount': ?instance.transactionCount,
      'brands': ?instance.brands?.map((e) => e.toJson()).toList(),
    };
