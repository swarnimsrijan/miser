// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'change.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$ChangeCWProxy {
  Change amount(num? amount);

  Change percent(num? percent);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `Change(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// Change(...).copyWith(id: 12, name: "My name")
  /// ```
  Change call({num? amount, num? percent});
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfChange.copyWith(...)` or call `instanceOfChange.copyWith.fieldName(value)` for a single field.
class _$ChangeCWProxyImpl implements _$ChangeCWProxy {
  const _$ChangeCWProxyImpl(this._value);

  final Change _value;

  @override
  Change amount(num? amount) => call(amount: amount);

  @override
  Change percent(num? percent) => call(percent: percent);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `Change(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// Change(...).copyWith(id: 12, name: "My name")
  /// ```
  Change call({
    Object? amount = const $CopyWithPlaceholder(),
    Object? percent = const $CopyWithPlaceholder(),
  }) {
    return Change(
      amount: amount == const $CopyWithPlaceholder()
          ? _value.amount
          // ignore: cast_nullable_to_non_nullable
          : amount as num?,
      percent: percent == const $CopyWithPlaceholder()
          ? _value.percent
          // ignore: cast_nullable_to_non_nullable
          : percent as num?,
    );
  }
}

extension $ChangeCopyWith on Change {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfChange.copyWith(...)` or `instanceOfChange.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$ChangeCWProxy get copyWith => _$ChangeCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

Change _$ChangeFromJson(Map<String, dynamic> json) =>
    $checkedCreate('Change', json, ($checkedConvert) {
      final val = Change(
        amount: $checkedConvert('amount', (v) => v as num?),
        percent: $checkedConvert('percent', (v) => v as num?),
      );
      return val;
    });

Map<String, dynamic> _$ChangeToJson(Change instance) => <String, dynamic>{
  'amount': ?instance.amount,
  'percent': ?instance.percent,
};
