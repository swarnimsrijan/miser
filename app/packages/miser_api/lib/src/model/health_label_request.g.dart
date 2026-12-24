// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'health_label_request.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$HealthLabelRequestCWProxy {
  HealthLabelRequest label(HealthLabelRequestLabelEnum label);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `HealthLabelRequest(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// HealthLabelRequest(...).copyWith(id: 12, name: "My name")
  /// ```
  HealthLabelRequest call({HealthLabelRequestLabelEnum label});
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfHealthLabelRequest.copyWith(...)` or call `instanceOfHealthLabelRequest.copyWith.fieldName(value)` for a single field.
class _$HealthLabelRequestCWProxyImpl implements _$HealthLabelRequestCWProxy {
  const _$HealthLabelRequestCWProxyImpl(this._value);

  final HealthLabelRequest _value;

  @override
  HealthLabelRequest label(HealthLabelRequestLabelEnum label) =>
      call(label: label);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `HealthLabelRequest(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// HealthLabelRequest(...).copyWith(id: 12, name: "My name")
  /// ```
  HealthLabelRequest call({Object? label = const $CopyWithPlaceholder()}) {
    return HealthLabelRequest(
      label: label == const $CopyWithPlaceholder() || label == null
          ? _value.label
          // ignore: cast_nullable_to_non_nullable
          : label as HealthLabelRequestLabelEnum,
    );
  }
}

extension $HealthLabelRequestCopyWith on HealthLabelRequest {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfHealthLabelRequest.copyWith(...)` or `instanceOfHealthLabelRequest.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$HealthLabelRequestCWProxy get copyWith =>
      _$HealthLabelRequestCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

HealthLabelRequest _$HealthLabelRequestFromJson(Map<String, dynamic> json) =>
    $checkedCreate('HealthLabelRequest', json, ($checkedConvert) {
      $checkKeys(json, requiredKeys: const ['label']);
      final val = HealthLabelRequest(
        label: $checkedConvert(
          'label',
          (v) => $enumDecode(_$HealthLabelRequestLabelEnumEnumMap, v),
        ),
      );
      return val;
    });

Map<String, dynamic> _$HealthLabelRequestToJson(HealthLabelRequest instance) =>
    <String, dynamic>{
      'label': _$HealthLabelRequestLabelEnumEnumMap[instance.label]!,
    };

const _$HealthLabelRequestLabelEnumEnumMap = {
  HealthLabelRequestLabelEnum.HEALTHY: 'HEALTHY',
  HealthLabelRequestLabelEnum.UNHEALTHY: 'UNHEALTHY',
  HealthLabelRequestLabelEnum.NEUTRAL: 'NEUTRAL',
};
