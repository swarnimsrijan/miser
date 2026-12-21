// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'payee_rule_request.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$PayeeRuleRequestCWProxy {
  PayeeRuleRequest transactionId(int transactionId);

  PayeeRuleRequest categoryId(int categoryId);

  PayeeRuleRequest subCategoryId(int? subCategoryId);

  PayeeRuleRequest brand(String? brand);

  PayeeRuleRequest pattern(String? pattern);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `PayeeRuleRequest(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// PayeeRuleRequest(...).copyWith(id: 12, name: "My name")
  /// ```
  PayeeRuleRequest call({
    int transactionId,
    int categoryId,
    int? subCategoryId,
    String? brand,
    String? pattern,
  });
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfPayeeRuleRequest.copyWith(...)` or call `instanceOfPayeeRuleRequest.copyWith.fieldName(value)` for a single field.
class _$PayeeRuleRequestCWProxyImpl implements _$PayeeRuleRequestCWProxy {
  const _$PayeeRuleRequestCWProxyImpl(this._value);

  final PayeeRuleRequest _value;

  @override
  PayeeRuleRequest transactionId(int transactionId) =>
      call(transactionId: transactionId);

  @override
  PayeeRuleRequest categoryId(int categoryId) => call(categoryId: categoryId);

  @override
  PayeeRuleRequest subCategoryId(int? subCategoryId) =>
      call(subCategoryId: subCategoryId);

  @override
  PayeeRuleRequest brand(String? brand) => call(brand: brand);

  @override
  PayeeRuleRequest pattern(String? pattern) => call(pattern: pattern);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `PayeeRuleRequest(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// PayeeRuleRequest(...).copyWith(id: 12, name: "My name")
  /// ```
  PayeeRuleRequest call({
    Object? transactionId = const $CopyWithPlaceholder(),
    Object? categoryId = const $CopyWithPlaceholder(),
    Object? subCategoryId = const $CopyWithPlaceholder(),
    Object? brand = const $CopyWithPlaceholder(),
    Object? pattern = const $CopyWithPlaceholder(),
  }) {
    return PayeeRuleRequest(
      transactionId:
          transactionId == const $CopyWithPlaceholder() || transactionId == null
          ? _value.transactionId
          // ignore: cast_nullable_to_non_nullable
          : transactionId as int,
      categoryId:
          categoryId == const $CopyWithPlaceholder() || categoryId == null
          ? _value.categoryId
          // ignore: cast_nullable_to_non_nullable
          : categoryId as int,
      subCategoryId: subCategoryId == const $CopyWithPlaceholder()
          ? _value.subCategoryId
          // ignore: cast_nullable_to_non_nullable
          : subCategoryId as int?,
      brand: brand == const $CopyWithPlaceholder()
          ? _value.brand
          // ignore: cast_nullable_to_non_nullable
          : brand as String?,
      pattern: pattern == const $CopyWithPlaceholder()
          ? _value.pattern
          // ignore: cast_nullable_to_non_nullable
          : pattern as String?,
    );
  }
}

extension $PayeeRuleRequestCopyWith on PayeeRuleRequest {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfPayeeRuleRequest.copyWith(...)` or `instanceOfPayeeRuleRequest.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$PayeeRuleRequestCWProxy get copyWith => _$PayeeRuleRequestCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

PayeeRuleRequest _$PayeeRuleRequestFromJson(Map<String, dynamic> json) =>
    $checkedCreate('PayeeRuleRequest', json, ($checkedConvert) {
      $checkKeys(json, requiredKeys: const ['transactionId', 'categoryId']);
      final val = PayeeRuleRequest(
        transactionId: $checkedConvert(
          'transactionId',
          (v) => (v as num).toInt(),
        ),
        categoryId: $checkedConvert('categoryId', (v) => (v as num).toInt()),
        subCategoryId: $checkedConvert(
          'subCategoryId',
          (v) => (v as num?)?.toInt(),
        ),
        brand: $checkedConvert('brand', (v) => v as String?),
        pattern: $checkedConvert('pattern', (v) => v as String?),
      );
      return val;
    });

Map<String, dynamic> _$PayeeRuleRequestToJson(PayeeRuleRequest instance) =>
    <String, dynamic>{
      'transactionId': instance.transactionId,
      'categoryId': instance.categoryId,
      'subCategoryId': ?instance.subCategoryId,
      'brand': ?instance.brand,
      'pattern': ?instance.pattern,
    };
