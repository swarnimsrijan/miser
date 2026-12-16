// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'suggestion.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$SuggestionCWProxy {
  Suggestion key(String? key);

  Suggestion rule(String? rule);

  Suggestion title(String? title);

  Suggestion message(String? message);

  Suggestion estimatedMonthlySaving(num? estimatedMonthlySaving);

  Suggestion confidence(num? confidence);

  Suggestion evidence(List<Evidence>? evidence);

  Suggestion status(SuggestionStatusEnum? status);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `Suggestion(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// Suggestion(...).copyWith(id: 12, name: "My name")
  /// ```
  Suggestion call({
    String? key,
    String? rule,
    String? title,
    String? message,
    num? estimatedMonthlySaving,
    num? confidence,
    List<Evidence>? evidence,
    SuggestionStatusEnum? status,
  });
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfSuggestion.copyWith(...)` or call `instanceOfSuggestion.copyWith.fieldName(value)` for a single field.
class _$SuggestionCWProxyImpl implements _$SuggestionCWProxy {
  const _$SuggestionCWProxyImpl(this._value);

  final Suggestion _value;

  @override
  Suggestion key(String? key) => call(key: key);

  @override
  Suggestion rule(String? rule) => call(rule: rule);

  @override
  Suggestion title(String? title) => call(title: title);

  @override
  Suggestion message(String? message) => call(message: message);

  @override
  Suggestion estimatedMonthlySaving(num? estimatedMonthlySaving) =>
      call(estimatedMonthlySaving: estimatedMonthlySaving);

  @override
  Suggestion confidence(num? confidence) => call(confidence: confidence);

  @override
  Suggestion evidence(List<Evidence>? evidence) => call(evidence: evidence);

  @override
  Suggestion status(SuggestionStatusEnum? status) => call(status: status);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `Suggestion(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// Suggestion(...).copyWith(id: 12, name: "My name")
  /// ```
  Suggestion call({
    Object? key = const $CopyWithPlaceholder(),
    Object? rule = const $CopyWithPlaceholder(),
    Object? title = const $CopyWithPlaceholder(),
    Object? message = const $CopyWithPlaceholder(),
    Object? estimatedMonthlySaving = const $CopyWithPlaceholder(),
    Object? confidence = const $CopyWithPlaceholder(),
    Object? evidence = const $CopyWithPlaceholder(),
    Object? status = const $CopyWithPlaceholder(),
  }) {
    return Suggestion(
      key: key == const $CopyWithPlaceholder()
          ? _value.key
          // ignore: cast_nullable_to_non_nullable
          : key as String?,
      rule: rule == const $CopyWithPlaceholder()
          ? _value.rule
          // ignore: cast_nullable_to_non_nullable
          : rule as String?,
      title: title == const $CopyWithPlaceholder()
          ? _value.title
          // ignore: cast_nullable_to_non_nullable
          : title as String?,
      message: message == const $CopyWithPlaceholder()
          ? _value.message
          // ignore: cast_nullable_to_non_nullable
          : message as String?,
      estimatedMonthlySaving:
          estimatedMonthlySaving == const $CopyWithPlaceholder()
          ? _value.estimatedMonthlySaving
          // ignore: cast_nullable_to_non_nullable
          : estimatedMonthlySaving as num?,
      confidence: confidence == const $CopyWithPlaceholder()
          ? _value.confidence
          // ignore: cast_nullable_to_non_nullable
          : confidence as num?,
      evidence: evidence == const $CopyWithPlaceholder()
          ? _value.evidence
          // ignore: cast_nullable_to_non_nullable
          : evidence as List<Evidence>?,
      status: status == const $CopyWithPlaceholder()
          ? _value.status
          // ignore: cast_nullable_to_non_nullable
          : status as SuggestionStatusEnum?,
    );
  }
}

extension $SuggestionCopyWith on Suggestion {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfSuggestion.copyWith(...)` or `instanceOfSuggestion.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$SuggestionCWProxy get copyWith => _$SuggestionCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

Suggestion _$SuggestionFromJson(Map<String, dynamic> json) =>
    $checkedCreate('Suggestion', json, ($checkedConvert) {
      final val = Suggestion(
        key: $checkedConvert('key', (v) => v as String?),
        rule: $checkedConvert('rule', (v) => v as String?),
        title: $checkedConvert('title', (v) => v as String?),
        message: $checkedConvert('message', (v) => v as String?),
        estimatedMonthlySaving: $checkedConvert(
          'estimatedMonthlySaving',
          (v) => v as num?,
        ),
        confidence: $checkedConvert('confidence', (v) => v as num?),
        evidence: $checkedConvert(
          'evidence',
          (v) => (v as List<dynamic>?)
              ?.map((e) => Evidence.fromJson(e as Map<String, dynamic>))
              .toList(),
        ),
        status: $checkedConvert(
          'status',
          (v) => $enumDecodeNullable(_$SuggestionStatusEnumEnumMap, v),
        ),
      );
      return val;
    });

Map<String, dynamic> _$SuggestionToJson(Suggestion instance) =>
    <String, dynamic>{
      'key': ?instance.key,
      'rule': ?instance.rule,
      'title': ?instance.title,
      'message': ?instance.message,
      'estimatedMonthlySaving': ?instance.estimatedMonthlySaving,
      'confidence': ?instance.confidence,
      'evidence': ?instance.evidence?.map((e) => e.toJson()).toList(),
      'status': ?_$SuggestionStatusEnumEnumMap[instance.status],
    };

const _$SuggestionStatusEnumEnumMap = {
  SuggestionStatusEnum.ACCEPTED: 'ACCEPTED',
  SuggestionStatusEnum.DISMISSED: 'DISMISSED',
  SuggestionStatusEnum.DONE: 'DONE',
};
