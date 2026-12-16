//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'evidence.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class Evidence {
  /// Returns a new [Evidence] instance.
  Evidence({

     this.label,

     this.value,
  });

  @JsonKey(
    
    name: r'label',
    required: false,
    includeIfNull: false,
  )


  final String? label;



  @JsonKey(
    
    name: r'value',
    required: false,
    includeIfNull: false,
  )


  final String? value;





    @override
    bool operator ==(Object other) => identical(this, other) || other is Evidence &&
      other.label == label &&
      other.value == value;

    @override
    int get hashCode =>
        label.hashCode +
        value.hashCode;

  factory Evidence.fromJson(Map<String, dynamic> json) => _$EvidenceFromJson(json);

  Map<String, dynamic> toJson() => _$EvidenceToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

