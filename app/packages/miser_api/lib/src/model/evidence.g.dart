// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'evidence.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$EvidenceCWProxy {
  Evidence label(String? label);

  Evidence value(String? value);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `Evidence(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// Evidence(...).copyWith(id: 12, name: "My name")
  /// ```
  Evidence call({String? label, String? value});
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfEvidence.copyWith(...)` or call `instanceOfEvidence.copyWith.fieldName(value)` for a single field.
class _$EvidenceCWProxyImpl implements _$EvidenceCWProxy {
  const _$EvidenceCWProxyImpl(this._value);

  final Evidence _value;

  @override
  Evidence label(String? label) => call(label: label);

  @override
  Evidence value(String? value) => call(value: value);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `Evidence(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// Evidence(...).copyWith(id: 12, name: "My name")
  /// ```
  Evidence call({
    Object? label = const $CopyWithPlaceholder(),
    Object? value = const $CopyWithPlaceholder(),
  }) {
    return Evidence(
      label: label == const $CopyWithPlaceholder()
          ? _value.label
          // ignore: cast_nullable_to_non_nullable
          : label as String?,
      value: value == const $CopyWithPlaceholder()
          ? _value.value
          // ignore: cast_nullable_to_non_nullable
          : value as String?,
    );
  }
}

extension $EvidenceCopyWith on Evidence {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfEvidence.copyWith(...)` or `instanceOfEvidence.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$EvidenceCWProxy get copyWith => _$EvidenceCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

Evidence _$EvidenceFromJson(Map<String, dynamic> json) =>
    $checkedCreate('Evidence', json, ($checkedConvert) {
      final val = Evidence(
        label: $checkedConvert('label', (v) => v as String?),
        value: $checkedConvert('value', (v) => v as String?),
      );
      return val;
    });

Map<String, dynamic> _$EvidenceToJson(Evidence instance) => <String, dynamic>{
  'label': ?instance.label,
  'value': ?instance.value,
};
