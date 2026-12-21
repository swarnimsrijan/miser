// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'upi_id_request.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$UpiIdRequestCWProxy {
  UpiIdRequest handle(String handle);

  UpiIdRequest app(String? app);

  UpiIdRequest accountId(int? accountId);

  UpiIdRequest creditCardId(int? creditCardId);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `UpiIdRequest(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// UpiIdRequest(...).copyWith(id: 12, name: "My name")
  /// ```
  UpiIdRequest call({
    String handle,
    String? app,
    int? accountId,
    int? creditCardId,
  });
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfUpiIdRequest.copyWith(...)` or call `instanceOfUpiIdRequest.copyWith.fieldName(value)` for a single field.
class _$UpiIdRequestCWProxyImpl implements _$UpiIdRequestCWProxy {
  const _$UpiIdRequestCWProxyImpl(this._value);

  final UpiIdRequest _value;

  @override
  UpiIdRequest handle(String handle) => call(handle: handle);

  @override
  UpiIdRequest app(String? app) => call(app: app);

  @override
  UpiIdRequest accountId(int? accountId) => call(accountId: accountId);

  @override
  UpiIdRequest creditCardId(int? creditCardId) =>
      call(creditCardId: creditCardId);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `UpiIdRequest(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// UpiIdRequest(...).copyWith(id: 12, name: "My name")
  /// ```
  UpiIdRequest call({
    Object? handle = const $CopyWithPlaceholder(),
    Object? app = const $CopyWithPlaceholder(),
    Object? accountId = const $CopyWithPlaceholder(),
    Object? creditCardId = const $CopyWithPlaceholder(),
  }) {
    return UpiIdRequest(
      handle: handle == const $CopyWithPlaceholder() || handle == null
          ? _value.handle
          // ignore: cast_nullable_to_non_nullable
          : handle as String,
      app: app == const $CopyWithPlaceholder()
          ? _value.app
          // ignore: cast_nullable_to_non_nullable
          : app as String?,
      accountId: accountId == const $CopyWithPlaceholder()
          ? _value.accountId
          // ignore: cast_nullable_to_non_nullable
          : accountId as int?,
      creditCardId: creditCardId == const $CopyWithPlaceholder()
          ? _value.creditCardId
          // ignore: cast_nullable_to_non_nullable
          : creditCardId as int?,
    );
  }
}

extension $UpiIdRequestCopyWith on UpiIdRequest {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfUpiIdRequest.copyWith(...)` or `instanceOfUpiIdRequest.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$UpiIdRequestCWProxy get copyWith => _$UpiIdRequestCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

UpiIdRequest _$UpiIdRequestFromJson(Map<String, dynamic> json) =>
    $checkedCreate('UpiIdRequest', json, ($checkedConvert) {
      $checkKeys(json, requiredKeys: const ['handle']);
      final val = UpiIdRequest(
        handle: $checkedConvert('handle', (v) => v as String),
        app: $checkedConvert('app', (v) => v as String?),
        accountId: $checkedConvert('accountId', (v) => (v as num?)?.toInt()),
        creditCardId: $checkedConvert(
          'creditCardId',
          (v) => (v as num?)?.toInt(),
        ),
      );
      return val;
    });

Map<String, dynamic> _$UpiIdRequestToJson(UpiIdRequest instance) =>
    <String, dynamic>{
      'handle': instance.handle,
      'app': ?instance.app,
      'accountId': ?instance.accountId,
      'creditCardId': ?instance.creditCardId,
    };
