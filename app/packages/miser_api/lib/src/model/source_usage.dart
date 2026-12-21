//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'source_usage.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class SourceUsage {
  /// Returns a new [SourceUsage] instance.
  SourceUsage({

     this.statements,

     this.transactions,

     this.upiIds,
  });

  @JsonKey(
    
    name: r'statements',
    required: false,
    includeIfNull: false,
  )


  final int? statements;



  @JsonKey(
    
    name: r'transactions',
    required: false,
    includeIfNull: false,
  )


  final int? transactions;



  @JsonKey(
    
    name: r'upiIds',
    required: false,
    includeIfNull: false,
  )


  final int? upiIds;





    @override
    bool operator ==(Object other) => identical(this, other) || other is SourceUsage &&
      other.statements == statements &&
      other.transactions == transactions &&
      other.upiIds == upiIds;

    @override
    int get hashCode =>
        statements.hashCode +
        transactions.hashCode +
        upiIds.hashCode;

  factory SourceUsage.fromJson(Map<String, dynamic> json) => _$SourceUsageFromJson(json);

  Map<String, dynamic> toJson() => _$SourceUsageToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

