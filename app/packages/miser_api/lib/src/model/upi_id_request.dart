//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'upi_id_request.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class UpiIdRequest {
  /// Returns a new [UpiIdRequest] instance.
  UpiIdRequest({

    required  this.handle,

     this.app,

     this.accountId,

     this.creditCardId,
  });

  @JsonKey(
    
    name: r'handle',
    required: true,
    includeIfNull: false,
  )


  final String handle;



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





    @override
    bool operator ==(Object other) => identical(this, other) || other is UpiIdRequest &&
      other.handle == handle &&
      other.app == app &&
      other.accountId == accountId &&
      other.creditCardId == creditCardId;

    @override
    int get hashCode =>
        handle.hashCode +
        app.hashCode +
        accountId.hashCode +
        creditCardId.hashCode;

  factory UpiIdRequest.fromJson(Map<String, dynamic> json) => _$UpiIdRequestFromJson(json);

  Map<String, dynamic> toJson() => _$UpiIdRequestToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

