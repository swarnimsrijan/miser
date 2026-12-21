// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'upi_id_response.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$UpiIdResponseCWProxy {
  UpiIdResponse id(int? id);

  UpiIdResponse handle(String? handle);

  UpiIdResponse app(String? app);

  UpiIdResponse accountId(int? accountId);

  UpiIdResponse creditCardId(int? creditCardId);

  UpiIdResponse sourceKey(String? sourceKey);

  UpiIdResponse createdAt(DateTime? createdAt);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `UpiIdResponse(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// UpiIdResponse(...).copyWith(id: 12, name: "My name")
  /// ```
  UpiIdResponse call({
    int? id,
    String? handle,
    String? app,
    int? accountId,
    int? creditCardId,
    String? sourceKey,
    DateTime? createdAt,
  });
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfUpiIdResponse.copyWith(...)` or call `instanceOfUpiIdResponse.copyWith.fieldName(value)` for a single field.
class _$UpiIdResponseCWProxyImpl implements _$UpiIdResponseCWProxy {
  const _$UpiIdResponseCWProxyImpl(this._value);

  final UpiIdResponse _value;

  @override
  UpiIdResponse id(int? id) => call(id: id);

  @override
  UpiIdResponse handle(String? handle) => call(handle: handle);

  @override
  UpiIdResponse app(String? app) => call(app: app);

  @override
  UpiIdResponse accountId(int? accountId) => call(accountId: accountId);

  @override
  UpiIdResponse creditCardId(int? creditCardId) =>
      call(creditCardId: creditCardId);

  @override
  UpiIdResponse sourceKey(String? sourceKey) => call(sourceKey: sourceKey);

  @override
  UpiIdResponse createdAt(DateTime? createdAt) => call(createdAt: createdAt);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `UpiIdResponse(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// UpiIdResponse(...).copyWith(id: 12, name: "My name")
  /// ```
  UpiIdResponse call({
    Object? id = const $CopyWithPlaceholder(),
    Object? handle = const $CopyWithPlaceholder(),
    Object? app = const $CopyWithPlaceholder(),
    Object? accountId = const $CopyWithPlaceholder(),
    Object? creditCardId = const $CopyWithPlaceholder(),
    Object? sourceKey = const $CopyWithPlaceholder(),
    Object? createdAt = const $CopyWithPlaceholder(),
  }) {
    return UpiIdResponse(
      id: id == const $CopyWithPlaceholder()
          ? _value.id
          // ignore: cast_nullable_to_non_nullable
          : id as int?,
      handle: handle == const $CopyWithPlaceholder()
          ? _value.handle
          // ignore: cast_nullable_to_non_nullable
          : handle as String?,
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
      sourceKey: sourceKey == const $CopyWithPlaceholder()
          ? _value.sourceKey
          // ignore: cast_nullable_to_non_nullable
          : sourceKey as String?,
      createdAt: createdAt == const $CopyWithPlaceholder()
          ? _value.createdAt
          // ignore: cast_nullable_to_non_nullable
          : createdAt as DateTime?,
    );
  }
}

extension $UpiIdResponseCopyWith on UpiIdResponse {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfUpiIdResponse.copyWith(...)` or `instanceOfUpiIdResponse.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$UpiIdResponseCWProxy get copyWith => _$UpiIdResponseCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

UpiIdResponse _$UpiIdResponseFromJson(Map<String, dynamic> json) =>
    $checkedCreate('UpiIdResponse', json, ($checkedConvert) {
      final val = UpiIdResponse(
        id: $checkedConvert('id', (v) => (v as num?)?.toInt()),
        handle: $checkedConvert('handle', (v) => v as String?),
        app: $checkedConvert('app', (v) => v as String?),
        accountId: $checkedConvert('accountId', (v) => (v as num?)?.toInt()),
        creditCardId: $checkedConvert(
          'creditCardId',
          (v) => (v as num?)?.toInt(),
        ),
        sourceKey: $checkedConvert('sourceKey', (v) => v as String?),
        createdAt: $checkedConvert(
          'createdAt',
          (v) => v == null ? null : DateTime.parse(v as String),
        ),
      );
      return val;
    });

Map<String, dynamic> _$UpiIdResponseToJson(UpiIdResponse instance) =>
    <String, dynamic>{
      'id': ?instance.id,
      'handle': ?instance.handle,
      'app': ?instance.app,
      'accountId': ?instance.accountId,
      'creditCardId': ?instance.creditCardId,
      'sourceKey': ?instance.sourceKey,
      'createdAt': ?instance.createdAt?.toIso8601String(),
    };
