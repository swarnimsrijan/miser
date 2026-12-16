//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:miser_api/src/model/series_forecast.dart';
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'spending_forecast.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class SpendingForecast {
  /// Returns a new [SpendingForecast] instance.
  SpendingForecast({

     this.trainedFrom,

     this.trainedTo,

     this.historyMonths,

     this.lastMonthPartial,

     this.income,

     this.expense,

     this.categories,
  });

  @JsonKey(
    
    name: r'trainedFrom',
    required: false,
    includeIfNull: false,
  )


  final String? trainedFrom;



  @JsonKey(
    
    name: r'trainedTo',
    required: false,
    includeIfNull: false,
  )


  final String? trainedTo;



  @JsonKey(
    
    name: r'historyMonths',
    required: false,
    includeIfNull: false,
  )


  final int? historyMonths;



  @JsonKey(
    
    name: r'lastMonthPartial',
    required: false,
    includeIfNull: false,
  )


  final bool? lastMonthPartial;



  @JsonKey(
    
    name: r'income',
    required: false,
    includeIfNull: false,
  )


  final SeriesForecast? income;



  @JsonKey(
    
    name: r'expense',
    required: false,
    includeIfNull: false,
  )


  final SeriesForecast? expense;



  @JsonKey(
    
    name: r'categories',
    required: false,
    includeIfNull: false,
  )


  final List<SeriesForecast>? categories;





    @override
    bool operator ==(Object other) => identical(this, other) || other is SpendingForecast &&
      other.trainedFrom == trainedFrom &&
      other.trainedTo == trainedTo &&
      other.historyMonths == historyMonths &&
      other.lastMonthPartial == lastMonthPartial &&
      other.income == income &&
      other.expense == expense &&
      other.categories == categories;

    @override
    int get hashCode =>
        trainedFrom.hashCode +
        trainedTo.hashCode +
        historyMonths.hashCode +
        lastMonthPartial.hashCode +
        income.hashCode +
        expense.hashCode +
        categories.hashCode;

  factory SpendingForecast.fromJson(Map<String, dynamic> json) => _$SpendingForecastFromJson(json);

  Map<String, dynamic> toJson() => _$SpendingForecastToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

