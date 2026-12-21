// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'payee_rule_preview.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$PayeeRulePreviewCWProxy {
  PayeeRulePreview pattern(String? pattern);

  PayeeRulePreview matchingTransactions(int? matchingTransactions);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `PayeeRulePreview(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// PayeeRulePreview(...).copyWith(id: 12, name: "My name")
  /// ```
  PayeeRulePreview call({String? pattern, int? matchingTransactions});
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfPayeeRulePreview.copyWith(...)` or call `instanceOfPayeeRulePreview.copyWith.fieldName(value)` for a single field.
class _$PayeeRulePreviewCWProxyImpl implements _$PayeeRulePreviewCWProxy {
  const _$PayeeRulePreviewCWProxyImpl(this._value);

  final PayeeRulePreview _value;

  @override
  PayeeRulePreview pattern(String? pattern) => call(pattern: pattern);

  @override
  PayeeRulePreview matchingTransactions(int? matchingTransactions) =>
      call(matchingTransactions: matchingTransactions);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `PayeeRulePreview(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// PayeeRulePreview(...).copyWith(id: 12, name: "My name")
  /// ```
  PayeeRulePreview call({
    Object? pattern = const $CopyWithPlaceholder(),
    Object? matchingTransactions = const $CopyWithPlaceholder(),
  }) {
    return PayeeRulePreview(
      pattern: pattern == const $CopyWithPlaceholder()
          ? _value.pattern
          // ignore: cast_nullable_to_non_nullable
          : pattern as String?,
      matchingTransactions: matchingTransactions == const $CopyWithPlaceholder()
          ? _value.matchingTransactions
          // ignore: cast_nullable_to_non_nullable
          : matchingTransactions as int?,
    );
  }
}

extension $PayeeRulePreviewCopyWith on PayeeRulePreview {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfPayeeRulePreview.copyWith(...)` or `instanceOfPayeeRulePreview.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$PayeeRulePreviewCWProxy get copyWith => _$PayeeRulePreviewCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

PayeeRulePreview _$PayeeRulePreviewFromJson(Map<String, dynamic> json) =>
    $checkedCreate('PayeeRulePreview', json, ($checkedConvert) {
      final val = PayeeRulePreview(
        pattern: $checkedConvert('pattern', (v) => v as String?),
        matchingTransactions: $checkedConvert(
          'matchingTransactions',
          (v) => (v as num?)?.toInt(),
        ),
      );
      return val;
    });

Map<String, dynamic> _$PayeeRulePreviewToJson(PayeeRulePreview instance) =>
    <String, dynamic>{
      'pattern': ?instance.pattern,
      'matchingTransactions': ?instance.matchingTransactions,
    };
