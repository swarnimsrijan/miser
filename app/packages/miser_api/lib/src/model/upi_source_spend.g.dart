// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'upi_source_spend.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$UpiSourceSpendCWProxy {
  UpiSourceSpend sourceKey(String? sourceKey);

  UpiSourceSpend sourceName(String? sourceName);

  UpiSourceSpend spent(num? spent);

  UpiSourceSpend transactionCount(int? transactionCount);

  UpiSourceSpend upiIds(List<UpiHandle>? upiIds);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `UpiSourceSpend(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// UpiSourceSpend(...).copyWith(id: 12, name: "My name")
  /// ```
  UpiSourceSpend call({
    String? sourceKey,
    String? sourceName,
    num? spent,
    int? transactionCount,
    List<UpiHandle>? upiIds,
  });
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfUpiSourceSpend.copyWith(...)` or call `instanceOfUpiSourceSpend.copyWith.fieldName(value)` for a single field.
class _$UpiSourceSpendCWProxyImpl implements _$UpiSourceSpendCWProxy {
  const _$UpiSourceSpendCWProxyImpl(this._value);

  final UpiSourceSpend _value;

  @override
  UpiSourceSpend sourceKey(String? sourceKey) => call(sourceKey: sourceKey);

  @override
  UpiSourceSpend sourceName(String? sourceName) => call(sourceName: sourceName);

  @override
  UpiSourceSpend spent(num? spent) => call(spent: spent);

  @override
  UpiSourceSpend transactionCount(int? transactionCount) =>
      call(transactionCount: transactionCount);

  @override
  UpiSourceSpend upiIds(List<UpiHandle>? upiIds) => call(upiIds: upiIds);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `UpiSourceSpend(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// UpiSourceSpend(...).copyWith(id: 12, name: "My name")
  /// ```
  UpiSourceSpend call({
    Object? sourceKey = const $CopyWithPlaceholder(),
    Object? sourceName = const $CopyWithPlaceholder(),
    Object? spent = const $CopyWithPlaceholder(),
    Object? transactionCount = const $CopyWithPlaceholder(),
    Object? upiIds = const $CopyWithPlaceholder(),
  }) {
    return UpiSourceSpend(
      sourceKey: sourceKey == const $CopyWithPlaceholder()
          ? _value.sourceKey
          // ignore: cast_nullable_to_non_nullable
          : sourceKey as String?,
      sourceName: sourceName == const $CopyWithPlaceholder()
          ? _value.sourceName
          // ignore: cast_nullable_to_non_nullable
          : sourceName as String?,
      spent: spent == const $CopyWithPlaceholder()
          ? _value.spent
          // ignore: cast_nullable_to_non_nullable
          : spent as num?,
      transactionCount: transactionCount == const $CopyWithPlaceholder()
          ? _value.transactionCount
          // ignore: cast_nullable_to_non_nullable
          : transactionCount as int?,
      upiIds: upiIds == const $CopyWithPlaceholder()
          ? _value.upiIds
          // ignore: cast_nullable_to_non_nullable
          : upiIds as List<UpiHandle>?,
    );
  }
}

extension $UpiSourceSpendCopyWith on UpiSourceSpend {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfUpiSourceSpend.copyWith(...)` or `instanceOfUpiSourceSpend.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$UpiSourceSpendCWProxy get copyWith => _$UpiSourceSpendCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

UpiSourceSpend _$UpiSourceSpendFromJson(Map<String, dynamic> json) =>
    $checkedCreate('UpiSourceSpend', json, ($checkedConvert) {
      final val = UpiSourceSpend(
        sourceKey: $checkedConvert('sourceKey', (v) => v as String?),
        sourceName: $checkedConvert('sourceName', (v) => v as String?),
        spent: $checkedConvert('spent', (v) => v as num?),
        transactionCount: $checkedConvert(
          'transactionCount',
          (v) => (v as num?)?.toInt(),
        ),
        upiIds: $checkedConvert(
          'upiIds',
          (v) => (v as List<dynamic>?)
              ?.map((e) => UpiHandle.fromJson(e as Map<String, dynamic>))
              .toList(),
        ),
      );
      return val;
    });

Map<String, dynamic> _$UpiSourceSpendToJson(UpiSourceSpend instance) =>
    <String, dynamic>{
      'sourceKey': ?instance.sourceKey,
      'sourceName': ?instance.sourceName,
      'spent': ?instance.spent,
      'transactionCount': ?instance.transactionCount,
      'upiIds': ?instance.upiIds?.map((e) => e.toJson()).toList(),
    };
