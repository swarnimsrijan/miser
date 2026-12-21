//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'payee_rule_request.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class PayeeRuleRequest {
  /// Returns a new [PayeeRuleRequest] instance.
  PayeeRuleRequest({

    required  this.transactionId,

    required  this.categoryId,

     this.subCategoryId,

     this.brand,

     this.pattern,
  });

  @JsonKey(
    
    name: r'transactionId',
    required: true,
    includeIfNull: false,
  )


  final int transactionId;



  @JsonKey(
    
    name: r'categoryId',
    required: true,
    includeIfNull: false,
  )


  final int categoryId;



  @JsonKey(
    
    name: r'subCategoryId',
    required: false,
    includeIfNull: false,
  )


  final int? subCategoryId;



  @JsonKey(
    
    name: r'brand',
    required: false,
    includeIfNull: false,
  )


  final String? brand;



  @JsonKey(
    
    name: r'pattern',
    required: false,
    includeIfNull: false,
  )


  final String? pattern;





    @override
    bool operator ==(Object other) => identical(this, other) || other is PayeeRuleRequest &&
      other.transactionId == transactionId &&
      other.categoryId == categoryId &&
      other.subCategoryId == subCategoryId &&
      other.brand == brand &&
      other.pattern == pattern;

    @override
    int get hashCode =>
        transactionId.hashCode +
        categoryId.hashCode +
        subCategoryId.hashCode +
        brand.hashCode +
        pattern.hashCode;

  factory PayeeRuleRequest.fromJson(Map<String, dynamic> json) => _$PayeeRuleRequestFromJson(json);

  Map<String, dynamic> toJson() => _$PayeeRuleRequestToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

