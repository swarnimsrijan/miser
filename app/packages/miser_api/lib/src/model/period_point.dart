//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'period_point.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class PeriodPoint {
  /// Returns a new [PeriodPoint] instance.
  PeriodPoint({

     this.from,

     this.to,

     this.spent,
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





    @override
    bool operator ==(Object other) => identical(this, other) || other is PeriodPoint &&
      other.from == from &&
      other.to == to &&
      other.spent == spent;

    @override
    int get hashCode =>
        from.hashCode +
        to.hashCode +
        spent.hashCode;

  factory PeriodPoint.fromJson(Map<String, dynamic> json) => _$PeriodPointFromJson(json);

  Map<String, dynamic> toJson() => _$PeriodPointToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

