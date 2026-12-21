//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'upi_id_response.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class UpiIdResponse {
  /// Returns a new [UpiIdResponse] instance.
  UpiIdResponse({

     this.id,

     this.handle,

     this.app,

     this.accountId,

     this.creditCardId,

     this.sourceKey,

     this.createdAt,
  });

  @JsonKey(
    
    name: r'id',
    required: false,
    includeIfNull: false,
  )


  final int? id;



  @JsonKey(
    
    name: r'handle',
    required: false,
    includeIfNull: false,
  )


  final String? handle;



  @JsonKey(
    
    name: r'app',
    required: false,
    includeIfNull: false,
  )


  final String? app;



  @JsonKey(
    
    name: r'accountId',
    required: false,
    includeIfNull: false,
  )


  final int? accountId;



  @JsonKey(
    
    name: r'creditCardId',
    required: false,
    includeIfNull: false,
  )


  final int? creditCardId;



  @JsonKey(
    
    name: r'sourceKey',
    required: false,
    includeIfNull: false,
  )


  final String? sourceKey;



  @JsonKey(
    
    name: r'createdAt',
    required: false,
    includeIfNull: false,
  )


  final DateTime? createdAt;





    @override
    bool operator ==(Object other) => identical(this, other) || other is UpiIdResponse &&
      other.id == id &&
      other.handle == handle &&
      other.app == app &&
      other.accountId == accountId &&
      other.creditCardId == creditCardId &&
      other.sourceKey == sourceKey &&
      other.createdAt == createdAt;

    @override
    int get hashCode =>
        id.hashCode +
        handle.hashCode +
        app.hashCode +
        accountId.hashCode +
        creditCardId.hashCode +
        sourceKey.hashCode +
        createdAt.hashCode;

  factory UpiIdResponse.fromJson(Map<String, dynamic> json) => _$UpiIdResponseFromJson(json);

  Map<String, dynamic> toJson() => _$UpiIdResponseToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

