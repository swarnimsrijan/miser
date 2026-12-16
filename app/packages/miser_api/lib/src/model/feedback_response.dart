//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'feedback_response.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class FeedbackResponse {
  /// Returns a new [FeedbackResponse] instance.
  FeedbackResponse({

     this.key,

     this.action,
  });

  @JsonKey(
    
    name: r'key',
    required: false,
    includeIfNull: false,
  )


  final String? key;



  @JsonKey(
    
    name: r'action',
    required: false,
    includeIfNull: false,
  )


  final FeedbackResponseActionEnum? action;





    @override
    bool operator ==(Object other) => identical(this, other) || other is FeedbackResponse &&
      other.key == key &&
      other.action == action;

    @override
    int get hashCode =>
        key.hashCode +
        action.hashCode;

  factory FeedbackResponse.fromJson(Map<String, dynamic> json) => _$FeedbackResponseFromJson(json);

  Map<String, dynamic> toJson() => _$FeedbackResponseToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

enum FeedbackResponseActionEnum {
@JsonValue(r'ACCEPTED')
ACCEPTED(r'ACCEPTED'),
@JsonValue(r'DISMISSED')
DISMISSED(r'DISMISSED'),
@JsonValue(r'DONE')
DONE(r'DONE');

const FeedbackResponseActionEnum(this.value);

final String value;

@override
String toString() => value;
}


