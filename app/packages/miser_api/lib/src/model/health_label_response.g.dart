// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'health_label_response.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$HealthLabelResponseCWProxy {
  HealthLabelResponse categoryId(int? categoryId);

  HealthLabelResponse category(String? category);

  HealthLabelResponse subCategoryId(int? subCategoryId);

  HealthLabelResponse subCategory(String? subCategory);

  HealthLabelResponse defaultLabel(
    HealthLabelResponseDefaultLabelEnum? defaultLabel,
  );

  HealthLabelResponse label(HealthLabelResponseLabelEnum? label);

  HealthLabelResponse custom(bool? custom);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `HealthLabelResponse(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// HealthLabelResponse(...).copyWith(id: 12, name: "My name")
  /// ```
  HealthLabelResponse call({
    int? categoryId,
    String? category,
    int? subCategoryId,
    String? subCategory,
    HealthLabelResponseDefaultLabelEnum? defaultLabel,
    HealthLabelResponseLabelEnum? label,
    bool? custom,
  });
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfHealthLabelResponse.copyWith(...)` or call `instanceOfHealthLabelResponse.copyWith.fieldName(value)` for a single field.
class _$HealthLabelResponseCWProxyImpl implements _$HealthLabelResponseCWProxy {
  const _$HealthLabelResponseCWProxyImpl(this._value);

  final HealthLabelResponse _value;

  @override
  HealthLabelResponse categoryId(int? categoryId) =>
      call(categoryId: categoryId);

  @override
  HealthLabelResponse category(String? category) => call(category: category);

  @override
  HealthLabelResponse subCategoryId(int? subCategoryId) =>
      call(subCategoryId: subCategoryId);

  @override
  HealthLabelResponse subCategory(String? subCategory) =>
      call(subCategory: subCategory);

  @override
  HealthLabelResponse defaultLabel(
    HealthLabelResponseDefaultLabelEnum? defaultLabel,
  ) => call(defaultLabel: defaultLabel);

  @override
  HealthLabelResponse label(HealthLabelResponseLabelEnum? label) =>
      call(label: label);

  @override
  HealthLabelResponse custom(bool? custom) => call(custom: custom);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `HealthLabelResponse(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// HealthLabelResponse(...).copyWith(id: 12, name: "My name")
  /// ```
  HealthLabelResponse call({
    Object? categoryId = const $CopyWithPlaceholder(),
    Object? category = const $CopyWithPlaceholder(),
    Object? subCategoryId = const $CopyWithPlaceholder(),
    Object? subCategory = const $CopyWithPlaceholder(),
    Object? defaultLabel = const $CopyWithPlaceholder(),
    Object? label = const $CopyWithPlaceholder(),
    Object? custom = const $CopyWithPlaceholder(),
  }) {
    return HealthLabelResponse(
      categoryId: categoryId == const $CopyWithPlaceholder()
          ? _value.categoryId
          // ignore: cast_nullable_to_non_nullable
          : categoryId as int?,
      category: category == const $CopyWithPlaceholder()
          ? _value.category
          // ignore: cast_nullable_to_non_nullable
          : category as String?,
      subCategoryId: subCategoryId == const $CopyWithPlaceholder()
          ? _value.subCategoryId
          // ignore: cast_nullable_to_non_nullable
          : subCategoryId as int?,
      subCategory: subCategory == const $CopyWithPlaceholder()
          ? _value.subCategory
          // ignore: cast_nullable_to_non_nullable
          : subCategory as String?,
      defaultLabel: defaultLabel == const $CopyWithPlaceholder()
          ? _value.defaultLabel
          // ignore: cast_nullable_to_non_nullable
          : defaultLabel as HealthLabelResponseDefaultLabelEnum?,
      label: label == const $CopyWithPlaceholder()
          ? _value.label
          // ignore: cast_nullable_to_non_nullable
          : label as HealthLabelResponseLabelEnum?,
      custom: custom == const $CopyWithPlaceholder()
          ? _value.custom
          // ignore: cast_nullable_to_non_nullable
          : custom as bool?,
    );
  }
}

extension $HealthLabelResponseCopyWith on HealthLabelResponse {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfHealthLabelResponse.copyWith(...)` or `instanceOfHealthLabelResponse.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$HealthLabelResponseCWProxy get copyWith =>
      _$HealthLabelResponseCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

HealthLabelResponse _$HealthLabelResponseFromJson(Map<String, dynamic> json) =>
    $checkedCreate('HealthLabelResponse', json, ($checkedConvert) {
      final val = HealthLabelResponse(
        categoryId: $checkedConvert('categoryId', (v) => (v as num?)?.toInt()),
        category: $checkedConvert('category', (v) => v as String?),
        subCategoryId: $checkedConvert(
          'subCategoryId',
          (v) => (v as num?)?.toInt(),
        ),
        subCategory: $checkedConvert('subCategory', (v) => v as String?),
        defaultLabel: $checkedConvert(
          'defaultLabel',
          (v) => $enumDecodeNullable(
            _$HealthLabelResponseDefaultLabelEnumEnumMap,
            v,
          ),
        ),
        label: $checkedConvert(
          'label',
          (v) => $enumDecodeNullable(_$HealthLabelResponseLabelEnumEnumMap, v),
        ),
        custom: $checkedConvert('custom', (v) => v as bool?),
      );
      return val;
    });

Map<String, dynamic> _$HealthLabelResponseToJson(
  HealthLabelResponse instance,
) => <String, dynamic>{
  'categoryId': ?instance.categoryId,
  'category': ?instance.category,
  'subCategoryId': ?instance.subCategoryId,
  'subCategory': ?instance.subCategory,
  'defaultLabel':
      ?_$HealthLabelResponseDefaultLabelEnumEnumMap[instance.defaultLabel],
  'label': ?_$HealthLabelResponseLabelEnumEnumMap[instance.label],
  'custom': ?instance.custom,
};

const _$HealthLabelResponseDefaultLabelEnumEnumMap = {
  HealthLabelResponseDefaultLabelEnum.HEALTHY: 'HEALTHY',
  HealthLabelResponseDefaultLabelEnum.UNHEALTHY: 'UNHEALTHY',
  HealthLabelResponseDefaultLabelEnum.NEUTRAL: 'NEUTRAL',
};

const _$HealthLabelResponseLabelEnumEnumMap = {
  HealthLabelResponseLabelEnum.HEALTHY: 'HEALTHY',
  HealthLabelResponseLabelEnum.UNHEALTHY: 'UNHEALTHY',
  HealthLabelResponseLabelEnum.NEUTRAL: 'NEUTRAL',
};
