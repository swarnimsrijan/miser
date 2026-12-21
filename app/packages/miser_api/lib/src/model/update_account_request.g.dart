// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'update_account_request.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$UpdateAccountRequestCWProxy {
  UpdateAccountRequest bankId(int bankId);

  UpdateAccountRequest nickname(String? nickname);

  UpdateAccountRequest accountNumberMasked(String? accountNumberMasked);

  UpdateAccountRequest accountType(
    UpdateAccountRequestAccountTypeEnum accountType,
  );

  UpdateAccountRequest currency(String currency);

  UpdateAccountRequest status(String? status);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `UpdateAccountRequest(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// UpdateAccountRequest(...).copyWith(id: 12, name: "My name")
  /// ```
  UpdateAccountRequest call({
    int bankId,
    String? nickname,
    String? accountNumberMasked,
    UpdateAccountRequestAccountTypeEnum accountType,
    String currency,
    String? status,
  });
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfUpdateAccountRequest.copyWith(...)` or call `instanceOfUpdateAccountRequest.copyWith.fieldName(value)` for a single field.
class _$UpdateAccountRequestCWProxyImpl
    implements _$UpdateAccountRequestCWProxy {
  const _$UpdateAccountRequestCWProxyImpl(this._value);

  final UpdateAccountRequest _value;

  @override
  UpdateAccountRequest bankId(int bankId) => call(bankId: bankId);

  @override
  UpdateAccountRequest nickname(String? nickname) => call(nickname: nickname);

  @override
  UpdateAccountRequest accountNumberMasked(String? accountNumberMasked) =>
      call(accountNumberMasked: accountNumberMasked);

  @override
  UpdateAccountRequest accountType(
    UpdateAccountRequestAccountTypeEnum accountType,
  ) => call(accountType: accountType);

  @override
  UpdateAccountRequest currency(String currency) => call(currency: currency);

  @override
  UpdateAccountRequest status(String? status) => call(status: status);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `UpdateAccountRequest(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// UpdateAccountRequest(...).copyWith(id: 12, name: "My name")
  /// ```
  UpdateAccountRequest call({
    Object? bankId = const $CopyWithPlaceholder(),
    Object? nickname = const $CopyWithPlaceholder(),
    Object? accountNumberMasked = const $CopyWithPlaceholder(),
    Object? accountType = const $CopyWithPlaceholder(),
    Object? currency = const $CopyWithPlaceholder(),
    Object? status = const $CopyWithPlaceholder(),
  }) {
    return UpdateAccountRequest(
      bankId: bankId == const $CopyWithPlaceholder() || bankId == null
          ? _value.bankId
          // ignore: cast_nullable_to_non_nullable
          : bankId as int,
      nickname: nickname == const $CopyWithPlaceholder()
          ? _value.nickname
          // ignore: cast_nullable_to_non_nullable
          : nickname as String?,
      accountNumberMasked: accountNumberMasked == const $CopyWithPlaceholder()
          ? _value.accountNumberMasked
          // ignore: cast_nullable_to_non_nullable
          : accountNumberMasked as String?,
      accountType:
          accountType == const $CopyWithPlaceholder() || accountType == null
          ? _value.accountType
          // ignore: cast_nullable_to_non_nullable
          : accountType as UpdateAccountRequestAccountTypeEnum,
      currency: currency == const $CopyWithPlaceholder() || currency == null
          ? _value.currency
          // ignore: cast_nullable_to_non_nullable
          : currency as String,
      status: status == const $CopyWithPlaceholder()
          ? _value.status
          // ignore: cast_nullable_to_non_nullable
          : status as String?,
    );
  }
}

extension $UpdateAccountRequestCopyWith on UpdateAccountRequest {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfUpdateAccountRequest.copyWith(...)` or `instanceOfUpdateAccountRequest.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$UpdateAccountRequestCWProxy get copyWith =>
      _$UpdateAccountRequestCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

UpdateAccountRequest _$UpdateAccountRequestFromJson(
  Map<String, dynamic> json,
) => $checkedCreate('UpdateAccountRequest', json, ($checkedConvert) {
  $checkKeys(json, requiredKeys: const ['bankId', 'accountType', 'currency']);
  final val = UpdateAccountRequest(
    bankId: $checkedConvert('bankId', (v) => (v as num).toInt()),
    nickname: $checkedConvert('nickname', (v) => v as String?),
    accountNumberMasked: $checkedConvert(
      'accountNumberMasked',
      (v) => v as String?,
    ),
    accountType: $checkedConvert(
      'accountType',
      (v) => $enumDecode(_$UpdateAccountRequestAccountTypeEnumEnumMap, v),
    ),
    currency: $checkedConvert('currency', (v) => v as String),
    status: $checkedConvert('status', (v) => v as String?),
  );
  return val;
});

Map<String, dynamic> _$UpdateAccountRequestToJson(
  UpdateAccountRequest instance,
) => <String, dynamic>{
  'bankId': instance.bankId,
  'nickname': ?instance.nickname,
  'accountNumberMasked': ?instance.accountNumberMasked,
  'accountType':
      _$UpdateAccountRequestAccountTypeEnumEnumMap[instance.accountType]!,
  'currency': instance.currency,
  'status': ?instance.status,
};

const _$UpdateAccountRequestAccountTypeEnumEnumMap = {
  UpdateAccountRequestAccountTypeEnum.SAVINGS: 'SAVINGS',
  UpdateAccountRequestAccountTypeEnum.CURRENT: 'CURRENT',
  UpdateAccountRequestAccountTypeEnum.SALARY: 'SALARY',
  UpdateAccountRequestAccountTypeEnum.FD: 'FD',
  UpdateAccountRequestAccountTypeEnum.RD: 'RD',
  UpdateAccountRequestAccountTypeEnum.WALLET: 'WALLET',
};
