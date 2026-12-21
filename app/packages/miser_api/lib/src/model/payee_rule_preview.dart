//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'payee_rule_preview.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class PayeeRulePreview {
  /// Returns a new [PayeeRulePreview] instance.
  PayeeRulePreview({

     this.pattern,

     this.matchingTransactions,
  });

  @JsonKey(
    
    name: r'pattern',
    required: false,
    includeIfNull: false,
  )


  final String? pattern;



  @JsonKey(
    
    name: r'matchingTransactions',
    required: false,
    includeIfNull: false,
  )


  final int? matchingTransactions;





    @override
    bool operator ==(Object other) => identical(this, other) || other is PayeeRulePreview &&
      other.pattern == pattern &&
      other.matchingTransactions == matchingTransactions;

    @override
    int get hashCode =>
        pattern.hashCode +
        matchingTransactions.hashCode;

  factory PayeeRulePreview.fromJson(Map<String, dynamic> json) => _$PayeeRulePreviewFromJson(json);

  Map<String, dynamic> toJson() => _$PayeeRulePreviewToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

