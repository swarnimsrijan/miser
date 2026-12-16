//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'forecast_point.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class ForecastPoint {
  /// Returns a new [ForecastPoint] instance.
  ForecastPoint({

     this.month,

     this.amount,

     this.low,

     this.high,
  });

  @JsonKey(
    
    name: r'month',
    required: false,
    includeIfNull: false,
  )


  final String? month;



  @JsonKey(
    
    name: r'amount',
    required: false,
    includeIfNull: false,
  )


  final num? amount;



  @JsonKey(
    
    name: r'low',
    required: false,
    includeIfNull: false,
  )


  final num? low;



  @JsonKey(
    
    name: r'high',
    required: false,
    includeIfNull: false,
  )


  final num? high;





    @override
    bool operator ==(Object other) => identical(this, other) || other is ForecastPoint &&
      other.month == month &&
      other.amount == amount &&
      other.low == low &&
      other.high == high;

    @override
    int get hashCode =>
        month.hashCode +
        amount.hashCode +
        low.hashCode +
        high.hashCode;

  factory ForecastPoint.fromJson(Map<String, dynamic> json) => _$ForecastPointFromJson(json);

  Map<String, dynamic> toJson() => _$ForecastPointToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

