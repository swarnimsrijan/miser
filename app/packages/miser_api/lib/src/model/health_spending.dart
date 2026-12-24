//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:miser_api/src/model/change.dart';
import 'package:miser_api/src/model/health_item.dart';
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'health_spending.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class HealthSpending {
  /// Returns a new [HealthSpending] instance.
  HealthSpending({

     this.from,

     this.to,

     this.previousFrom,

     this.previousTo,

     this.healthy,

     this.unhealthy,

     this.neutral,

     this.total,

     this.unhealthyShare,

     this.healthyChange,

     this.unhealthyChange,

     this.topUnhealthy,

     this.topHealthy,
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
    
    name: r'previousFrom',
    required: false,
    includeIfNull: false,
  )


  final DateTime? previousFrom;



  @JsonKey(
    
    name: r'previousTo',
    required: false,
    includeIfNull: false,
  )


  final DateTime? previousTo;



  @JsonKey(
    
    name: r'healthy',
    required: false,
    includeIfNull: false,
  )


  final num? healthy;



  @JsonKey(
    
    name: r'unhealthy',
    required: false,
    includeIfNull: false,
  )


  final num? unhealthy;



  @JsonKey(
    
    name: r'neutral',
    required: false,
    includeIfNull: false,
  )


  final num? neutral;



  @JsonKey(
    
    name: r'total',
    required: false,
    includeIfNull: false,
  )


  final num? total;



  @JsonKey(
    
    name: r'unhealthyShare',
    required: false,
    includeIfNull: false,
  )


  final num? unhealthyShare;



  @JsonKey(
    
    name: r'healthyChange',
    required: false,
    includeIfNull: false,
  )


  final Change? healthyChange;



  @JsonKey(
    
    name: r'unhealthyChange',
    required: false,
    includeIfNull: false,
  )


  final Change? unhealthyChange;



  @JsonKey(
    
    name: r'topUnhealthy',
    required: false,
    includeIfNull: false,
  )


  final List<HealthItem>? topUnhealthy;



  @JsonKey(
    
    name: r'topHealthy',
    required: false,
    includeIfNull: false,
  )


  final List<HealthItem>? topHealthy;





    @override
    bool operator ==(Object other) => identical(this, other) || other is HealthSpending &&
      other.from == from &&
      other.to == to &&
      other.previousFrom == previousFrom &&
      other.previousTo == previousTo &&
      other.healthy == healthy &&
      other.unhealthy == unhealthy &&
      other.neutral == neutral &&
      other.total == total &&
      other.unhealthyShare == unhealthyShare &&
      other.healthyChange == healthyChange &&
      other.unhealthyChange == unhealthyChange &&
      other.topUnhealthy == topUnhealthy &&
      other.topHealthy == topHealthy;

    @override
    int get hashCode =>
        from.hashCode +
        to.hashCode +
        previousFrom.hashCode +
        previousTo.hashCode +
        healthy.hashCode +
        unhealthy.hashCode +
        neutral.hashCode +
        total.hashCode +
        unhealthyShare.hashCode +
        healthyChange.hashCode +
        unhealthyChange.hashCode +
        topUnhealthy.hashCode +
        topHealthy.hashCode;

  factory HealthSpending.fromJson(Map<String, dynamic> json) => _$HealthSpendingFromJson(json);

  Map<String, dynamic> toJson() => _$HealthSpendingToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

