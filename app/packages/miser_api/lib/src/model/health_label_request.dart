//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'health_label_request.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class HealthLabelRequest {
  /// Returns a new [HealthLabelRequest] instance.
  HealthLabelRequest({

    required  this.label,
  });

  @JsonKey(
    
    name: r'label',
    required: true,
    includeIfNull: false,
  )


  final HealthLabelRequestLabelEnum label;





    @override
    bool operator ==(Object other) => identical(this, other) || other is HealthLabelRequest &&
      other.label == label;

    @override
    int get hashCode =>
        label.hashCode;

  factory HealthLabelRequest.fromJson(Map<String, dynamic> json) => _$HealthLabelRequestFromJson(json);

  Map<String, dynamic> toJson() => _$HealthLabelRequestToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

enum HealthLabelRequestLabelEnum {
@JsonValue(r'HEALTHY')
HEALTHY(r'HEALTHY'),
@JsonValue(r'UNHEALTHY')
UNHEALTHY(r'UNHEALTHY'),
@JsonValue(r'NEUTRAL')
NEUTRAL(r'NEUTRAL');

const HealthLabelRequestLabelEnum(this.value);

final String value;

@override
String toString() => value;
}


