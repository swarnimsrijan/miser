//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'networth.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class Networth {
  /// Returns a new [Networth] instance.
  Networth({

     this.bankBalances,

     this.creditCardOutstanding,

     this.networth,

     this.note,
  });

  @JsonKey(
    
    name: r'bankBalances',
    required: false,
    includeIfNull: false,
  )


  final num? bankBalances;



  @JsonKey(
    
    name: r'creditCardOutstanding',
    required: false,
    includeIfNull: false,
  )


  final num? creditCardOutstanding;



  @JsonKey(
    
    name: r'networth',
    required: false,
    includeIfNull: false,
  )


  final num? networth;



  @JsonKey(
    
    name: r'note',
    required: false,
    includeIfNull: false,
  )


  final String? note;





    @override
    bool operator ==(Object other) => identical(this, other) || other is Networth &&
      other.bankBalances == bankBalances &&
      other.creditCardOutstanding == creditCardOutstanding &&
      other.networth == networth &&
      other.note == note;

    @override
    int get hashCode =>
        bankBalances.hashCode +
        creditCardOutstanding.hashCode +
        networth.hashCode +
        note.hashCode;

  factory Networth.fromJson(Map<String, dynamic> json) => _$NetworthFromJson(json);

  Map<String, dynamic> toJson() => _$NetworthToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

