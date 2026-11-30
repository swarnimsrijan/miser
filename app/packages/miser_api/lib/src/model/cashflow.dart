//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:miser_api/src/model/monthly_flow.dart';
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'cashflow.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class Cashflow {
  /// Returns a new [Cashflow] instance.
  Cashflow({

     this.from,

     this.to,

     this.totalIncome,

     this.totalExpense,

     this.net,

     this.savingsRatePercent,

     this.monthly,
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
    
    name: r'totalIncome',
    required: false,
    includeIfNull: false,
  )


  final num? totalIncome;



  @JsonKey(
    
    name: r'totalExpense',
    required: false,
    includeIfNull: false,
  )


  final num? totalExpense;



  @JsonKey(
    
    name: r'net',
    required: false,
    includeIfNull: false,
  )


  final num? net;



  @JsonKey(
    
    name: r'savingsRatePercent',
    required: false,
    includeIfNull: false,
  )


  final num? savingsRatePercent;



  @JsonKey(
    
    name: r'monthly',
    required: false,
    includeIfNull: false,
  )


  final List<MonthlyFlow>? monthly;





    @override
    bool operator ==(Object other) => identical(this, other) || other is Cashflow &&
      other.from == from &&
      other.to == to &&
      other.totalIncome == totalIncome &&
      other.totalExpense == totalExpense &&
      other.net == net &&
      other.savingsRatePercent == savingsRatePercent &&
      other.monthly == monthly;

    @override
    int get hashCode =>
        from.hashCode +
        to.hashCode +
        totalIncome.hashCode +
        totalExpense.hashCode +
        net.hashCode +
        savingsRatePercent.hashCode +
        monthly.hashCode;

  factory Cashflow.fromJson(Map<String, dynamic> json) => _$CashflowFromJson(json);

  Map<String, dynamic> toJson() => _$CashflowToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

