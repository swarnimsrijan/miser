//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'summary.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class Summary {
  /// Returns a new [Summary] instance.
  Summary({

     this.from,

     this.to,

     this.totalIncome,

     this.totalExpense,

     this.net,

     this.savingsRatePercent,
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





    @override
    bool operator ==(Object other) => identical(this, other) || other is Summary &&
      other.from == from &&
      other.to == to &&
      other.totalIncome == totalIncome &&
      other.totalExpense == totalExpense &&
      other.net == net &&
      other.savingsRatePercent == savingsRatePercent;

    @override
    int get hashCode =>
        from.hashCode +
        to.hashCode +
        totalIncome.hashCode +
        totalExpense.hashCode +
        net.hashCode +
        savingsRatePercent.hashCode;

  factory Summary.fromJson(Map<String, dynamic> json) => _$SummaryFromJson(json);

  Map<String, dynamic> toJson() => _$SummaryToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

