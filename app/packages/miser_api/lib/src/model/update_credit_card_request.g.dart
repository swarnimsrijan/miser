// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'update_credit_card_request.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$UpdateCreditCardRequestCWProxy {
  UpdateCreditCardRequest bankId(int bankId);

  UpdateCreditCardRequest cardName(String cardName);

  UpdateCreditCardRequest maskedNumber(String? maskedNumber);

  UpdateCreditCardRequest creditLimit(num? creditLimit);

  UpdateCreditCardRequest billingDate(int? billingDate);

  UpdateCreditCardRequest dueDate(int? dueDate);

  UpdateCreditCardRequest currency(String currency);

  UpdateCreditCardRequest status(String? status);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `UpdateCreditCardRequest(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// UpdateCreditCardRequest(...).copyWith(id: 12, name: "My name")
  /// ```
  UpdateCreditCardRequest call({
    int bankId,
    String cardName,
    String? maskedNumber,
    num? creditLimit,
    int? billingDate,
    int? dueDate,
    String currency,
    String? status,
  });
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfUpdateCreditCardRequest.copyWith(...)` or call `instanceOfUpdateCreditCardRequest.copyWith.fieldName(value)` for a single field.
class _$UpdateCreditCardRequestCWProxyImpl
    implements _$UpdateCreditCardRequestCWProxy {
  const _$UpdateCreditCardRequestCWProxyImpl(this._value);

  final UpdateCreditCardRequest _value;

  @override
  UpdateCreditCardRequest bankId(int bankId) => call(bankId: bankId);

  @override
  UpdateCreditCardRequest cardName(String cardName) => call(cardName: cardName);

  @override
  UpdateCreditCardRequest maskedNumber(String? maskedNumber) =>
      call(maskedNumber: maskedNumber);

  @override
  UpdateCreditCardRequest creditLimit(num? creditLimit) =>
      call(creditLimit: creditLimit);

  @override
  UpdateCreditCardRequest billingDate(int? billingDate) =>
      call(billingDate: billingDate);

  @override
  UpdateCreditCardRequest dueDate(int? dueDate) => call(dueDate: dueDate);

  @override
  UpdateCreditCardRequest currency(String currency) => call(currency: currency);

  @override
  UpdateCreditCardRequest status(String? status) => call(status: status);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `UpdateCreditCardRequest(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// UpdateCreditCardRequest(...).copyWith(id: 12, name: "My name")
  /// ```
  UpdateCreditCardRequest call({
    Object? bankId = const $CopyWithPlaceholder(),
    Object? cardName = const $CopyWithPlaceholder(),
    Object? maskedNumber = const $CopyWithPlaceholder(),
    Object? creditLimit = const $CopyWithPlaceholder(),
    Object? billingDate = const $CopyWithPlaceholder(),
    Object? dueDate = const $CopyWithPlaceholder(),
    Object? currency = const $CopyWithPlaceholder(),
    Object? status = const $CopyWithPlaceholder(),
  }) {
    return UpdateCreditCardRequest(
      bankId: bankId == const $CopyWithPlaceholder() || bankId == null
          ? _value.bankId
          // ignore: cast_nullable_to_non_nullable
          : bankId as int,
      cardName: cardName == const $CopyWithPlaceholder() || cardName == null
          ? _value.cardName
          // ignore: cast_nullable_to_non_nullable
          : cardName as String,
      maskedNumber: maskedNumber == const $CopyWithPlaceholder()
          ? _value.maskedNumber
          // ignore: cast_nullable_to_non_nullable
          : maskedNumber as String?,
      creditLimit: creditLimit == const $CopyWithPlaceholder()
          ? _value.creditLimit
          // ignore: cast_nullable_to_non_nullable
          : creditLimit as num?,
      billingDate: billingDate == const $CopyWithPlaceholder()
          ? _value.billingDate
          // ignore: cast_nullable_to_non_nullable
          : billingDate as int?,
      dueDate: dueDate == const $CopyWithPlaceholder()
          ? _value.dueDate
          // ignore: cast_nullable_to_non_nullable
          : dueDate as int?,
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

extension $UpdateCreditCardRequestCopyWith on UpdateCreditCardRequest {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfUpdateCreditCardRequest.copyWith(...)` or `instanceOfUpdateCreditCardRequest.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$UpdateCreditCardRequestCWProxy get copyWith =>
      _$UpdateCreditCardRequestCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

UpdateCreditCardRequest _$UpdateCreditCardRequestFromJson(
  Map<String, dynamic> json,
) => $checkedCreate('UpdateCreditCardRequest', json, ($checkedConvert) {
  $checkKeys(json, requiredKeys: const ['bankId', 'cardName', 'currency']);
  final val = UpdateCreditCardRequest(
    bankId: $checkedConvert('bankId', (v) => (v as num).toInt()),
    cardName: $checkedConvert('cardName', (v) => v as String),
    maskedNumber: $checkedConvert('maskedNumber', (v) => v as String?),
    creditLimit: $checkedConvert('creditLimit', (v) => v as num?),
    billingDate: $checkedConvert('billingDate', (v) => (v as num?)?.toInt()),
    dueDate: $checkedConvert('dueDate', (v) => (v as num?)?.toInt()),
    currency: $checkedConvert('currency', (v) => v as String),
    status: $checkedConvert('status', (v) => v as String?),
  );
  return val;
});

Map<String, dynamic> _$UpdateCreditCardRequestToJson(
  UpdateCreditCardRequest instance,
) => <String, dynamic>{
  'bankId': instance.bankId,
  'cardName': instance.cardName,
  'maskedNumber': ?instance.maskedNumber,
  'creditLimit': ?instance.creditLimit,
  'billingDate': ?instance.billingDate,
  'dueDate': ?instance.dueDate,
  'currency': instance.currency,
  'status': ?instance.status,
};
