// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'store_links.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$StoreLinksCWProxy {
  StoreLinks android(String? android);

  StoreLinks ios(String? ios);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `StoreLinks(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// StoreLinks(...).copyWith(id: 12, name: "My name")
  /// ```
  StoreLinks call({String? android, String? ios});
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfStoreLinks.copyWith(...)` or call `instanceOfStoreLinks.copyWith.fieldName(value)` for a single field.
class _$StoreLinksCWProxyImpl implements _$StoreLinksCWProxy {
  const _$StoreLinksCWProxyImpl(this._value);

  final StoreLinks _value;

  @override
  StoreLinks android(String? android) => call(android: android);

  @override
  StoreLinks ios(String? ios) => call(ios: ios);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `StoreLinks(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// StoreLinks(...).copyWith(id: 12, name: "My name")
  /// ```
  StoreLinks call({
    Object? android = const $CopyWithPlaceholder(),
    Object? ios = const $CopyWithPlaceholder(),
  }) {
    return StoreLinks(
      android: android == const $CopyWithPlaceholder()
          ? _value.android
          // ignore: cast_nullable_to_non_nullable
          : android as String?,
      ios: ios == const $CopyWithPlaceholder()
          ? _value.ios
          // ignore: cast_nullable_to_non_nullable
          : ios as String?,
    );
  }
}

extension $StoreLinksCopyWith on StoreLinks {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfStoreLinks.copyWith(...)` or `instanceOfStoreLinks.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$StoreLinksCWProxy get copyWith => _$StoreLinksCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

StoreLinks _$StoreLinksFromJson(Map<String, dynamic> json) =>
    $checkedCreate('StoreLinks', json, ($checkedConvert) {
      final val = StoreLinks(
        android: $checkedConvert('android', (v) => v as String?),
        ios: $checkedConvert('ios', (v) => v as String?),
      );
      return val;
    });

Map<String, dynamic> _$StoreLinksToJson(StoreLinks instance) =>
    <String, dynamic>{'android': ?instance.android, 'ios': ?instance.ios};
