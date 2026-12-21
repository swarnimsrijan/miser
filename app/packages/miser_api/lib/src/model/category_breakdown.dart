//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:miser_api/src/model/sub_category_spend.dart';
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'category_breakdown.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class CategoryBreakdown {
  /// Returns a new [CategoryBreakdown] instance.
  CategoryBreakdown({

     this.categoryId,

     this.category,

     this.spent,

     this.transactionCount,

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
    
    name: r'spent',
    required: false,
    includeIfNull: false,
  )


  final num? spent;



  @JsonKey(
    
    name: r'transactionCount',
    required: false,
    includeIfNull: false,
  )


  final int? transactionCount;



  @JsonKey(
    
    name: r'subCategories',
    required: false,
    includeIfNull: false,
  )


  final List<SubCategorySpend>? subCategories;





    @override
    bool operator ==(Object other) => identical(this, other) || other is CategoryBreakdown &&
      other.categoryId == categoryId &&
      other.category == category &&
      other.spent == spent &&
      other.transactionCount == transactionCount &&
      other.subCategories == subCategories;

    @override
    int get hashCode =>
        categoryId.hashCode +
        category.hashCode +
        spent.hashCode +
        transactionCount.hashCode +
        subCategories.hashCode;

  factory CategoryBreakdown.fromJson(Map<String, dynamic> json) => _$CategoryBreakdownFromJson(json);

  Map<String, dynamic> toJson() => _$CategoryBreakdownToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

