// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'timeline.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$TimelineCWProxy {
  Timeline from(DateTime? from);

  Timeline to(DateTime? to);

  Timeline granularity(TimelineGranularityEnum? granularity);

  Timeline buckets(List<TimelineBucket>? buckets);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `Timeline(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// Timeline(...).copyWith(id: 12, name: "My name")
  /// ```
  Timeline call({
    DateTime? from,
    DateTime? to,
    TimelineGranularityEnum? granularity,
    List<TimelineBucket>? buckets,
  });
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfTimeline.copyWith(...)` or call `instanceOfTimeline.copyWith.fieldName(value)` for a single field.
class _$TimelineCWProxyImpl implements _$TimelineCWProxy {
  const _$TimelineCWProxyImpl(this._value);

  final Timeline _value;

  @override
  Timeline from(DateTime? from) => call(from: from);

  @override
  Timeline to(DateTime? to) => call(to: to);

  @override
  Timeline granularity(TimelineGranularityEnum? granularity) =>
      call(granularity: granularity);

  @override
  Timeline buckets(List<TimelineBucket>? buckets) => call(buckets: buckets);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `Timeline(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// Timeline(...).copyWith(id: 12, name: "My name")
  /// ```
  Timeline call({
    Object? from = const $CopyWithPlaceholder(),
    Object? to = const $CopyWithPlaceholder(),
    Object? granularity = const $CopyWithPlaceholder(),
    Object? buckets = const $CopyWithPlaceholder(),
  }) {
    return Timeline(
      from: from == const $CopyWithPlaceholder()
          ? _value.from
          // ignore: cast_nullable_to_non_nullable
          : from as DateTime?,
      to: to == const $CopyWithPlaceholder()
          ? _value.to
          // ignore: cast_nullable_to_non_nullable
          : to as DateTime?,
      granularity: granularity == const $CopyWithPlaceholder()
          ? _value.granularity
          // ignore: cast_nullable_to_non_nullable
          : granularity as TimelineGranularityEnum?,
      buckets: buckets == const $CopyWithPlaceholder()
          ? _value.buckets
          // ignore: cast_nullable_to_non_nullable
          : buckets as List<TimelineBucket>?,
    );
  }
}

extension $TimelineCopyWith on Timeline {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfTimeline.copyWith(...)` or `instanceOfTimeline.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$TimelineCWProxy get copyWith => _$TimelineCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

Timeline _$TimelineFromJson(Map<String, dynamic> json) =>
    $checkedCreate('Timeline', json, ($checkedConvert) {
      final val = Timeline(
        from: $checkedConvert(
          'from',
          (v) => v == null ? null : DateTime.parse(v as String),
        ),
        to: $checkedConvert(
          'to',
          (v) => v == null ? null : DateTime.parse(v as String),
        ),
        granularity: $checkedConvert(
          'granularity',
          (v) => $enumDecodeNullable(_$TimelineGranularityEnumEnumMap, v),
        ),
        buckets: $checkedConvert(
          'buckets',
          (v) => (v as List<dynamic>?)
              ?.map((e) => TimelineBucket.fromJson(e as Map<String, dynamic>))
              .toList(),
        ),
      );
      return val;
    });

Map<String, dynamic> _$TimelineToJson(Timeline instance) => <String, dynamic>{
  'from': ?instance.from?.toIso8601String(),
  'to': ?instance.to?.toIso8601String(),
  'granularity': ?_$TimelineGranularityEnumEnumMap[instance.granularity],
  'buckets': ?instance.buckets?.map((e) => e.toJson()).toList(),
};

const _$TimelineGranularityEnumEnumMap = {
  TimelineGranularityEnum.DAY: 'DAY',
  TimelineGranularityEnum.WEEK: 'WEEK',
  TimelineGranularityEnum.MONTH: 'MONTH',
};
