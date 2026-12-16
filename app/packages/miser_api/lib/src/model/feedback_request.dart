//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'feedback_request.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class FeedbackRequest {
  /// Returns a new [FeedbackRequest] instance.
  FeedbackRequest({

    required  this.action,
  });

  @JsonKey(
    
    name: r'action',
    required: true,
    includeIfNull: false,
  )


  final FeedbackRequestActionEnum action;





    @override
    bool operator ==(Object other) => identical(this, other) || other is FeedbackRequest &&
      other.action == action;

    @override
    int get hashCode =>
        action.hashCode;

  factory FeedbackRequest.fromJson(Map<String, dynamic> json) => _$FeedbackRequestFromJson(json);

  Map<String, dynamic> toJson() => _$FeedbackRequestToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

enum FeedbackRequestActionEnum {
@JsonValue(r'ACCEPTED')
ACCEPTED(r'ACCEPTED'),
@JsonValue(r'DISMISSED')
DISMISSED(r'DISMISSED'),
@JsonValue(r'DONE')
DONE(r'DONE');

const FeedbackRequestActionEnum(this.value);

final String value;

@override
String toString() => value;
}


