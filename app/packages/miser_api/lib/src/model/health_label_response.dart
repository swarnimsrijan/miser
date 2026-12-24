//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'health_label_response.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class HealthLabelResponse {
  /// Returns a new [HealthLabelResponse] instance.
  HealthLabelResponse({

     this.categoryId,

     this.category,

     this.subCategoryId,

     this.subCategory,

     this.defaultLabel,

     this.label,

     this.custom,
  });

  @JsonKey(
    
    name: r'categoryId',
    required: false,
    includeIfNull: false,
  )


  final int? categoryId;



  @JsonKey(
    
    name: r'category',
    required: false,
    includeIfNull: false,
  )


  final String? category;



  @JsonKey(
    
    name: r'subCategoryId',
    required: false,
    includeIfNull: false,
  )


  final int? subCategoryId;



  @JsonKey(
    
    name: r'subCategory',
    required: false,
    includeIfNull: false,
  )


  final String? subCategory;



  @JsonKey(
    
    name: r'defaultLabel',
    required: false,
    includeIfNull: false,
  )


  final HealthLabelResponseDefaultLabelEnum? defaultLabel;



  @JsonKey(
    
    name: r'label',
    required: false,
    includeIfNull: false,
  )


  final HealthLabelResponseLabelEnum? label;



  @JsonKey(
    
    name: r'custom',
    required: false,
    includeIfNull: false,
  )


  final bool? custom;





    @override
    bool operator ==(Object other) => identical(this, other) || other is HealthLabelResponse &&
      other.categoryId == categoryId &&
      other.category == category &&
      other.subCategoryId == subCategoryId &&
      other.subCategory == subCategory &&
      other.defaultLabel == defaultLabel &&
      other.label == label &&
      other.custom == custom;

    @override
    int get hashCode =>
        categoryId.hashCode +
        category.hashCode +
        subCategoryId.hashCode +
        subCategory.hashCode +
        defaultLabel.hashCode +
        label.hashCode +
        custom.hashCode;

  factory HealthLabelResponse.fromJson(Map<String, dynamic> json) => _$HealthLabelResponseFromJson(json);

  Map<String, dynamic> toJson() => _$HealthLabelResponseToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

enum HealthLabelResponseDefaultLabelEnum {
@JsonValue(r'HEALTHY')
HEALTHY(r'HEALTHY'),
@JsonValue(r'UNHEALTHY')
UNHEALTHY(r'UNHEALTHY'),
@JsonValue(r'NEUTRAL')
NEUTRAL(r'NEUTRAL');

const HealthLabelResponseDefaultLabelEnum(this.value);

final String value;

@override
String toString() => value;
}


enum HealthLabelResponseLabelEnum {
@JsonValue(r'HEALTHY')
HEALTHY(r'HEALTHY'),
@JsonValue(r'UNHEALTHY')
UNHEALTHY(r'UNHEALTHY'),
@JsonValue(r'NEUTRAL')
NEUTRAL(r'NEUTRAL');

const HealthLabelResponseLabelEnum(this.value);

final String value;

@override
String toString() => value;
}


