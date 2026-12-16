//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:miser_api/src/model/evidence.dart';
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'suggestion.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class Suggestion {
  /// Returns a new [Suggestion] instance.
  Suggestion({

     this.key,

     this.rule,

     this.title,

     this.message,

     this.estimatedMonthlySaving,

     this.confidence,

     this.evidence,

     this.status,
  });

  @JsonKey(
    
    name: r'key',
    required: false,
    includeIfNull: false,
  )


  final String? key;



  @JsonKey(
    
    name: r'rule',
    required: false,
    includeIfNull: false,
  )


  final String? rule;



  @JsonKey(
    
    name: r'title',
    required: false,
    includeIfNull: false,
  )


  final String? title;



  @JsonKey(
    
    name: r'message',
    required: false,
    includeIfNull: false,
  )


  final String? message;



  @JsonKey(
    
    name: r'estimatedMonthlySaving',
    required: false,
    includeIfNull: false,
  )


  final num? estimatedMonthlySaving;



  @JsonKey(
    
    name: r'confidence',
    required: false,
    includeIfNull: false,
  )


  final num? confidence;



  @JsonKey(
    
    name: r'evidence',
    required: false,
    includeIfNull: false,
  )


  final List<Evidence>? evidence;



  @JsonKey(
    
    name: r'status',
    required: false,
    includeIfNull: false,
  )


  final SuggestionStatusEnum? status;





    @override
    bool operator ==(Object other) => identical(this, other) || other is Suggestion &&
      other.key == key &&
      other.rule == rule &&
      other.title == title &&
      other.message == message &&
      other.estimatedMonthlySaving == estimatedMonthlySaving &&
      other.confidence == confidence &&
      other.evidence == evidence &&
      other.status == status;

    @override
    int get hashCode =>
        key.hashCode +
        rule.hashCode +
        title.hashCode +
        message.hashCode +
        estimatedMonthlySaving.hashCode +
        confidence.hashCode +
        evidence.hashCode +
        status.hashCode;

  factory Suggestion.fromJson(Map<String, dynamic> json) => _$SuggestionFromJson(json);

  Map<String, dynamic> toJson() => _$SuggestionToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

enum SuggestionStatusEnum {
@JsonValue(r'ACCEPTED')
ACCEPTED(r'ACCEPTED'),
@JsonValue(r'DISMISSED')
DISMISSED(r'DISMISSED'),
@JsonValue(r'DONE')
DONE(r'DONE');

const SuggestionStatusEnum(this.value);

final String value;

@override
String toString() => value;
}


