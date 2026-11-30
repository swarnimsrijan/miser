//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'category_spend.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class CategorySpend {
  /// Returns a new [CategorySpend] instance.
  CategorySpend({

     this.category,

     this.totalSpent,

     this.transactionCount,
  });

  @JsonKey(
    
    name: r'category',
    required: false,
    includeIfNull: false,
  )


  final String? category;



  @JsonKey(
    
    name: r'totalSpent',
    required: false,
    includeIfNull: false,
  )


  final num? totalSpent;



  @JsonKey(
    
    name: r'transactionCount',
    required: false,
    includeIfNull: false,
  )


  final int? transactionCount;





    @override
    bool operator ==(Object other) => identical(this, other) || other is CategorySpend &&
      other.category == category &&
      other.totalSpent == totalSpent &&
      other.transactionCount == transactionCount;

    @override
    int get hashCode =>
        category.hashCode +
        totalSpent.hashCode +
        transactionCount.hashCode;

  factory CategorySpend.fromJson(Map<String, dynamic> json) => _$CategorySpendFromJson(json);

  Map<String, dynamic> toJson() => _$CategorySpendToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

