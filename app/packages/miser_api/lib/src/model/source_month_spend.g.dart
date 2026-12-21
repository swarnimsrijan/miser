// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'source_month_spend.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$SourceMonthSpendCWProxy {
  SourceMonthSpend key(String? key);

  SourceMonthSpend spent(num? spent);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `SourceMonthSpend(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// SourceMonthSpend(...).copyWith(id: 12, name: "My name")
  /// ```
  SourceMonthSpend call({String? key, num? spent});
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfSourceMonthSpend.copyWith(...)` or call `instanceOfSourceMonthSpend.copyWith.fieldName(value)` for a single field.
class _$SourceMonthSpendCWProxyImpl implements _$SourceMonthSpendCWProxy {
  const _$SourceMonthSpendCWProxyImpl(this._value);

  final SourceMonthSpend _value;

  @override
  SourceMonthSpend key(String? key) => call(key: key);

  @override
  SourceMonthSpend spent(num? spent) => call(spent: spent);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `SourceMonthSpend(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// SourceMonthSpend(...).copyWith(id: 12, name: "My name")
  /// ```
  SourceMonthSpend call({
    Object? key = const $CopyWithPlaceholder(),
    Object? spent = const $CopyWithPlaceholder(),
  }) {
    return SourceMonthSpend(
      key: key == const $CopyWithPlaceholder()
          ? _value.key
          // ignore: cast_nullable_to_non_nullable
          : key as String?,
      spent: spent == const $CopyWithPlaceholder()
          ? _value.spent
          // ignore: cast_nullable_to_non_nullable
          : spent as num?,
    );
  }
}

extension $SourceMonthSpendCopyWith on SourceMonthSpend {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfSourceMonthSpend.copyWith(...)` or `instanceOfSourceMonthSpend.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$SourceMonthSpendCWProxy get copyWith => _$SourceMonthSpendCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

SourceMonthSpend _$SourceMonthSpendFromJson(Map<String, dynamic> json) =>
    $checkedCreate('SourceMonthSpend', json, ($checkedConvert) {
      final val = SourceMonthSpend(
        key: $checkedConvert('key', (v) => v as String?),
        spent: $checkedConvert('spent', (v) => v as num?),
      );
      return val;
    });

Map<String, dynamic> _$SourceMonthSpendToJson(SourceMonthSpend instance) =>
    <String, dynamic>{'key': ?instance.key, 'spent': ?instance.spent};
