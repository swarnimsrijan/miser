// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'spend_source.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$SpendSourceCWProxy {
  SpendSource key(String? key);

  SpendSource type(SpendSourceTypeEnum? type);

  SpendSource kind(SpendSourceKindEnum? kind);

  SpendSource id(int? id);

  SpendSource name(String? name);

  SpendSource bank(String? bank);

  SpendSource masked(String? masked);

  SpendSource spent(num? spent);

  SpendSource received(num? received);

  SpendSource transactionCount(int? transactionCount);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `SpendSource(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// SpendSource(...).copyWith(id: 12, name: "My name")
  /// ```
  SpendSource call({
    String? key,
    SpendSourceTypeEnum? type,
    SpendSourceKindEnum? kind,
    int? id,
    String? name,
    String? bank,
    String? masked,
    num? spent,
    num? received,
    int? transactionCount,
  });
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfSpendSource.copyWith(...)` or call `instanceOfSpendSource.copyWith.fieldName(value)` for a single field.
class _$SpendSourceCWProxyImpl implements _$SpendSourceCWProxy {
  const _$SpendSourceCWProxyImpl(this._value);

  final SpendSource _value;

  @override
  SpendSource key(String? key) => call(key: key);

  @override
  SpendSource type(SpendSourceTypeEnum? type) => call(type: type);

  @override
  SpendSource kind(SpendSourceKindEnum? kind) => call(kind: kind);

  @override
  SpendSource id(int? id) => call(id: id);

  @override
  SpendSource name(String? name) => call(name: name);

  @override
  SpendSource bank(String? bank) => call(bank: bank);

  @override
  SpendSource masked(String? masked) => call(masked: masked);

  @override
  SpendSource spent(num? spent) => call(spent: spent);

  @override
  SpendSource received(num? received) => call(received: received);

  @override
  SpendSource transactionCount(int? transactionCount) =>
      call(transactionCount: transactionCount);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `SpendSource(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// SpendSource(...).copyWith(id: 12, name: "My name")
  /// ```
  SpendSource call({
    Object? key = const $CopyWithPlaceholder(),
    Object? type = const $CopyWithPlaceholder(),
    Object? kind = const $CopyWithPlaceholder(),
    Object? id = const $CopyWithPlaceholder(),
    Object? name = const $CopyWithPlaceholder(),
    Object? bank = const $CopyWithPlaceholder(),
    Object? masked = const $CopyWithPlaceholder(),
    Object? spent = const $CopyWithPlaceholder(),
    Object? received = const $CopyWithPlaceholder(),
    Object? transactionCount = const $CopyWithPlaceholder(),
  }) {
    return SpendSource(
      key: key == const $CopyWithPlaceholder()
          ? _value.key
          // ignore: cast_nullable_to_non_nullable
          : key as String?,
      type: type == const $CopyWithPlaceholder()
          ? _value.type
          // ignore: cast_nullable_to_non_nullable
          : type as SpendSourceTypeEnum?,
      kind: kind == const $CopyWithPlaceholder()
          ? _value.kind
          // ignore: cast_nullable_to_non_nullable
          : kind as SpendSourceKindEnum?,
      id: id == const $CopyWithPlaceholder()
          ? _value.id
          // ignore: cast_nullable_to_non_nullable
          : id as int?,
      name: name == const $CopyWithPlaceholder()
          ? _value.name
          // ignore: cast_nullable_to_non_nullable
          : name as String?,
      bank: bank == const $CopyWithPlaceholder()
          ? _value.bank
          // ignore: cast_nullable_to_non_nullable
          : bank as String?,
      masked: masked == const $CopyWithPlaceholder()
          ? _value.masked
          // ignore: cast_nullable_to_non_nullable
          : masked as String?,
      spent: spent == const $CopyWithPlaceholder()
          ? _value.spent
          // ignore: cast_nullable_to_non_nullable
          : spent as num?,
      received: received == const $CopyWithPlaceholder()
          ? _value.received
          // ignore: cast_nullable_to_non_nullable
          : received as num?,
      transactionCount: transactionCount == const $CopyWithPlaceholder()
          ? _value.transactionCount
          // ignore: cast_nullable_to_non_nullable
          : transactionCount as int?,
    );
  }
}

extension $SpendSourceCopyWith on SpendSource {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfSpendSource.copyWith(...)` or `instanceOfSpendSource.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$SpendSourceCWProxy get copyWith => _$SpendSourceCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

SpendSource _$SpendSourceFromJson(Map<String, dynamic> json) =>
    $checkedCreate('SpendSource', json, ($checkedConvert) {
      final val = SpendSource(
        key: $checkedConvert('key', (v) => v as String?),
        type: $checkedConvert(
          'type',
          (v) => $enumDecodeNullable(_$SpendSourceTypeEnumEnumMap, v),
        ),
        kind: $checkedConvert(
          'kind',
          (v) => $enumDecodeNullable(_$SpendSourceKindEnumEnumMap, v),
        ),
        id: $checkedConvert('id', (v) => (v as num?)?.toInt()),
        name: $checkedConvert('name', (v) => v as String?),
        bank: $checkedConvert('bank', (v) => v as String?),
        masked: $checkedConvert('masked', (v) => v as String?),
        spent: $checkedConvert('spent', (v) => v as num?),
        received: $checkedConvert('received', (v) => v as num?),
        transactionCount: $checkedConvert(
          'transactionCount',
          (v) => (v as num?)?.toInt(),
        ),
      );
      return val;
    });

Map<String, dynamic> _$SpendSourceToJson(SpendSource instance) =>
    <String, dynamic>{
      'key': ?instance.key,
      'type': ?_$SpendSourceTypeEnumEnumMap[instance.type],
      'kind': ?_$SpendSourceKindEnumEnumMap[instance.kind],
      'id': ?instance.id,
      'name': ?instance.name,
      'bank': ?instance.bank,
      'masked': ?instance.masked,
      'spent': ?instance.spent,
      'received': ?instance.received,
      'transactionCount': ?instance.transactionCount,
    };

const _$SpendSourceTypeEnumEnumMap = {
  SpendSourceTypeEnum.ACCOUNT: 'ACCOUNT',
  SpendSourceTypeEnum.CARD: 'CARD',
};

const _$SpendSourceKindEnumEnumMap = {
  SpendSourceKindEnum.BANK: 'BANK',
  SpendSourceKindEnum.WALLET: 'WALLET',
  SpendSourceKindEnum.CARD: 'CARD',
};
