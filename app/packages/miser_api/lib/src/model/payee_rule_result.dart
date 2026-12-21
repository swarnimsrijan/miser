//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:miser_api/src/model/payee_rule_response.dart';
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'payee_rule_result.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class PayeeRuleResult {
  /// Returns a new [PayeeRuleResult] instance.
  PayeeRuleResult({

     this.rule,

     this.updatedTransactions,
  });

  @JsonKey(
    
    name: r'rule',
    required: false,
    includeIfNull: false,
  )


  final PayeeRuleResponse? rule;



  @JsonKey(
    
    name: r'updatedTransactions',
    required: false,
    includeIfNull: false,
  )


  final int? updatedTransactions;





    @override
    bool operator ==(Object other) => identical(this, other) || other is PayeeRuleResult &&
      other.rule == rule &&
      other.updatedTransactions == updatedTransactions;

    @override
    int get hashCode =>
        rule.hashCode +
        updatedTransactions.hashCode;

  factory PayeeRuleResult.fromJson(Map<String, dynamic> json) => _$PayeeRuleResultFromJson(json);

  Map<String, dynamic> toJson() => _$PayeeRuleResultToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

