//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'spend_source.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class SpendSource {
  /// Returns a new [SpendSource] instance.
  SpendSource({

     this.key,

     this.type,

     this.kind,

     this.id,

     this.name,

     this.bank,

     this.masked,

     this.spent,

     this.received,

     this.transactionCount,
  });

  @JsonKey(
    
    name: r'key',
    required: false,
    includeIfNull: false,
  )


  final String? key;



  @JsonKey(
    
    name: r'type',
    required: false,
    includeIfNull: false,
  )


  final SpendSourceTypeEnum? type;



  @JsonKey(
    
    name: r'kind',
    required: false,
    includeIfNull: false,
  )


  final SpendSourceKindEnum? kind;



  @JsonKey(
    
    name: r'id',
    required: false,
    includeIfNull: false,
  )


  final int? id;



  @JsonKey(
    
    name: r'name',
    required: false,
    includeIfNull: false,
  )


  final String? name;



  @JsonKey(
    
    name: r'bank',
    required: false,
    includeIfNull: false,
  )


  final String? bank;



  @JsonKey(
    
    name: r'masked',
    required: false,
    includeIfNull: false,
  )


  final String? masked;



  @JsonKey(
    
    name: r'spent',
    required: false,
    includeIfNull: false,
  )


  final num? spent;



  @JsonKey(
    
    name: r'received',
    required: false,
    includeIfNull: false,
  )


  final num? received;



  @JsonKey(
    
    name: r'transactionCount',
    required: false,
    includeIfNull: false,
  )


  final int? transactionCount;





    @override
    bool operator ==(Object other) => identical(this, other) || other is SpendSource &&
      other.key == key &&
      other.type == type &&
      other.kind == kind &&
      other.id == id &&
      other.name == name &&
      other.bank == bank &&
      other.masked == masked &&
      other.spent == spent &&
      other.received == received &&
      other.transactionCount == transactionCount;

    @override
    int get hashCode =>
        key.hashCode +
        type.hashCode +
        kind.hashCode +
        id.hashCode +
        name.hashCode +
        bank.hashCode +
        masked.hashCode +
        spent.hashCode +
        received.hashCode +
        transactionCount.hashCode;

  factory SpendSource.fromJson(Map<String, dynamic> json) => _$SpendSourceFromJson(json);

  Map<String, dynamic> toJson() => _$SpendSourceToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

enum SpendSourceTypeEnum {
@JsonValue(r'ACCOUNT')
ACCOUNT(r'ACCOUNT'),
@JsonValue(r'CARD')
CARD(r'CARD');

const SpendSourceTypeEnum(this.value);

final String value;

@override
String toString() => value;
}


enum SpendSourceKindEnum {
@JsonValue(r'BANK')
BANK(r'BANK'),
@JsonValue(r'WALLET')
WALLET(r'WALLET'),
@JsonValue(r'CARD')
CARD(r'CARD');

const SpendSourceKindEnum(this.value);

final String value;

@override
String toString() => value;
}


