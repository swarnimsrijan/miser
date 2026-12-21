//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:miser_api/src/model/period_point.dart';
import 'package:miser_api/src/model/category_comparison.dart';
import 'package:miser_api/src/model/period_totals.dart';
import 'package:miser_api/src/model/change.dart';
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'period_comparison_response.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class PeriodComparisonResponse {
  /// Returns a new [PeriodComparisonResponse] instance.
  PeriodComparisonResponse({

     this.period,

     this.current,

     this.previous,

     this.spentChange,

     this.incomeChange,

     this.categories,

     this.history,
  });

  @JsonKey(
    
    name: r'period',
    required: false,
    includeIfNull: false,
  )


  final PeriodComparisonResponsePeriodEnum? period;



  @JsonKey(
    
    name: r'current',
    required: false,
    includeIfNull: false,
  )


  final PeriodTotals? current;



  @JsonKey(
    
    name: r'previous',
    required: false,
    includeIfNull: false,
  )


  final PeriodTotals? previous;



  @JsonKey(
    
    name: r'spentChange',
    required: false,
    includeIfNull: false,
  )


  final Change? spentChange;



  @JsonKey(
    
    name: r'incomeChange',
    required: false,
    includeIfNull: false,
  )


  final Change? incomeChange;



  @JsonKey(
    
    name: r'categories',
    required: false,
    includeIfNull: false,
  )


  final List<CategoryComparison>? categories;



  @JsonKey(
    
    name: r'history',
    required: false,
    includeIfNull: false,
  )


  final List<PeriodPoint>? history;





    @override
    bool operator ==(Object other) => identical(this, other) || other is PeriodComparisonResponse &&
      other.period == period &&
      other.current == current &&
      other.previous == previous &&
      other.spentChange == spentChange &&
      other.incomeChange == incomeChange &&
      other.categories == categories &&
      other.history == history;

    @override
    int get hashCode =>
        period.hashCode +
        current.hashCode +
        previous.hashCode +
        spentChange.hashCode +
        incomeChange.hashCode +
        categories.hashCode +
        history.hashCode;

  factory PeriodComparisonResponse.fromJson(Map<String, dynamic> json) => _$PeriodComparisonResponseFromJson(json);

  Map<String, dynamic> toJson() => _$PeriodComparisonResponseToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

enum PeriodComparisonResponsePeriodEnum {
@JsonValue(r'WEEK')
WEEK(r'WEEK'),
@JsonValue(r'MONTH')
MONTH(r'MONTH'),
@JsonValue(r'YEAR')
YEAR(r'YEAR');

const PeriodComparisonResponsePeriodEnum(this.value);

final String value;

@override
String toString() => value;
}


