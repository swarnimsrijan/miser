// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'month_source_spend.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$MonthSourceSpendCWProxy {
  MonthSourceSpend month(String? month);

  MonthSourceSpend spent(num? spent);

  MonthSourceSpend sources(List<SourceMonthSpend>? sources);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `MonthSourceSpend(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// MonthSourceSpend(...).copyWith(id: 12, name: "My name")
  /// ```
  MonthSourceSpend call({
    String? month,
    num? spent,
    List<SourceMonthSpend>? sources,
  });
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfMonthSourceSpend.copyWith(...)` or call `instanceOfMonthSourceSpend.copyWith.fieldName(value)` for a single field.
class _$MonthSourceSpendCWProxyImpl implements _$MonthSourceSpendCWProxy {
  const _$MonthSourceSpendCWProxyImpl(this._value);

  final MonthSourceSpend _value;

  @override
  MonthSourceSpend month(String? month) => call(month: month);

  @override
  MonthSourceSpend spent(num? spent) => call(spent: spent);

  @override
  MonthSourceSpend sources(List<SourceMonthSpend>? sources) =>
      call(sources: sources);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `MonthSourceSpend(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// MonthSourceSpend(...).copyWith(id: 12, name: "My name")
  /// ```
  MonthSourceSpend call({
    Object? month = const $CopyWithPlaceholder(),
    Object? spent = const $CopyWithPlaceholder(),
    Object? sources = const $CopyWithPlaceholder(),
  }) {
    return MonthSourceSpend(
      month: month == const $CopyWithPlaceholder()
          ? _value.month
          // ignore: cast_nullable_to_non_nullable
          : month as String?,
      spent: spent == const $CopyWithPlaceholder()
          ? _value.spent
          // ignore: cast_nullable_to_non_nullable
          : spent as num?,
      sources: sources == const $CopyWithPlaceholder()
          ? _value.sources
          // ignore: cast_nullable_to_non_nullable
          : sources as List<SourceMonthSpend>?,
    );
  }
}

extension $MonthSourceSpendCopyWith on MonthSourceSpend {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfMonthSourceSpend.copyWith(...)` or `instanceOfMonthSourceSpend.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$MonthSourceSpendCWProxy get copyWith => _$MonthSourceSpendCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

MonthSourceSpend _$MonthSourceSpendFromJson(Map<String, dynamic> json) =>
    $checkedCreate('MonthSourceSpend', json, ($checkedConvert) {
      final val = MonthSourceSpend(
        month: $checkedConvert('month', (v) => v as String?),
        spent: $checkedConvert('spent', (v) => v as num?),
        sources: $checkedConvert(
          'sources',
          (v) => (v as List<dynamic>?)
              ?.map((e) => SourceMonthSpend.fromJson(e as Map<String, dynamic>))
              .toList(),
        ),
      );
      return val;
    });

Map<String, dynamic> _$MonthSourceSpendToJson(MonthSourceSpend instance) =>
    <String, dynamic>{
      'month': ?instance.month,
      'spent': ?instance.spent,
      'sources': ?instance.sources?.map((e) => e.toJson()).toList(),
    };
