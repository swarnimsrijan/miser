// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'spending_breakdown.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$SpendingBreakdownCWProxy {
  SpendingBreakdown from(DateTime? from);

  SpendingBreakdown to(DateTime? to);

  SpendingBreakdown totalSpent(num? totalSpent);

  SpendingBreakdown sources(List<SpendSource>? sources);

  SpendingBreakdown methods(List<MethodSpend>? methods);

  SpendingBreakdown upi(List<UpiSourceSpend>? upi);

  SpendingBreakdown categories(List<CategoryBreakdown>? categories);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `SpendingBreakdown(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// SpendingBreakdown(...).copyWith(id: 12, name: "My name")
  /// ```
  SpendingBreakdown call({
    DateTime? from,
    DateTime? to,
    num? totalSpent,
    List<SpendSource>? sources,
    List<MethodSpend>? methods,
    List<UpiSourceSpend>? upi,
    List<CategoryBreakdown>? categories,
  });
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfSpendingBreakdown.copyWith(...)` or call `instanceOfSpendingBreakdown.copyWith.fieldName(value)` for a single field.
class _$SpendingBreakdownCWProxyImpl implements _$SpendingBreakdownCWProxy {
  const _$SpendingBreakdownCWProxyImpl(this._value);

  final SpendingBreakdown _value;

  @override
  SpendingBreakdown from(DateTime? from) => call(from: from);

  @override
  SpendingBreakdown to(DateTime? to) => call(to: to);

  @override
  SpendingBreakdown totalSpent(num? totalSpent) => call(totalSpent: totalSpent);

  @override
  SpendingBreakdown sources(List<SpendSource>? sources) =>
      call(sources: sources);

  @override
  SpendingBreakdown methods(List<MethodSpend>? methods) =>
      call(methods: methods);

  @override
  SpendingBreakdown upi(List<UpiSourceSpend>? upi) => call(upi: upi);

  @override
  SpendingBreakdown categories(List<CategoryBreakdown>? categories) =>
      call(categories: categories);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `SpendingBreakdown(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// SpendingBreakdown(...).copyWith(id: 12, name: "My name")
  /// ```
  SpendingBreakdown call({
    Object? from = const $CopyWithPlaceholder(),
    Object? to = const $CopyWithPlaceholder(),
    Object? totalSpent = const $CopyWithPlaceholder(),
    Object? sources = const $CopyWithPlaceholder(),
    Object? methods = const $CopyWithPlaceholder(),
    Object? upi = const $CopyWithPlaceholder(),
    Object? categories = const $CopyWithPlaceholder(),
  }) {
    return SpendingBreakdown(
      from: from == const $CopyWithPlaceholder()
          ? _value.from
          // ignore: cast_nullable_to_non_nullable
          : from as DateTime?,
      to: to == const $CopyWithPlaceholder()
          ? _value.to
          // ignore: cast_nullable_to_non_nullable
          : to as DateTime?,
      totalSpent: totalSpent == const $CopyWithPlaceholder()
          ? _value.totalSpent
          // ignore: cast_nullable_to_non_nullable
          : totalSpent as num?,
      sources: sources == const $CopyWithPlaceholder()
          ? _value.sources
          // ignore: cast_nullable_to_non_nullable
          : sources as List<SpendSource>?,
      methods: methods == const $CopyWithPlaceholder()
          ? _value.methods
          // ignore: cast_nullable_to_non_nullable
          : methods as List<MethodSpend>?,
      upi: upi == const $CopyWithPlaceholder()
          ? _value.upi
          // ignore: cast_nullable_to_non_nullable
          : upi as List<UpiSourceSpend>?,
      categories: categories == const $CopyWithPlaceholder()
          ? _value.categories
          // ignore: cast_nullable_to_non_nullable
          : categories as List<CategoryBreakdown>?,
    );
  }
}

extension $SpendingBreakdownCopyWith on SpendingBreakdown {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfSpendingBreakdown.copyWith(...)` or `instanceOfSpendingBreakdown.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$SpendingBreakdownCWProxy get copyWith =>
      _$SpendingBreakdownCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

SpendingBreakdown _$SpendingBreakdownFromJson(Map<String, dynamic> json) =>
    $checkedCreate('SpendingBreakdown', json, ($checkedConvert) {
      final val = SpendingBreakdown(
        from: $checkedConvert(
          'from',
          (v) => v == null ? null : DateTime.parse(v as String),
        ),
        to: $checkedConvert(
          'to',
          (v) => v == null ? null : DateTime.parse(v as String),
        ),
        totalSpent: $checkedConvert('totalSpent', (v) => v as num?),
        sources: $checkedConvert(
          'sources',
          (v) => (v as List<dynamic>?)
              ?.map((e) => SpendSource.fromJson(e as Map<String, dynamic>))
              .toList(),
        ),
        methods: $checkedConvert(
          'methods',
          (v) => (v as List<dynamic>?)
              ?.map((e) => MethodSpend.fromJson(e as Map<String, dynamic>))
              .toList(),
        ),
        upi: $checkedConvert(
          'upi',
          (v) => (v as List<dynamic>?)
              ?.map((e) => UpiSourceSpend.fromJson(e as Map<String, dynamic>))
              .toList(),
        ),
        categories: $checkedConvert(
          'categories',
          (v) => (v as List<dynamic>?)
              ?.map(
                (e) => CategoryBreakdown.fromJson(e as Map<String, dynamic>),
              )
              .toList(),
        ),
      );
      return val;
    });

Map<String, dynamic> _$SpendingBreakdownToJson(SpendingBreakdown instance) =>
    <String, dynamic>{
      'from': ?instance.from?.toIso8601String(),
      'to': ?instance.to?.toIso8601String(),
      'totalSpent': ?instance.totalSpent,
      'sources': ?instance.sources?.map((e) => e.toJson()).toList(),
      'methods': ?instance.methods?.map((e) => e.toJson()).toList(),
      'upi': ?instance.upi?.map((e) => e.toJson()).toList(),
      'categories': ?instance.categories?.map((e) => e.toJson()).toList(),
    };
