// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'networth.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$NetworthCWProxy {
  Networth bankBalances(num? bankBalances);

  Networth creditCardOutstanding(num? creditCardOutstanding);

  Networth networth(num? networth);

  Networth note(String? note);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `Networth(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// Networth(...).copyWith(id: 12, name: "My name")
  /// ```
  Networth call({
    num? bankBalances,
    num? creditCardOutstanding,
    num? networth,
    String? note,
  });
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfNetworth.copyWith(...)` or call `instanceOfNetworth.copyWith.fieldName(value)` for a single field.
class _$NetworthCWProxyImpl implements _$NetworthCWProxy {
  const _$NetworthCWProxyImpl(this._value);

  final Networth _value;

  @override
  Networth bankBalances(num? bankBalances) => call(bankBalances: bankBalances);

  @override
  Networth creditCardOutstanding(num? creditCardOutstanding) =>
      call(creditCardOutstanding: creditCardOutstanding);

  @override
  Networth networth(num? networth) => call(networth: networth);

  @override
  Networth note(String? note) => call(note: note);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `Networth(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// Networth(...).copyWith(id: 12, name: "My name")
  /// ```
  Networth call({
    Object? bankBalances = const $CopyWithPlaceholder(),
    Object? creditCardOutstanding = const $CopyWithPlaceholder(),
    Object? networth = const $CopyWithPlaceholder(),
    Object? note = const $CopyWithPlaceholder(),
  }) {
    return Networth(
      bankBalances: bankBalances == const $CopyWithPlaceholder()
          ? _value.bankBalances
          // ignore: cast_nullable_to_non_nullable
          : bankBalances as num?,
      creditCardOutstanding:
          creditCardOutstanding == const $CopyWithPlaceholder()
          ? _value.creditCardOutstanding
          // ignore: cast_nullable_to_non_nullable
          : creditCardOutstanding as num?,
      networth: networth == const $CopyWithPlaceholder()
          ? _value.networth
          // ignore: cast_nullable_to_non_nullable
          : networth as num?,
      note: note == const $CopyWithPlaceholder()
          ? _value.note
          // ignore: cast_nullable_to_non_nullable
          : note as String?,
    );
  }
}

extension $NetworthCopyWith on Networth {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfNetworth.copyWith(...)` or `instanceOfNetworth.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$NetworthCWProxy get copyWith => _$NetworthCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

Networth _$NetworthFromJson(Map<String, dynamic> json) =>
    $checkedCreate('Networth', json, ($checkedConvert) {
      final val = Networth(
        bankBalances: $checkedConvert('bankBalances', (v) => v as num?),
        creditCardOutstanding: $checkedConvert(
          'creditCardOutstanding',
          (v) => v as num?,
        ),
        networth: $checkedConvert('networth', (v) => v as num?),
        note: $checkedConvert('note', (v) => v as String?),
      );
      return val;
    });

Map<String, dynamic> _$NetworthToJson(Networth instance) => <String, dynamic>{
  'bankBalances': ?instance.bankBalances,
  'creditCardOutstanding': ?instance.creditCardOutstanding,
  'networth': ?instance.networth,
  'note': ?instance.note,
};
