// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'health_spending.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$HealthSpendingCWProxy {
  HealthSpending from(DateTime? from);

  HealthSpending to(DateTime? to);

  HealthSpending previousFrom(DateTime? previousFrom);

  HealthSpending previousTo(DateTime? previousTo);

  HealthSpending healthy(num? healthy);

  HealthSpending unhealthy(num? unhealthy);

  HealthSpending neutral(num? neutral);

  HealthSpending total(num? total);

  HealthSpending unhealthyShare(num? unhealthyShare);

  HealthSpending healthyChange(Change? healthyChange);

  HealthSpending unhealthyChange(Change? unhealthyChange);

  HealthSpending topUnhealthy(List<HealthItem>? topUnhealthy);

  HealthSpending topHealthy(List<HealthItem>? topHealthy);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `HealthSpending(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// HealthSpending(...).copyWith(id: 12, name: "My name")
  /// ```
  HealthSpending call({
    DateTime? from,
    DateTime? to,
    DateTime? previousFrom,
    DateTime? previousTo,
    num? healthy,
    num? unhealthy,
    num? neutral,
    num? total,
    num? unhealthyShare,
    Change? healthyChange,
    Change? unhealthyChange,
    List<HealthItem>? topUnhealthy,
    List<HealthItem>? topHealthy,
  });
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfHealthSpending.copyWith(...)` or call `instanceOfHealthSpending.copyWith.fieldName(value)` for a single field.
class _$HealthSpendingCWProxyImpl implements _$HealthSpendingCWProxy {
  const _$HealthSpendingCWProxyImpl(this._value);

  final HealthSpending _value;

  @override
  HealthSpending from(DateTime? from) => call(from: from);

  @override
  HealthSpending to(DateTime? to) => call(to: to);

  @override
  HealthSpending previousFrom(DateTime? previousFrom) =>
      call(previousFrom: previousFrom);

  @override
  HealthSpending previousTo(DateTime? previousTo) =>
      call(previousTo: previousTo);

  @override
  HealthSpending healthy(num? healthy) => call(healthy: healthy);

  @override
  HealthSpending unhealthy(num? unhealthy) => call(unhealthy: unhealthy);

  @override
  HealthSpending neutral(num? neutral) => call(neutral: neutral);

  @override
  HealthSpending total(num? total) => call(total: total);

  @override
  HealthSpending unhealthyShare(num? unhealthyShare) =>
      call(unhealthyShare: unhealthyShare);

  @override
  HealthSpending healthyChange(Change? healthyChange) =>
      call(healthyChange: healthyChange);

  @override
  HealthSpending unhealthyChange(Change? unhealthyChange) =>
      call(unhealthyChange: unhealthyChange);

  @override
  HealthSpending topUnhealthy(List<HealthItem>? topUnhealthy) =>
      call(topUnhealthy: topUnhealthy);

  @override
  HealthSpending topHealthy(List<HealthItem>? topHealthy) =>
      call(topHealthy: topHealthy);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `HealthSpending(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// HealthSpending(...).copyWith(id: 12, name: "My name")
  /// ```
  HealthSpending call({
    Object? from = const $CopyWithPlaceholder(),
    Object? to = const $CopyWithPlaceholder(),
    Object? previousFrom = const $CopyWithPlaceholder(),
    Object? previousTo = const $CopyWithPlaceholder(),
    Object? healthy = const $CopyWithPlaceholder(),
    Object? unhealthy = const $CopyWithPlaceholder(),
    Object? neutral = const $CopyWithPlaceholder(),
    Object? total = const $CopyWithPlaceholder(),
    Object? unhealthyShare = const $CopyWithPlaceholder(),
    Object? healthyChange = const $CopyWithPlaceholder(),
    Object? unhealthyChange = const $CopyWithPlaceholder(),
    Object? topUnhealthy = const $CopyWithPlaceholder(),
    Object? topHealthy = const $CopyWithPlaceholder(),
  }) {
    return HealthSpending(
      from: from == const $CopyWithPlaceholder()
          ? _value.from
          // ignore: cast_nullable_to_non_nullable
          : from as DateTime?,
      to: to == const $CopyWithPlaceholder()
          ? _value.to
          // ignore: cast_nullable_to_non_nullable
          : to as DateTime?,
      previousFrom: previousFrom == const $CopyWithPlaceholder()
          ? _value.previousFrom
          // ignore: cast_nullable_to_non_nullable
          : previousFrom as DateTime?,
      previousTo: previousTo == const $CopyWithPlaceholder()
          ? _value.previousTo
          // ignore: cast_nullable_to_non_nullable
          : previousTo as DateTime?,
      healthy: healthy == const $CopyWithPlaceholder()
          ? _value.healthy
          // ignore: cast_nullable_to_non_nullable
          : healthy as num?,
      unhealthy: unhealthy == const $CopyWithPlaceholder()
          ? _value.unhealthy
          // ignore: cast_nullable_to_non_nullable
          : unhealthy as num?,
      neutral: neutral == const $CopyWithPlaceholder()
          ? _value.neutral
          // ignore: cast_nullable_to_non_nullable
          : neutral as num?,
      total: total == const $CopyWithPlaceholder()
          ? _value.total
          // ignore: cast_nullable_to_non_nullable
          : total as num?,
      unhealthyShare: unhealthyShare == const $CopyWithPlaceholder()
          ? _value.unhealthyShare
          // ignore: cast_nullable_to_non_nullable
          : unhealthyShare as num?,
      healthyChange: healthyChange == const $CopyWithPlaceholder()
          ? _value.healthyChange
          // ignore: cast_nullable_to_non_nullable
          : healthyChange as Change?,
      unhealthyChange: unhealthyChange == const $CopyWithPlaceholder()
          ? _value.unhealthyChange
          // ignore: cast_nullable_to_non_nullable
          : unhealthyChange as Change?,
      topUnhealthy: topUnhealthy == const $CopyWithPlaceholder()
          ? _value.topUnhealthy
          // ignore: cast_nullable_to_non_nullable
          : topUnhealthy as List<HealthItem>?,
      topHealthy: topHealthy == const $CopyWithPlaceholder()
          ? _value.topHealthy
          // ignore: cast_nullable_to_non_nullable
          : topHealthy as List<HealthItem>?,
    );
  }
}

extension $HealthSpendingCopyWith on HealthSpending {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfHealthSpending.copyWith(...)` or `instanceOfHealthSpending.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$HealthSpendingCWProxy get copyWith => _$HealthSpendingCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

HealthSpending _$HealthSpendingFromJson(Map<String, dynamic> json) =>
    $checkedCreate('HealthSpending', json, ($checkedConvert) {
      final val = HealthSpending(
        from: $checkedConvert(
          'from',
          (v) => v == null ? null : DateTime.parse(v as String),
        ),
        to: $checkedConvert(
          'to',
          (v) => v == null ? null : DateTime.parse(v as String),
        ),
        previousFrom: $checkedConvert(
          'previousFrom',
          (v) => v == null ? null : DateTime.parse(v as String),
        ),
        previousTo: $checkedConvert(
          'previousTo',
          (v) => v == null ? null : DateTime.parse(v as String),
        ),
        healthy: $checkedConvert('healthy', (v) => v as num?),
        unhealthy: $checkedConvert('unhealthy', (v) => v as num?),
        neutral: $checkedConvert('neutral', (v) => v as num?),
        total: $checkedConvert('total', (v) => v as num?),
        unhealthyShare: $checkedConvert('unhealthyShare', (v) => v as num?),
        healthyChange: $checkedConvert(
          'healthyChange',
          (v) => v == null ? null : Change.fromJson(v as Map<String, dynamic>),
        ),
        unhealthyChange: $checkedConvert(
          'unhealthyChange',
          (v) => v == null ? null : Change.fromJson(v as Map<String, dynamic>),
        ),
        topUnhealthy: $checkedConvert(
          'topUnhealthy',
          (v) => (v as List<dynamic>?)
              ?.map((e) => HealthItem.fromJson(e as Map<String, dynamic>))
              .toList(),
        ),
        topHealthy: $checkedConvert(
          'topHealthy',
          (v) => (v as List<dynamic>?)
              ?.map((e) => HealthItem.fromJson(e as Map<String, dynamic>))
              .toList(),
        ),
      );
      return val;
    });

Map<String, dynamic> _$HealthSpendingToJson(HealthSpending instance) =>
    <String, dynamic>{
      'from': ?instance.from?.toIso8601String(),
      'to': ?instance.to?.toIso8601String(),
      'previousFrom': ?instance.previousFrom?.toIso8601String(),
      'previousTo': ?instance.previousTo?.toIso8601String(),
      'healthy': ?instance.healthy,
      'unhealthy': ?instance.unhealthy,
      'neutral': ?instance.neutral,
      'total': ?instance.total,
      'unhealthyShare': ?instance.unhealthyShare,
      'healthyChange': ?instance.healthyChange?.toJson(),
      'unhealthyChange': ?instance.unhealthyChange?.toJson(),
      'topUnhealthy': ?instance.topUnhealthy?.map((e) => e.toJson()).toList(),
      'topHealthy': ?instance.topHealthy?.map((e) => e.toJson()).toList(),
    };
