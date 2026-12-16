// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'feedback_request.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$FeedbackRequestCWProxy {
  FeedbackRequest action(FeedbackRequestActionEnum action);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `FeedbackRequest(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// FeedbackRequest(...).copyWith(id: 12, name: "My name")
  /// ```
  FeedbackRequest call({FeedbackRequestActionEnum action});
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfFeedbackRequest.copyWith(...)` or call `instanceOfFeedbackRequest.copyWith.fieldName(value)` for a single field.
class _$FeedbackRequestCWProxyImpl implements _$FeedbackRequestCWProxy {
  const _$FeedbackRequestCWProxyImpl(this._value);

  final FeedbackRequest _value;

  @override
  FeedbackRequest action(FeedbackRequestActionEnum action) =>
      call(action: action);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `FeedbackRequest(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// FeedbackRequest(...).copyWith(id: 12, name: "My name")
  /// ```
  FeedbackRequest call({Object? action = const $CopyWithPlaceholder()}) {
    return FeedbackRequest(
      action: action == const $CopyWithPlaceholder() || action == null
          ? _value.action
          // ignore: cast_nullable_to_non_nullable
          : action as FeedbackRequestActionEnum,
    );
  }
}

extension $FeedbackRequestCopyWith on FeedbackRequest {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfFeedbackRequest.copyWith(...)` or `instanceOfFeedbackRequest.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$FeedbackRequestCWProxy get copyWith => _$FeedbackRequestCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

FeedbackRequest _$FeedbackRequestFromJson(Map<String, dynamic> json) =>
    $checkedCreate('FeedbackRequest', json, ($checkedConvert) {
      $checkKeys(json, requiredKeys: const ['action']);
      final val = FeedbackRequest(
        action: $checkedConvert(
          'action',
          (v) => $enumDecode(_$FeedbackRequestActionEnumEnumMap, v),
        ),
      );
      return val;
    });

Map<String, dynamic> _$FeedbackRequestToJson(FeedbackRequest instance) =>
    <String, dynamic>{
      'action': _$FeedbackRequestActionEnumEnumMap[instance.action]!,
    };

const _$FeedbackRequestActionEnumEnumMap = {
  FeedbackRequestActionEnum.ACCEPTED: 'ACCEPTED',
  FeedbackRequestActionEnum.DISMISSED: 'DISMISSED',
  FeedbackRequestActionEnum.DONE: 'DONE',
};
