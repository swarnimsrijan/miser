//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:miser_api/src/model/timeline_bucket.dart';
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'timeline.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class Timeline {
  /// Returns a new [Timeline] instance.
  Timeline({

     this.from,

     this.to,

     this.granularity,

     this.buckets,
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
    
    name: r'granularity',
    required: false,
    includeIfNull: false,
  )


  final TimelineGranularityEnum? granularity;



  @JsonKey(
    
    name: r'buckets',
    required: false,
    includeIfNull: false,
  )


  final List<TimelineBucket>? buckets;





    @override
    bool operator ==(Object other) => identical(this, other) || other is Timeline &&
      other.from == from &&
      other.to == to &&
      other.granularity == granularity &&
      other.buckets == buckets;

    @override
    int get hashCode =>
        from.hashCode +
        to.hashCode +
        granularity.hashCode +
        buckets.hashCode;

  factory Timeline.fromJson(Map<String, dynamic> json) => _$TimelineFromJson(json);

  Map<String, dynamic> toJson() => _$TimelineToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

enum TimelineGranularityEnum {
@JsonValue(r'DAY')
DAY(r'DAY'),
@JsonValue(r'WEEK')
WEEK(r'WEEK'),
@JsonValue(r'MONTH')
MONTH(r'MONTH');

const TimelineGranularityEnum(this.value);

final String value;

@override
String toString() => value;
}


