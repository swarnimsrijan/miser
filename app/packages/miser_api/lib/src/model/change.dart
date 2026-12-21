//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'change.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class Change {
  /// Returns a new [Change] instance.
  Change({

     this.amount,

     this.percent,
  });

  @JsonKey(
    
    name: r'amount',
    required: false,
    includeIfNull: false,
  )


  final num? amount;



  @JsonKey(
    
    name: r'percent',
    required: false,
    includeIfNull: false,
  )


  final num? percent;





    @override
    bool operator ==(Object other) => identical(this, other) || other is Change &&
      other.amount == amount &&
      other.percent == percent;

    @override
    int get hashCode =>
        amount.hashCode +
        percent.hashCode;

  factory Change.fromJson(Map<String, dynamic> json) => _$ChangeFromJson(json);

  Map<String, dynamic> toJson() => _$ChangeToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

