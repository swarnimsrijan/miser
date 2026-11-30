//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'merchant_spend.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class MerchantSpend {
  /// Returns a new [MerchantSpend] instance.
  MerchantSpend({

     this.merchant,

     this.totalSpent,

     this.transactionCount,
  });

  @JsonKey(
    
    name: r'merchant',
    required: false,
    includeIfNull: false,
  )


  final String? merchant;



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
    bool operator ==(Object other) => identical(this, other) || other is MerchantSpend &&
      other.merchant == merchant &&
      other.totalSpent == totalSpent &&
      other.transactionCount == transactionCount;

    @override
    int get hashCode =>
        merchant.hashCode +
        totalSpent.hashCode +
        transactionCount.hashCode;

  factory MerchantSpend.fromJson(Map<String, dynamic> json) => _$MerchantSpendFromJson(json);

  Map<String, dynamic> toJson() => _$MerchantSpendToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

