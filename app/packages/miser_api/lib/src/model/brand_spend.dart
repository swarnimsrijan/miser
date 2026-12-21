//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'brand_spend.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class BrandSpend {
  /// Returns a new [BrandSpend] instance.
  BrandSpend({

     this.brand,

     this.spent,

     this.transactionCount,
  });

  @JsonKey(
    
    name: r'brand',
    required: false,
    includeIfNull: false,
  )


  final String? brand;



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





    @override
    bool operator ==(Object other) => identical(this, other) || other is BrandSpend &&
      other.brand == brand &&
      other.spent == spent &&
      other.transactionCount == transactionCount;

    @override
    int get hashCode =>
        brand.hashCode +
        spent.hashCode +
        transactionCount.hashCode;

  factory BrandSpend.fromJson(Map<String, dynamic> json) => _$BrandSpendFromJson(json);

  Map<String, dynamic> toJson() => _$BrandSpendToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

