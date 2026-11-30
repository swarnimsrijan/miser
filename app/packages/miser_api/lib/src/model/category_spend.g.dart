// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'category_spend.dart';

// **************************************************************************
// CopyWithGenerator
// **************************************************************************

abstract class _$CategorySpendCWProxy {
  CategorySpend category(String? category);

  CategorySpend totalSpent(num? totalSpent);

  CategorySpend transactionCount(int? transactionCount);

  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `CategorySpend(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// CategorySpend(...).copyWith(id: 12, name: "My name")
  /// ```
  CategorySpend call({
    String? category,
    num? totalSpent,
    int? transactionCount,
  });
}

/// Callable proxy for `copyWith` functionality.
/// Use as `instanceOfCategorySpend.copyWith(...)` or call `instanceOfCategorySpend.copyWith.fieldName(value)` for a single field.
class _$CategorySpendCWProxyImpl implements _$CategorySpendCWProxy {
  const _$CategorySpendCWProxyImpl(this._value);

  final CategorySpend _value;

  @override
  CategorySpend category(String? category) => call(category: category);

  @override
  CategorySpend totalSpent(num? totalSpent) => call(totalSpent: totalSpent);

  @override
  CategorySpend transactionCount(int? transactionCount) =>
      call(transactionCount: transactionCount);

  @override
  /// Creates a new instance with the provided field values.
  /// Passing `null` to a nullable field nullifies it, while `null` for a non-nullable field is ignored. To update a single field use `CategorySpend(...).copyWith.fieldName(value)`.
  ///
  /// Example:
  /// ```dart
  /// CategorySpend(...).copyWith(id: 12, name: "My name")
  /// ```
  CategorySpend call({
    Object? category = const $CopyWithPlaceholder(),
    Object? totalSpent = const $CopyWithPlaceholder(),
    Object? transactionCount = const $CopyWithPlaceholder(),
  }) {
    return CategorySpend(
      category: category == const $CopyWithPlaceholder()
          ? _value.category
          // ignore: cast_nullable_to_non_nullable
          : category as String?,
      totalSpent: totalSpent == const $CopyWithPlaceholder()
          ? _value.totalSpent
          // ignore: cast_nullable_to_non_nullable
          : totalSpent as num?,
      transactionCount: transactionCount == const $CopyWithPlaceholder()
          ? _value.transactionCount
          // ignore: cast_nullable_to_non_nullable
          : transactionCount as int?,
    );
  }
}

extension $CategorySpendCopyWith on CategorySpend {
  /// Returns a callable class used to build a new instance with modified fields.
  /// Example: `instanceOfCategorySpend.copyWith(...)` or `instanceOfCategorySpend.copyWith.fieldName(...)`.
  // ignore: library_private_types_in_public_api
  _$CategorySpendCWProxy get copyWith => _$CategorySpendCWProxyImpl(this);
}

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

CategorySpend _$CategorySpendFromJson(Map<String, dynamic> json) =>
    $checkedCreate('CategorySpend', json, ($checkedConvert) {
      final val = CategorySpend(
        category: $checkedConvert('category', (v) => v as String?),
        totalSpent: $checkedConvert('totalSpent', (v) => v as num?),
        transactionCount: $checkedConvert(
          'transactionCount',
          (v) => (v as num?)?.toInt(),
        ),
      );
      return val;
    });

Map<String, dynamic> _$CategorySpendToJson(CategorySpend instance) =>
    <String, dynamic>{
      'category': ?instance.category,
      'totalSpent': ?instance.totalSpent,
      'transactionCount': ?instance.transactionCount,
    };
