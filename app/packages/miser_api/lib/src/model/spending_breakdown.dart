//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:miser_api/src/model/category_breakdown.dart';
import 'package:miser_api/src/model/method_spend.dart';
import 'package:miser_api/src/model/spend_source.dart';
import 'package:miser_api/src/model/upi_source_spend.dart';
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'spending_breakdown.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class SpendingBreakdown {
  /// Returns a new [SpendingBreakdown] instance.
  SpendingBreakdown({

     this.from,

     this.to,

     this.totalSpent,

     this.sources,

     this.methods,

     this.upi,

     this.categories,
  });

  @JsonKey(
    
    name: r'from',
    required: false,
    includeIfNull: false,
  )


  final DateTime? from;



  @JsonKey(
    
    name: r'to',
    required: false,
    includeIfNull: false,
  )


  final DateTime? to;



  @JsonKey(
    
    name: r'totalSpent',
    required: false,
    includeIfNull: false,
  )


  final num? totalSpent;



  @JsonKey(
    
    name: r'sources',
    required: false,
    includeIfNull: false,
  )


  final List<SpendSource>? sources;



  @JsonKey(
    
    name: r'methods',
    required: false,
    includeIfNull: false,
  )


  final List<MethodSpend>? methods;



  @JsonKey(
    
    name: r'upi',
    required: false,
    includeIfNull: false,
  )


  final List<UpiSourceSpend>? upi;



  @JsonKey(
    
    name: r'categories',
    required: false,
    includeIfNull: false,
  )


  final List<CategoryBreakdown>? categories;





    @override
    bool operator ==(Object other) => identical(this, other) || other is SpendingBreakdown &&
      other.from == from &&
      other.to == to &&
      other.totalSpent == totalSpent &&
      other.sources == sources &&
      other.methods == methods &&
      other.upi == upi &&
      other.categories == categories;

    @override
    int get hashCode =>
        from.hashCode +
        to.hashCode +
        totalSpent.hashCode +
        sources.hashCode +
        methods.hashCode +
        upi.hashCode +
        categories.hashCode;

  factory SpendingBreakdown.fromJson(Map<String, dynamic> json) => _$SpendingBreakdownFromJson(json);

  Map<String, dynamic> toJson() => _$SpendingBreakdownToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

