//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'forecast_accuracy.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class ForecastAccuracy {
  /// Returns a new [ForecastAccuracy] instance.
  ForecastAccuracy({

     this.mae,

     this.mapePercent,

     this.backtestMonths,
  });

  @JsonKey(
    
    name: r'mae',
    required: false,
    includeIfNull: false,
  )


  final num? mae;



  @JsonKey(
    
    name: r'mapePercent',
    required: false,
    includeIfNull: false,
  )


  final num? mapePercent;



  @JsonKey(
    
    name: r'backtestMonths',
    required: false,
    includeIfNull: false,
  )


  final int? backtestMonths;





    @override
    bool operator ==(Object other) => identical(this, other) || other is ForecastAccuracy &&
      other.mae == mae &&
      other.mapePercent == mapePercent &&
      other.backtestMonths == backtestMonths;

    @override
    int get hashCode =>
        mae.hashCode +
        mapePercent.hashCode +
        backtestMonths.hashCode;

  factory ForecastAccuracy.fromJson(Map<String, dynamic> json) => _$ForecastAccuracyFromJson(json);

  Map<String, dynamic> toJson() => _$ForecastAccuracyToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

