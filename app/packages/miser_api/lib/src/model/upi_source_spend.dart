//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:miser_api/src/model/upi_handle.dart';
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'upi_source_spend.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class UpiSourceSpend {
  /// Returns a new [UpiSourceSpend] instance.
  UpiSourceSpend({

     this.sourceKey,

     this.sourceName,

     this.spent,

     this.transactionCount,

     this.upiIds,
  });

  @JsonKey(
    
    name: r'sourceKey',
    required: false,
    includeIfNull: false,
  )


  final String? sourceKey;



  @JsonKey(
    
    name: r'sourceName',
    required: false,
    includeIfNull: false,
  )


  final String? sourceName;



  @JsonKey(
    
    name: r'spent',
    required: false,
    includeIfNull: false,
  )


  final num? spent;



  @JsonKey(
    
    name: r'transactionCount',
    required: false,
    includeIfNull: false,
  )


  final int? transactionCount;



  @JsonKey(
    
    name: r'upiIds',
    required: false,
    includeIfNull: false,
  )


  final List<UpiHandle>? upiIds;





    @override
    bool operator ==(Object other) => identical(this, other) || other is UpiSourceSpend &&
      other.sourceKey == sourceKey &&
      other.sourceName == sourceName &&
      other.spent == spent &&
      other.transactionCount == transactionCount &&
      other.upiIds == upiIds;

    @override
    int get hashCode =>
        sourceKey.hashCode +
        sourceName.hashCode +
        spent.hashCode +
        transactionCount.hashCode +
        upiIds.hashCode;

  factory UpiSourceSpend.fromJson(Map<String, dynamic> json) => _$UpiSourceSpendFromJson(json);

  Map<String, dynamic> toJson() => _$UpiSourceSpendToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

