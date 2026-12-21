// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'timeline_bucket.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$TimelineBucketCWProxy {
  TimelineBucket from(DateTime? from);

  TimelineBucket to(DateTime? to);

  TimelineBucket spent(num? spent);

  TimelineBucket income(num? income);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `TimelineBucket(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// TimelineBucket(...).copyWith(id: 12, name: "My name")
  /// ```
  TimelineBucket call({DateTime? from, DateTime? to, num? spent, num? income});
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfTimelineBucket.copyWith(...)` or call `instanceOfTimelineBucket.copyWith.fieldName(value)` for a single field.
class _$TimelineBucketCWProxyImpl implements _$TimelineBucketCWProxy {
  const _$TimelineBucketCWProxyImpl(this._value);

  final TimelineBucket _value;

  @override
  TimelineBucket from(DateTime? from) => call(from: from);

  @override
  TimelineBucket to(DateTime? to) => call(to: to);

  @override
  TimelineBucket spent(num? spent) => call(spent: spent);

  @override
  TimelineBucket income(num? income) => call(income: income);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `TimelineBucket(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// TimelineBucket(...).copyWith(id: 12, name: "My name")
  /// ```
  TimelineBucket call({
    Object? from = const $CopyWithPlaceholder(),
    Object? to = const $CopyWithPlaceholder(),
    Object? spent = const $CopyWithPlaceholder(),
    Object? income = const $CopyWithPlaceholder(),
  }) {
    return TimelineBucket(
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
      income: income == const $CopyWithPlaceholder()
          ? _value.income
          // ignore: cast_nullable_to_non_nullable
          : income as num?,
    );
  }
}

extension $TimelineBucketCopyWith on TimelineBucket {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfTimelineBucket.copyWith(...)` or `instanceOfTimelineBucket.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$TimelineBucketCWProxy get copyWith => _$TimelineBucketCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

TimelineBucket _$TimelineBucketFromJson(Map<String, dynamic> json) =>
    $checkedCreate('TimelineBucket', json, ($checkedConvert) {
      final val = TimelineBucket(
        from: $checkedConvert(
          'from',
          (v) => v == null ? null : DateTime.parse(v as String),
        ),
        to: $checkedConvert(
          'to',
          (v) => v == null ? null : DateTime.parse(v as String),
        ),
        spent: $checkedConvert('spent', (v) => v as num?),
        income: $checkedConvert('income', (v) => v as num?),
      );
      return val;
    });

Map<String, dynamic> _$TimelineBucketToJson(TimelineBucket instance) =>
    <String, dynamic>{
      'from': ?instance.from?.toIso8601String(),
      'to': ?instance.to?.toIso8601String(),
      'spent': ?instance.spent,
      'income': ?instance.income,
    };
