//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'period_totals.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class PeriodTotals {
  /// Returns a new [PeriodTotals] instance.
  PeriodTotals({

     this.from,

     this.to,

     this.spent,

     this.income,

     this.transactionCount,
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
    
    name: r'spent',
    required: false,
    includeIfNull: false,
  )


  final num? spent;



  @JsonKey(
    
    name: r'income',
    required: false,
    includeIfNull: false,
  )


  final num? income;



  @JsonKey(
    
    name: r'transactionCount',
    required: false,
    includeIfNull: false,
  )


  final int? transactionCount;





    @override
    bool operator ==(Object other) => identical(this, other) || other is PeriodTotals &&
      other.from == from &&
      other.to == to &&
      other.spent == spent &&
      other.income == income &&
      other.transactionCount == transactionCount;

    @override
    int get hashCode =>
        from.hashCode +
        to.hashCode +
        spent.hashCode +
        income.hashCode +
        transactionCount.hashCode;

  factory PeriodTotals.fromJson(Map<String, dynamic> json) => _$PeriodTotalsFromJson(json);

  Map<String, dynamic> toJson() => _$PeriodTotalsToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

