//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:miser_api/src/model/forecast_accuracy.dart';
import 'package:miser_api/src/model/forecast_point.dart';
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'series_forecast.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class SeriesForecast {
  /// Returns a new [SeriesForecast] instance.
  SeriesForecast({

     this.key,

     this.label,

     this.categoryId,

     this.model,

     this.historyMonths,

     this.accuracy,

     this.points,
  });

  @JsonKey(
    
    name: r'key',
    required: false,
    includeIfNull: false,
  )


  final String? key;



  @JsonKey(
    
    name: r'label',
    required: false,
    includeIfNull: false,
  )


  final String? label;



  @JsonKey(
    
    name: r'categoryId',
    required: false,
    includeIfNull: false,
  )


  final int? categoryId;



  @JsonKey(
    
    name: r'model',
    required: false,
    includeIfNull: false,
  )


  final String? model;



  @JsonKey(
    
    name: r'historyMonths',
    required: false,
    includeIfNull: false,
  )


  final int? historyMonths;



  @JsonKey(
    
    name: r'accuracy',
    required: false,
    includeIfNull: false,
  )


  final ForecastAccuracy? accuracy;



  @JsonKey(
    
    name: r'points',
    required: false,
    includeIfNull: false,
  )


  final List<ForecastPoint>? points;





    @override
    bool operator ==(Object other) => identical(this, other) || other is SeriesForecast &&
      other.key == key &&
      other.label == label &&
      other.categoryId == categoryId &&
      other.model == model &&
      other.historyMonths == historyMonths &&
      other.accuracy == accuracy &&
      other.points == points;

    @override
    int get hashCode =>
        key.hashCode +
        label.hashCode +
        categoryId.hashCode +
        model.hashCode +
        historyMonths.hashCode +
        accuracy.hashCode +
        points.hashCode;

  factory SeriesForecast.fromJson(Map<String, dynamic> json) => _$SeriesForecastFromJson(json);

  Map<String, dynamic> toJson() => _$SeriesForecastToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

