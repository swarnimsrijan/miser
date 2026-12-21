//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:miser_api/src/model/change.dart';
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'sub_category_comparison.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class SubCategoryComparison {
  /// Returns a new [SubCategoryComparison] instance.
  SubCategoryComparison({

     this.subCategoryId,

     this.subCategory,

     this.current,

     this.previous,

     this.change,
  });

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
    
    name: r'current',
    required: false,
    includeIfNull: false,
  )


  final num? current;



  @JsonKey(
    
    name: r'previous',
    required: false,
    includeIfNull: false,
  )


  final num? previous;



  @JsonKey(
    
    name: r'change',
    required: false,
    includeIfNull: false,
  )


  final Change? change;





    @override
    bool operator ==(Object other) => identical(this, other) || other is SubCategoryComparison &&
      other.subCategoryId == subCategoryId &&
      other.subCategory == subCategory &&
      other.current == current &&
      other.previous == previous &&
      other.change == change;

    @override
    int get hashCode =>
        subCategoryId.hashCode +
        subCategory.hashCode +
        current.hashCode +
        previous.hashCode +
        change.hashCode;

  factory SubCategoryComparison.fromJson(Map<String, dynamic> json) => _$SubCategoryComparisonFromJson(json);

  Map<String, dynamic> toJson() => _$SubCategoryComparisonToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

