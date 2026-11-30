// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'merchant_spend.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$MerchantSpendCWProxy {
  MerchantSpend merchant(String? merchant);

  MerchantSpend totalSpent(num? totalSpent);

  MerchantSpend transactionCount(int? transactionCount);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `MerchantSpend(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// MerchantSpend(...).copyWith(id: 12, name: "My name")
  /// ```
  MerchantSpend call({
    String? merchant,
    num? totalSpent,
    int? transactionCount,
  });
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfMerchantSpend.copyWith(...)` or call `instanceOfMerchantSpend.copyWith.fieldName(value)` for a single field.
class _$MerchantSpendCWProxyImpl implements _$MerchantSpendCWProxy {
  const _$MerchantSpendCWProxyImpl(this._value);

  final MerchantSpend _value;

  @override
  MerchantSpend merchant(String? merchant) => call(merchant: merchant);

  @override
  MerchantSpend totalSpent(num? totalSpent) => call(totalSpent: totalSpent);

  @override
  MerchantSpend transactionCount(int? transactionCount) =>
      call(transactionCount: transactionCount);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `MerchantSpend(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// MerchantSpend(...).copyWith(id: 12, name: "My name")
  /// ```
  MerchantSpend call({
    Object? merchant = const $CopyWithPlaceholder(),
    Object? totalSpent = const $CopyWithPlaceholder(),
    Object? transactionCount = const $CopyWithPlaceholder(),
  }) {
    return MerchantSpend(
      merchant: merchant == const $CopyWithPlaceholder()
          ? _value.merchant
          // ignore: cast_nullable_to_non_nullable
          : merchant as String?,
      totalSpent: totalSpent == const $CopyWithPlaceholder()
          ? _value.totalSpent
          // ignore: cast_nullable_to_non_nullable
          : totalSpent as num?,
      transactionCount: transactionCount == const $CopyWithPlaceholder()
          ? _value.transactionCount
          // ignore: cast_nullable_to_non_nullable
          : transactionCount as int?,
    );
  }
}

extension $MerchantSpendCopyWith on MerchantSpend {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfMerchantSpend.copyWith(...)` or `instanceOfMerchantSpend.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$MerchantSpendCWProxy get copyWith => _$MerchantSpendCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

MerchantSpend _$MerchantSpendFromJson(Map<String, dynamic> json) =>
    $checkedCreate('MerchantSpend', json, ($checkedConvert) {
      final val = MerchantSpend(
        merchant: $checkedConvert('merchant', (v) => v as String?),
        totalSpent: $checkedConvert('totalSpent', (v) => v as num?),
        transactionCount: $checkedConvert(
          'transactionCount',
          (v) => (v as num?)?.toInt(),
        ),
      );
      return val;
    });

Map<String, dynamic> _$MerchantSpendToJson(MerchantSpend instance) =>
    <String, dynamic>{
      'merchant': ?instance.merchant,
      'totalSpent': ?instance.totalSpent,
      'transactionCount': ?instance.transactionCount,
    };
