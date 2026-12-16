// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'feedback_response.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$FeedbackResponseCWProxy {
  FeedbackResponse key(String? key);

  FeedbackResponse action(FeedbackResponseActionEnum? action);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `FeedbackResponse(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// FeedbackResponse(...).copyWith(id: 12, name: "My name")
  /// ```
  FeedbackResponse call({String? key, FeedbackResponseActionEnum? action});
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfFeedbackResponse.copyWith(...)` or call `instanceOfFeedbackResponse.copyWith.fieldName(value)` for a single field.
class _$FeedbackResponseCWProxyImpl implements _$FeedbackResponseCWProxy {
  const _$FeedbackResponseCWProxyImpl(this._value);

  final FeedbackResponse _value;

  @override
  FeedbackResponse key(String? key) => call(key: key);

  @override
  FeedbackResponse action(FeedbackResponseActionEnum? action) =>
      call(action: action);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `FeedbackResponse(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// FeedbackResponse(...).copyWith(id: 12, name: "My name")
  /// ```
  FeedbackResponse call({
    Object? key = const $CopyWithPlaceholder(),
    Object? action = const $CopyWithPlaceholder(),
  }) {
    return FeedbackResponse(
      key: key == const $CopyWithPlaceholder()
          ? _value.key
          // ignore: cast_nullable_to_non_nullable
          : key as String?,
      action: action == const $CopyWithPlaceholder()
          ? _value.action
          // ignore: cast_nullable_to_non_nullable
          : action as FeedbackResponseActionEnum?,
    );
  }
}

extension $FeedbackResponseCopyWith on FeedbackResponse {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfFeedbackResponse.copyWith(...)` or `instanceOfFeedbackResponse.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$FeedbackResponseCWProxy get copyWith => _$FeedbackResponseCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

FeedbackResponse _$FeedbackResponseFromJson(Map<String, dynamic> json) =>
    $checkedCreate('FeedbackResponse', json, ($checkedConvert) {
      final val = FeedbackResponse(
        key: $checkedConvert('key', (v) => v as String?),
        action: $checkedConvert(
          'action',
          (v) => $enumDecodeNullable(_$FeedbackResponseActionEnumEnumMap, v),
        ),
      );
      return val;
    });

Map<String, dynamic> _$FeedbackResponseToJson(FeedbackResponse instance) =>
    <String, dynamic>{
      'key': ?instance.key,
      'action': ?_$FeedbackResponseActionEnumEnumMap[instance.action],
    };

const _$FeedbackResponseActionEnumEnumMap = {
  FeedbackResponseActionEnum.ACCEPTED: 'ACCEPTED',
  FeedbackResponseActionEnum.DISMISSED: 'DISMISSED',
  FeedbackResponseActionEnum.DONE: 'DONE',
};
