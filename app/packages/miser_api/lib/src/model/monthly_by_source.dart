//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:miser_api/src/model/spend_source.dart';
import 'package:miser_api/src/model/month_source_spend.dart';
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'monthly_by_source.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class MonthlyBySource {
  /// Returns a new [MonthlyBySource] instance.
  MonthlyBySource({

     this.sources,

     this.months,
  });

  @JsonKey(
    
    name: r'sources',
    required: false,
    includeIfNull: false,
  )


  final List<SpendSource>? sources;



  @JsonKey(
    
    name: r'months',
    required: false,
    includeIfNull: false,
  )


  final List<MonthSourceSpend>? months;





    @override
    bool operator ==(Object other) => identical(this, other) || other is MonthlyBySource &&
      other.sources == sources &&
      other.months == months;

    @override
    int get hashCode =>
        sources.hashCode +
        months.hashCode;

  factory MonthlyBySource.fromJson(Map<String, dynamic> json) => _$MonthlyBySourceFromJson(json);

  Map<String, dynamic> toJson() => _$MonthlyBySourceToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

