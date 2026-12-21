// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'upi_handle.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$UpiHandleCWProxy {
  UpiHandle id(int? id);

  UpiHandle handle(String? handle);

  UpiHandle app(String? app);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `UpiHandle(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// UpiHandle(...).copyWith(id: 12, name: "My name")
  /// ```
  UpiHandle call({int? id, String? handle, String? app});
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfUpiHandle.copyWith(...)` or call `instanceOfUpiHandle.copyWith.fieldName(value)` for a single field.
class _$UpiHandleCWProxyImpl implements _$UpiHandleCWProxy {
  const _$UpiHandleCWProxyImpl(this._value);

  final UpiHandle _value;

  @override
  UpiHandle id(int? id) => call(id: id);

  @override
  UpiHandle handle(String? handle) => call(handle: handle);

  @override
  UpiHandle app(String? app) => call(app: app);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `UpiHandle(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// UpiHandle(...).copyWith(id: 12, name: "My name")
  /// ```
  UpiHandle call({
    Object? id = const $CopyWithPlaceholder(),
    Object? handle = const $CopyWithPlaceholder(),
    Object? app = const $CopyWithPlaceholder(),
  }) {
    return UpiHandle(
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
    );
  }
}

extension $UpiHandleCopyWith on UpiHandle {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfUpiHandle.copyWith(...)` or `instanceOfUpiHandle.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$UpiHandleCWProxy get copyWith => _$UpiHandleCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

UpiHandle _$UpiHandleFromJson(Map<String, dynamic> json) =>
    $checkedCreate('UpiHandle', json, ($checkedConvert) {
      final val = UpiHandle(
        id: $checkedConvert('id', (v) => (v as num?)?.toInt()),
        handle: $checkedConvert('handle', (v) => v as String?),
        app: $checkedConvert('app', (v) => v as String?),
      );
      return val;
    });

Map<String, dynamic> _$UpiHandleToJson(UpiHandle instance) => <String, dynamic>{
  'id': ?instance.id,
  'handle': ?instance.handle,
  'app': ?instance.app,
};
