//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:miser_api/src/model/change.dart';
import 'package:miser_api/src/model/sub_category_comparison.dart';
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'category_comparison.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class CategoryComparison {
  /// Returns a new [CategoryComparison] instance.
  CategoryComparison({

     this.categoryId,

     this.category,

     this.current,

     this.previous,

     this.change,

     this.subCategories,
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



  @JsonKey(
    
    name: r'subCategories',
    required: false,
    includeIfNull: false,
  )


  final List<SubCategoryComparison>? subCategories;





    @override
    bool operator ==(Object other) => identical(this, other) || other is CategoryComparison &&
      other.categoryId == categoryId &&
      other.category == category &&
      other.current == current &&
      other.previous == previous &&
      other.change == change &&
      other.subCategories == subCategories;

    @override
    int get hashCode =>
        categoryId.hashCode +
        category.hashCode +
        current.hashCode +
        previous.hashCode +
        change.hashCode +
        subCategories.hashCode;

  factory CategoryComparison.fromJson(Map<String, dynamic> json) => _$CategoryComparisonFromJson(json);

  Map<String, dynamic> toJson() => _$CategoryComparisonToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

