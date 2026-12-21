//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'timeline_bucket.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class TimelineBucket {
  /// Returns a new [TimelineBucket] instance.
  TimelineBucket({

     this.from,

     this.to,

     this.spent,

     this.income,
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





    @override
    bool operator ==(Object other) => identical(this, other) || other is TimelineBucket &&
      other.from == from &&
      other.to == to &&
      other.spent == spent &&
      other.income == income;

    @override
    int get hashCode =>
        from.hashCode +
        to.hashCode +
        spent.hashCode +
        income.hashCode;

  factory TimelineBucket.fromJson(Map<String, dynamic> json) => _$TimelineBucketFromJson(json);

  Map<String, dynamic> toJson() => _$TimelineBucketToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

