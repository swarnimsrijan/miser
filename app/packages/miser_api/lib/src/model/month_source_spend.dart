//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:miser_api/src/model/source_month_spend.dart';
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'month_source_spend.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class MonthSourceSpend {
  /// Returns a new [MonthSourceSpend] instance.
  MonthSourceSpend({

     this.month,

     this.spent,

     this.sources,
  });

  @JsonKey(
    
    name: r'month',
    required: false,
    includeIfNull: false,
  )


  final String? month;



  @JsonKey(
    
    name: r'spent',
    required: false,
    includeIfNull: false,
  )


  final num? spent;



  @JsonKey(
    
    name: r'sources',
    required: false,
    includeIfNull: false,
  )


  final List<SourceMonthSpend>? sources;





    @override
    bool operator ==(Object other) => identical(this, other) || other is MonthSourceSpend &&
      other.month == month &&
      other.spent == spent &&
      other.sources == sources;

    @override
    int get hashCode =>
        month.hashCode +
        spent.hashCode +
        sources.hashCode;

  factory MonthSourceSpend.fromJson(Map<String, dynamic> json) => _$MonthSourceSpendFromJson(json);

  Map<String, dynamic> toJson() => _$MonthSourceSpendToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

