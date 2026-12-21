//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'method_spend.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class MethodSpend {
  /// Returns a new [MethodSpend] instance.
  MethodSpend({

     this.method,

     this.spent,

     this.transactionCount,
  });

  @JsonKey(
    
    name: r'method',
    required: false,
    includeIfNull: false,
  )


  final String? method;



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





    @override
    bool operator ==(Object other) => identical(this, other) || other is MethodSpend &&
      other.method == method &&
      other.spent == spent &&
      other.transactionCount == transactionCount;

    @override
    int get hashCode =>
        method.hashCode +
        spent.hashCode +
        transactionCount.hashCode;

  factory MethodSpend.fromJson(Map<String, dynamic> json) => _$MethodSpendFromJson(json);

  Map<String, dynamic> toJson() => _$MethodSpendToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

