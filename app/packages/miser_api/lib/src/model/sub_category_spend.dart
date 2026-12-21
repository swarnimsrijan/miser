//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:miser_api/src/model/brand_spend.dart';
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'sub_category_spend.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class SubCategorySpend {
  /// Returns a new [SubCategorySpend] instance.
  SubCategorySpend({

     this.subCategoryId,

     this.subCategory,

     this.spent,

     this.transactionCount,

     this.brands,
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
    
    name: r'brands',
    required: false,
    includeIfNull: false,
  )


  final List<BrandSpend>? brands;





    @override
    bool operator ==(Object other) => identical(this, other) || other is SubCategorySpend &&
      other.subCategoryId == subCategoryId &&
      other.subCategory == subCategory &&
      other.spent == spent &&
      other.transactionCount == transactionCount &&
      other.brands == brands;

    @override
    int get hashCode =>
        subCategoryId.hashCode +
        subCategory.hashCode +
        spent.hashCode +
        transactionCount.hashCode +
        brands.hashCode;

  factory SubCategorySpend.fromJson(Map<String, dynamic> json) => _$SubCategorySpendFromJson(json);

  Map<String, dynamic> toJson() => _$SubCategorySpendToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

