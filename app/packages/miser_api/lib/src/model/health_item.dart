//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'health_item.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class HealthItem {
  /// Returns a new [HealthItem] instance.
  HealthItem({

     this.categoryId,

     this.category,

     this.subCategoryId,

     this.subCategory,

     this.spent,

     this.previous,

     this.transactionCount,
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
    
    name: r'spent',
    required: false,
    includeIfNull: false,
  )


  final num? spent;



  @JsonKey(
    
    name: r'previous',
    required: false,
    includeIfNull: false,
  )


  final num? previous;



  @JsonKey(
    
    name: r'transactionCount',
    required: false,
    includeIfNull: false,
  )


  final int? transactionCount;





    @override
    bool operator ==(Object other) => identical(this, other) || other is HealthItem &&
      other.categoryId == categoryId &&
      other.category == category &&
      other.subCategoryId == subCategoryId &&
      other.subCategory == subCategory &&
      other.spent == spent &&
      other.previous == previous &&
      other.transactionCount == transactionCount;

    @override
    int get hashCode =>
        categoryId.hashCode +
        category.hashCode +
        subCategoryId.hashCode +
        subCategory.hashCode +
        spent.hashCode +
        previous.hashCode +
        transactionCount.hashCode;

  factory HealthItem.fromJson(Map<String, dynamic> json) => _$HealthItemFromJson(json);

  Map<String, dynamic> toJson() => _$HealthItemToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

