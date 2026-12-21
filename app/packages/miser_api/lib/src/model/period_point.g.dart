// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'period_point.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$PeriodPointCWProxy {
  PeriodPoint from(DateTime? from);

  PeriodPoint to(DateTime? to);

  PeriodPoint spent(num? spent);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `PeriodPoint(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// PeriodPoint(...).copyWith(id: 12, name: "My name")
  /// ```
  PeriodPoint call({DateTime? from, DateTime? to, num? spent});
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfPeriodPoint.copyWith(...)` or call `instanceOfPeriodPoint.copyWith.fieldName(value)` for a single field.
class _$PeriodPointCWProxyImpl implements _$PeriodPointCWProxy {
  const _$PeriodPointCWProxyImpl(this._value);

  final PeriodPoint _value;

  @override
  PeriodPoint from(DateTime? from) => call(from: from);

  @override
  PeriodPoint to(DateTime? to) => call(to: to);

  @override
  PeriodPoint spent(num? spent) => call(spent: spent);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `PeriodPoint(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// PeriodPoint(...).copyWith(id: 12, name: "My name")
  /// ```
  PeriodPoint call({
    Object? from = const $CopyWithPlaceholder(),
    Object? to = const $CopyWithPlaceholder(),
    Object? spent = const $CopyWithPlaceholder(),
  }) {
    return PeriodPoint(
      from: from == const $CopyWithPlaceholder()
          ? _value.from
          // ignore: cast_nullable_to_non_nullable
          : from as DateTime?,
      to: to == const $CopyWithPlaceholder()
          ? _value.to
          // ignore: cast_nullable_to_non_nullable
          : to as DateTime?,
      spent: spent == const $CopyWithPlaceholder()
          ? _value.spent
          // ignore: cast_nullable_to_non_nullable
          : spent as num?,
    );
  }
}

extension $PeriodPointCopyWith on PeriodPoint {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfPeriodPoint.copyWith(...)` or `instanceOfPeriodPoint.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$PeriodPointCWProxy get copyWith => _$PeriodPointCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

PeriodPoint _$PeriodPointFromJson(Map<String, dynamic> json) =>
    $checkedCreate('PeriodPoint', json, ($checkedConvert) {
      final val = PeriodPoint(
        from: $checkedConvert(
          'from',
          (v) => v == null ? null : DateTime.parse(v as String),
        ),
        to: $checkedConvert(
          'to',
          (v) => v == null ? null : DateTime.parse(v as String),
        ),
        spent: $checkedConvert('spent', (v) => v as num?),
      );
      return val;
    });

Map<String, dynamic> _$PeriodPointToJson(PeriodPoint instance) =>
    <String, dynamic>{
      'from': ?instance.from?.toIso8601String(),
      'to': ?instance.to?.toIso8601String(),
      'spent': ?instance.spent,
    };
