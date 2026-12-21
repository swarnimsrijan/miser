// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'source_usage.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$SourceUsageCWProxy {
  SourceUsage statements(int? statements);

  SourceUsage transactions(int? transactions);

  SourceUsage upiIds(int? upiIds);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `SourceUsage(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// SourceUsage(...).copyWith(id: 12, name: "My name")
  /// ```
  SourceUsage call({int? statements, int? transactions, int? upiIds});
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfSourceUsage.copyWith(...)` or call `instanceOfSourceUsage.copyWith.fieldName(value)` for a single field.
class _$SourceUsageCWProxyImpl implements _$SourceUsageCWProxy {
  const _$SourceUsageCWProxyImpl(this._value);

  final SourceUsage _value;

  @override
  SourceUsage statements(int? statements) => call(statements: statements);

  @override
  SourceUsage transactions(int? transactions) =>
      call(transactions: transactions);

  @override
  SourceUsage upiIds(int? upiIds) => call(upiIds: upiIds);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `SourceUsage(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// SourceUsage(...).copyWith(id: 12, name: "My name")
  /// ```
  SourceUsage call({
    Object? statements = const $CopyWithPlaceholder(),
    Object? transactions = const $CopyWithPlaceholder(),
    Object? upiIds = const $CopyWithPlaceholder(),
  }) {
    return SourceUsage(
      statements: statements == const $CopyWithPlaceholder()
          ? _value.statements
          // ignore: cast_nullable_to_non_nullable
          : statements as int?,
      transactions: transactions == const $CopyWithPlaceholder()
          ? _value.transactions
          // ignore: cast_nullable_to_non_nullable
          : transactions as int?,
      upiIds: upiIds == const $CopyWithPlaceholder()
          ? _value.upiIds
          // ignore: cast_nullable_to_non_nullable
          : upiIds as int?,
    );
  }
}

extension $SourceUsageCopyWith on SourceUsage {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfSourceUsage.copyWith(...)` or `instanceOfSourceUsage.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$SourceUsageCWProxy get copyWith => _$SourceUsageCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

SourceUsage _$SourceUsageFromJson(Map<String, dynamic> json) =>
    $checkedCreate('SourceUsage', json, ($checkedConvert) {
      final val = SourceUsage(
        statements: $checkedConvert('statements', (v) => (v as num?)?.toInt()),
        transactions: $checkedConvert(
          'transactions',
          (v) => (v as num?)?.toInt(),
        ),
        upiIds: $checkedConvert('upiIds', (v) => (v as num?)?.toInt()),
      );
      return val;
    });

Map<String, dynamic> _$SourceUsageToJson(SourceUsage instance) =>
    <String, dynamic>{
      'statements': ?instance.statements,
      'transactions': ?instance.transactions,
      'upiIds': ?instance.upiIds,
    };
