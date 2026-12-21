//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'source_month_spend.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class SourceMonthSpend {
  /// Returns a new [SourceMonthSpend] instance.
  SourceMonthSpend({

     this.key,

     this.spent,
  });

  @JsonKey(
    
    name: r'key',
    required: false,
    includeIfNull: false,
  )


  final String? key;



  @JsonKey(
    
    name: r'spent',
    required: false,
    includeIfNull: false,
  )


  final num? spent;





    @override
    bool operator ==(Object other) => identical(this, other) || other is SourceMonthSpend &&
      other.key == key &&
      other.spent == spent;

    @override
    int get hashCode =>
        key.hashCode +
        spent.hashCode;

  factory SourceMonthSpend.fromJson(Map<String, dynamic> json) => _$SourceMonthSpendFromJson(json);

  Map<String, dynamic> toJson() => _$SourceMonthSpendToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

