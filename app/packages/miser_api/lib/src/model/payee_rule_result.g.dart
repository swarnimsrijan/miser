// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'payee_rule_result.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$PayeeRuleResultCWProxy {
  PayeeRuleResult rule(PayeeRuleResponse? rule);

  PayeeRuleResult updatedTransactions(int? updatedTransactions);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `PayeeRuleResult(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// PayeeRuleResult(...).copyWith(id: 12, name: "My name")
  /// ```
  PayeeRuleResult call({PayeeRuleResponse? rule, int? updatedTransactions});
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfPayeeRuleResult.copyWith(...)` or call `instanceOfPayeeRuleResult.copyWith.fieldName(value)` for a single field.
class _$PayeeRuleResultCWProxyImpl implements _$PayeeRuleResultCWProxy {
  const _$PayeeRuleResultCWProxyImpl(this._value);

  final PayeeRuleResult _value;

  @override
  PayeeRuleResult rule(PayeeRuleResponse? rule) => call(rule: rule);

  @override
  PayeeRuleResult updatedTransactions(int? updatedTransactions) =>
      call(updatedTransactions: updatedTransactions);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `PayeeRuleResult(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// PayeeRuleResult(...).copyWith(id: 12, name: "My name")
  /// ```
  PayeeRuleResult call({
    Object? rule = const $CopyWithPlaceholder(),
    Object? updatedTransactions = const $CopyWithPlaceholder(),
  }) {
    return PayeeRuleResult(
      rule: rule == const $CopyWithPlaceholder()
          ? _value.rule
          // ignore: cast_nullable_to_non_nullable
          : rule as PayeeRuleResponse?,
      updatedTransactions: updatedTransactions == const $CopyWithPlaceholder()
          ? _value.updatedTransactions
          // ignore: cast_nullable_to_non_nullable
          : updatedTransactions as int?,
    );
  }
}

extension $PayeeRuleResultCopyWith on PayeeRuleResult {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfPayeeRuleResult.copyWith(...)` or `instanceOfPayeeRuleResult.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$PayeeRuleResultCWProxy get copyWith => _$PayeeRuleResultCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

PayeeRuleResult _$PayeeRuleResultFromJson(Map<String, dynamic> json) =>
    $checkedCreate('PayeeRuleResult', json, ($checkedConvert) {
      final val = PayeeRuleResult(
        rule: $checkedConvert(
          'rule',
          (v) => v == null
              ? null
              : PayeeRuleResponse.fromJson(v as Map<String, dynamic>),
        ),
        updatedTransactions: $checkedConvert(
          'updatedTransactions',
          (v) => (v as num?)?.toInt(),
        ),
      );
      return val;
    });

Map<String, dynamic> _$PayeeRuleResultToJson(PayeeRuleResult instance) =>
    <String, dynamic>{
      'rule': ?instance.rule?.toJson(),
      'updatedTransactions': ?instance.updatedTransactions,
    };
