//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'update_account_request.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class UpdateAccountRequest {
  /// Returns a new [UpdateAccountRequest] instance.
  UpdateAccountRequest({

    required  this.bankId,

     this.nickname,

     this.accountNumberMasked,

    required  this.accountType,

    required  this.currency,

     this.status,
  });

  @JsonKey(
    
    name: r'bankId',
    required: true,
    includeIfNull: false,
  )


  final int bankId;



  @JsonKey(
    
    name: r'nickname',
    required: false,
    includeIfNull: false,
  )


  final String? nickname;



  @JsonKey(
    
    name: r'accountNumberMasked',
    required: false,
    includeIfNull: false,
  )


  final String? accountNumberMasked;



  @JsonKey(
    
    name: r'accountType',
    required: true,
    includeIfNull: false,
  )


  final UpdateAccountRequestAccountTypeEnum accountType;



  @JsonKey(
    
    name: r'currency',
    required: true,
    includeIfNull: false,
  )


  final String currency;



  @JsonKey(
    
    name: r'status',
    required: false,
    includeIfNull: false,
  )


  final String? status;





    @override
    bool operator ==(Object other) => identical(this, other) || other is UpdateAccountRequest &&
      other.bankId == bankId &&
      other.nickname == nickname &&
      other.accountNumberMasked == accountNumberMasked &&
      other.accountType == accountType &&
      other.currency == currency &&
      other.status == status;

    @override
    int get hashCode =>
        bankId.hashCode +
        nickname.hashCode +
        accountNumberMasked.hashCode +
        accountType.hashCode +
        currency.hashCode +
        status.hashCode;

  factory UpdateAccountRequest.fromJson(Map<String, dynamic> json) => _$UpdateAccountRequestFromJson(json);

  Map<String, dynamic> toJson() => _$UpdateAccountRequestToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

enum UpdateAccountRequestAccountTypeEnum {
@JsonValue(r'SAVINGS')
SAVINGS(r'SAVINGS'),
@JsonValue(r'CURRENT')
CURRENT(r'CURRENT'),
@JsonValue(r'SALARY')
SALARY(r'SALARY'),
@JsonValue(r'FD')
FD(r'FD'),
@JsonValue(r'RD')
RD(r'RD'),
@JsonValue(r'WALLET')
WALLET(r'WALLET');

const UpdateAccountRequestAccountTypeEnum(this.value);

final String value;

@override
String toString() => value;
}


