// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'method_spend.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$MethodSpendCWProxy {
  MethodSpend method(String? method);

  MethodSpend spent(num? spent);

  MethodSpend transactionCount(int? transactionCount);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `MethodSpend(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// MethodSpend(...).copyWith(id: 12, name: "My name")
  /// ```
  MethodSpend call({String? method, num? spent, int? transactionCount});
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfMethodSpend.copyWith(...)` or call `instanceOfMethodSpend.copyWith.fieldName(value)` for a single field.
class _$MethodSpendCWProxyImpl implements _$MethodSpendCWProxy {
  const _$MethodSpendCWProxyImpl(this._value);

  final MethodSpend _value;

  @override
  MethodSpend method(String? method) => call(method: method);

  @override
  MethodSpend spent(num? spent) => call(spent: spent);

  @override
  MethodSpend transactionCount(int? transactionCount) =>
      call(transactionCount: transactionCount);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `MethodSpend(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// MethodSpend(...).copyWith(id: 12, name: "My name")
  /// ```
  MethodSpend call({
    Object? method = const $CopyWithPlaceholder(),
    Object? spent = const $CopyWithPlaceholder(),
    Object? transactionCount = const $CopyWithPlaceholder(),
  }) {
    return MethodSpend(
      method: method == const $CopyWithPlaceholder()
          ? _value.method
          // ignore: cast_nullable_to_non_nullable
          : method as String?,
      spent: spent == const $CopyWithPlaceholder()
          ? _value.spent
          // ignore: cast_nullable_to_non_nullable
          : spent as num?,
      transactionCount: transactionCount == const $CopyWithPlaceholder()
          ? _value.transactionCount
          // ignore: cast_nullable_to_non_nullable
          : transactionCount as int?,
    );
  }
}

extension $MethodSpendCopyWith on MethodSpend {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfMethodSpend.copyWith(...)` or `instanceOfMethodSpend.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$MethodSpendCWProxy get copyWith => _$MethodSpendCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

MethodSpend _$MethodSpendFromJson(Map<String, dynamic> json) =>
    $checkedCreate('MethodSpend', json, ($checkedConvert) {
      final val = MethodSpend(
        method: $checkedConvert('method', (v) => v as String?),
        spent: $checkedConvert('spent', (v) => v as num?),
        transactionCount: $checkedConvert(
          'transactionCount',
          (v) => (v as num?)?.toInt(),
        ),
      );
      return val;
    });

Map<String, dynamic> _$MethodSpendToJson(MethodSpend instance) =>
    <String, dynamic>{
      'method': ?instance.method,
      'spent': ?instance.spent,
      'transactionCount': ?instance.transactionCount,
    };
