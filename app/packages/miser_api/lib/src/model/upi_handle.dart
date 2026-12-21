//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'upi_handle.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class UpiHandle {
  /// Returns a new [UpiHandle] instance.
  UpiHandle({

     this.id,

     this.handle,

     this.app,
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





    @override
    bool operator ==(Object other) => identical(this, other) || other is UpiHandle &&
      other.id == id &&
      other.handle == handle &&
      other.app == app;

    @override
    int get hashCode =>
        id.hashCode +
        handle.hashCode +
        app.hashCode;

  factory UpiHandle.fromJson(Map<String, dynamic> json) => _$UpiHandleFromJson(json);

  Map<String, dynamic> toJson() => _$UpiHandleToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

