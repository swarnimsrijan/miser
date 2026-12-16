//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:miser_api/src/model/monthly_series.dart';
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'spending_history.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class SpendingHistory {
  /// Returns a new [SpendingHistory] instance.
  SpendingHistory({

     this.from,

     this.to,

     this.lastMonthPartial,

     this.income,

     this.expense,

     this.categories,
  });

  @JsonKey(
    
    name: r'from',
    required: false,
    includeIfNull: false,
  )


  final String? from;



  @JsonKey(
    
    name: r'to',
    required: false,
    includeIfNull: false,
  )


  final String? to;



  @JsonKey(
    
    name: r'lastMonthPartial',
    required: false,
    includeIfNull: false,
  )


  final bool? lastMonthPartial;



  @JsonKey(
    
    name: r'income',
    required: false,
    includeIfNull: false,
  )


  final MonthlySeries? income;



  @JsonKey(
    
    name: r'expense',
    required: false,
    includeIfNull: false,
  )


  final MonthlySeries? expense;



  @JsonKey(
    
    name: r'categories',
    required: false,
    includeIfNull: false,
  )


  final List<MonthlySeries>? categories;





    @override
    bool operator ==(Object other) => identical(this, other) || other is SpendingHistory &&
      other.from == from &&
      other.to == to &&
      other.lastMonthPartial == lastMonthPartial &&
      other.income == income &&
      other.expense == expense &&
      other.categories == categories;

    @override
    int get hashCode =>
        from.hashCode +
        to.hashCode +
        lastMonthPartial.hashCode +
        income.hashCode +
        expense.hashCode +
        categories.hashCode;

  factory SpendingHistory.fromJson(Map<String, dynamic> json) => _$SpendingHistoryFromJson(json);

  Map<String, dynamic> toJson() => _$SpendingHistoryToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

