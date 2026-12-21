// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'brand_spend.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$BrandSpendCWProxy {
  BrandSpend brand(String? brand);

  BrandSpend spent(num? spent);

  BrandSpend transactionCount(int? transactionCount);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `BrandSpend(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// BrandSpend(...).copyWith(id: 12, name: "My name")
  /// ```
  BrandSpend call({String? brand, num? spent, int? transactionCount});
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfBrandSpend.copyWith(...)` or call `instanceOfBrandSpend.copyWith.fieldName(value)` for a single field.
class _$BrandSpendCWProxyImpl implements _$BrandSpendCWProxy {
  const _$BrandSpendCWProxyImpl(this._value);

  final BrandSpend _value;

  @override
  BrandSpend brand(String? brand) => call(brand: brand);

  @override
  BrandSpend spent(num? spent) => call(spent: spent);

  @override
  BrandSpend transactionCount(int? transactionCount) =>
      call(transactionCount: transactionCount);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `BrandSpend(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// BrandSpend(...).copyWith(id: 12, name: "My name")
  /// ```
  BrandSpend call({
    Object? brand = const $CopyWithPlaceholder(),
    Object? spent = const $CopyWithPlaceholder(),
    Object? transactionCount = const $CopyWithPlaceholder(),
  }) {
    return BrandSpend(
      brand: brand == const $CopyWithPlaceholder()
          ? _value.brand
          // ignore: cast_nullable_to_non_nullable
          : brand as String?,
      spent: spent == const $CopyWithPlaceholder()
          ? _value.spent
          // ignore: cast_nullable_to_non_nullable
          : spent as num?,
      transactionCount: transactionCount == const $CopyWithPlaceholder()
          ? _value.transactionCount
          // ignore: cast_nullable_to_non_nullable
          : transactionCount as int?,
    );
  }
}

extension $BrandSpendCopyWith on BrandSpend {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfBrandSpend.copyWith(...)` or `instanceOfBrandSpend.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$BrandSpendCWProxy get copyWith => _$BrandSpendCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

BrandSpend _$BrandSpendFromJson(Map<String, dynamic> json) =>
    $checkedCreate('BrandSpend', json, ($checkedConvert) {
      final val = BrandSpend(
        brand: $checkedConvert('brand', (v) => v as String?),
        spent: $checkedConvert('spent', (v) => v as num?),
        transactionCount: $checkedConvert(
          'transactionCount',
          (v) => (v as num?)?.toInt(),
        ),
      );
      return val;
    });

Map<String, dynamic> _$BrandSpendToJson(BrandSpend instance) =>
    <String, dynamic>{
      'brand': ?instance.brand,
      'spent': ?instance.spent,
      'transactionCount': ?instance.transactionCount,
    };
