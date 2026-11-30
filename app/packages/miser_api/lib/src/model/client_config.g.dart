// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'client_config.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$ClientConfigCWProxy {
  ClientConfig minSupportedVersion(String? minSupportedVersion);

  ClientConfig latestVersion(String? latestVersion);

  ClientConfig storeUrls(StoreLinks? storeUrls);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `ClientConfig(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// ClientConfig(...).copyWith(id: 12, name: "My name")
  /// ```
  ClientConfig call({
    String? minSupportedVersion,
    String? latestVersion,
    StoreLinks? storeUrls,
  });
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfClientConfig.copyWith(...)` or call `instanceOfClientConfig.copyWith.fieldName(value)` for a single field.
class _$ClientConfigCWProxyImpl implements _$ClientConfigCWProxy {
  const _$ClientConfigCWProxyImpl(this._value);

  final ClientConfig _value;

  @override
  ClientConfig minSupportedVersion(String? minSupportedVersion) =>
      call(minSupportedVersion: minSupportedVersion);

  @override
  ClientConfig latestVersion(String? latestVersion) =>
      call(latestVersion: latestVersion);

  @override
  ClientConfig storeUrls(StoreLinks? storeUrls) => call(storeUrls: storeUrls);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `ClientConfig(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// ClientConfig(...).copyWith(id: 12, name: "My name")
  /// ```
  ClientConfig call({
    Object? minSupportedVersion = const $CopyWithPlaceholder(),
    Object? latestVersion = const $CopyWithPlaceholder(),
    Object? storeUrls = const $CopyWithPlaceholder(),
  }) {
    return ClientConfig(
      minSupportedVersion: minSupportedVersion == const $CopyWithPlaceholder()
          ? _value.minSupportedVersion
          // ignore: cast_nullable_to_non_nullable
          : minSupportedVersion as String?,
      latestVersion: latestVersion == const $CopyWithPlaceholder()
          ? _value.latestVersion
          // ignore: cast_nullable_to_non_nullable
          : latestVersion as String?,
      storeUrls: storeUrls == const $CopyWithPlaceholder()
          ? _value.storeUrls
          // ignore: cast_nullable_to_non_nullable
          : storeUrls as StoreLinks?,
    );
  }
}

extension $ClientConfigCopyWith on ClientConfig {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfClientConfig.copyWith(...)` or `instanceOfClientConfig.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$ClientConfigCWProxy get copyWith => _$ClientConfigCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

ClientConfig _$ClientConfigFromJson(Map<String, dynamic> json) =>
    $checkedCreate('ClientConfig', json, ($checkedConvert) {
      final val = ClientConfig(
        minSupportedVersion: $checkedConvert(
          'minSupportedVersion',
          (v) => v as String?,
        ),
        latestVersion: $checkedConvert('latestVersion', (v) => v as String?),
        storeUrls: $checkedConvert(
          'storeUrls',
          (v) =>
              v == null ? null : StoreLinks.fromJson(v as Map<String, dynamic>),
        ),
      );
      return val;
    });

Map<String, dynamic> _$ClientConfigToJson(ClientConfig instance) =>
    <String, dynamic>{
      'minSupportedVersion': ?instance.minSupportedVersion,
      'latestVersion': ?instance.latestVersion,
      'storeUrls': ?instance.storeUrls?.toJson(),
    };
