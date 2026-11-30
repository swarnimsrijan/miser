//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'monthly_flow.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class MonthlyFlow {
  /// Returns a new [MonthlyFlow] instance.
  MonthlyFlow({

     this.month,

     this.income,

     this.expense,

     this.net,
  });

  @JsonKey(
    
    name: r'month',
    required: false,
    includeIfNull: false,
  )


  final String? month;



  @JsonKey(
    
    name: r'income',
    required: false,
    includeIfNull: false,
  )


  final num? income;



  @JsonKey(
    
    name: r'expense',
    required: false,
    includeIfNull: false,
  )


  final num? expense;



  @JsonKey(
    
    name: r'net',
    required: false,
    includeIfNull: false,
  )


  final num? net;





    @override
    bool operator ==(Object other) => identical(this, other) || other is MonthlyFlow &&
      other.month == month &&
      other.income == income &&
      other.expense == expense &&
      other.net == net;

    @override
    int get hashCode =>
        month.hashCode +
        income.hashCode +
        expense.hashCode +
        net.hashCode;

  factory MonthlyFlow.fromJson(Map<String, dynamic> json) => _$MonthlyFlowFromJson(json);

  Map<String, dynamic> toJson() => _$MonthlyFlowToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

