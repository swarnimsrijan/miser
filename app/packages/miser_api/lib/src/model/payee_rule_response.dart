//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'payee_rule_response.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class PayeeRuleResponse {
  /// Returns a new [PayeeRuleResponse] instance.
  PayeeRuleResponse({

     this.id,

     this.pattern,

     this.categoryId,

     this.category,

     this.subCategoryId,

     this.subCategory,

     this.brand,

     this.updatedAt,
  });

  @JsonKey(
    
    name: r'id',
    required: false,
    includeIfNull: false,
  )


  final int? id;



  @JsonKey(
    
    name: r'pattern',
    required: false,
    includeIfNull: false,
  )


  final String? pattern;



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
    
    name: r'brand',
    required: false,
    includeIfNull: false,
  )


  final String? brand;



  @JsonKey(
    
    name: r'updatedAt',
    required: false,
    includeIfNull: false,
  )


  final DateTime? updatedAt;





    @override
    bool operator ==(Object other) => identical(this, other) || other is PayeeRuleResponse &&
      other.id == id &&
      other.pattern == pattern &&
      other.categoryId == categoryId &&
      other.category == category &&
      other.subCategoryId == subCategoryId &&
      other.subCategory == subCategory &&
      other.brand == brand &&
      other.updatedAt == updatedAt;

    @override
    int get hashCode =>
        id.hashCode +
        pattern.hashCode +
        categoryId.hashCode +
        category.hashCode +
        subCategoryId.hashCode +
        subCategory.hashCode +
        brand.hashCode +
        updatedAt.hashCode;

  factory PayeeRuleResponse.fromJson(Map<String, dynamic> json) => _$PayeeRuleResponseFromJson(json);

  Map<String, dynamic> toJson() => _$PayeeRuleResponseToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

