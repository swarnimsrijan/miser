// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'monthly_by_source.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$MonthlyBySourceCWProxy {
  MonthlyBySource sources(List<SpendSource>? sources);

  MonthlyBySource months(List<MonthSourceSpend>? months);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `MonthlyBySource(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// MonthlyBySource(...).copyWith(id: 12, name: "My name")
  /// ```
  MonthlyBySource call({
    List<SpendSource>? sources,
    List<MonthSourceSpend>? months,
  });
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfMonthlyBySource.copyWith(...)` or call `instanceOfMonthlyBySource.copyWith.fieldName(value)` for a single field.
class _$MonthlyBySourceCWProxyImpl implements _$MonthlyBySourceCWProxy {
  const _$MonthlyBySourceCWProxyImpl(this._value);

  final MonthlyBySource _value;

  @override
  MonthlyBySource sources(List<SpendSource>? sources) => call(sources: sources);

  @override
  MonthlyBySource months(List<MonthSourceSpend>? months) =>
      call(months: months);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `MonthlyBySource(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// MonthlyBySource(...).copyWith(id: 12, name: "My name")
  /// ```
  MonthlyBySource call({
    Object? sources = const $CopyWithPlaceholder(),
    Object? months = const $CopyWithPlaceholder(),
  }) {
    return MonthlyBySource(
      sources: sources == const $CopyWithPlaceholder()
          ? _value.sources
          // ignore: cast_nullable_to_non_nullable
          : sources as List<SpendSource>?,
      months: months == const $CopyWithPlaceholder()
          ? _value.months
          // ignore: cast_nullable_to_non_nullable
          : months as List<MonthSourceSpend>?,
    );
  }
}

extension $MonthlyBySourceCopyWith on MonthlyBySource {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfMonthlyBySource.copyWith(...)` or `instanceOfMonthlyBySource.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$MonthlyBySourceCWProxy get copyWith => _$MonthlyBySourceCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

MonthlyBySource _$MonthlyBySourceFromJson(Map<String, dynamic> json) =>
    $checkedCreate('MonthlyBySource', json, ($checkedConvert) {
      final val = MonthlyBySource(
        sources: $checkedConvert(
          'sources',
          (v) => (v as List<dynamic>?)
              ?.map((e) => SpendSource.fromJson(e as Map<String, dynamic>))
              .toList(),
        ),
        months: $checkedConvert(
          'months',
          (v) => (v as List<dynamic>?)
              ?.map((e) => MonthSourceSpend.fromJson(e as Map<String, dynamic>))
              .toList(),
        ),
      );
      return val;
    });

Map<String, dynamic> _$MonthlyBySourceToJson(MonthlyBySource instance) =>
    <String, dynamic>{
      'sources': ?instance.sources?.map((e) => e.toJson()).toList(),
      'months': ?instance.months?.map((e) => e.toJson()).toList(),
    };
