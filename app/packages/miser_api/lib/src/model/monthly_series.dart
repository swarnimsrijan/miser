//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'monthly_series.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class MonthlySeries {
  /// Returns a new [MonthlySeries] instance.
  MonthlySeries({

     this.key,

     this.label,

     this.categoryId,

     this.months,

     this.values,

     this.nonZeroMonths,

     this.total,
  });

  @JsonKey(
    
    name: r'key',
    required: false,
    includeIfNull: false,
  )


  final String? key;



  @JsonKey(
    
    name: r'label',
    required: false,
    includeIfNull: false,
  )


  final String? label;



  @JsonKey(
    
    name: r'categoryId',
    required: false,
    includeIfNull: false,
  )


  final int? categoryId;



  @JsonKey(
    
    name: r'months',
    required: false,
    includeIfNull: false,
  )


  final List<String>? months;



  @JsonKey(
    
    name: r'values',
    required: false,
    includeIfNull: false,
  )


  final List<double>? values;



  @JsonKey(
    
    name: r'nonZeroMonths',
    required: false,
    includeIfNull: false,
  )


  final int? nonZeroMonths;



  @JsonKey(
    
    name: r'total',
    required: false,
    includeIfNull: false,
  )


  final double? total;





    @override
    bool operator ==(Object other) => identical(this, other) || other is MonthlySeries &&
      other.key == key &&
      other.label == label &&
      other.categoryId == categoryId &&
      other.months == months &&
      other.values == values &&
      other.nonZeroMonths == nonZeroMonths &&
      other.total == total;

    @override
    int get hashCode =>
        key.hashCode +
        label.hashCode +
        categoryId.hashCode +
        months.hashCode +
        values.hashCode +
        nonZeroMonths.hashCode +
        total.hashCode;

  factory MonthlySeries.fromJson(Map<String, dynamic> json) => _$MonthlySeriesFromJson(json);

  Map<String, dynamic> toJson() => _$MonthlySeriesToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

