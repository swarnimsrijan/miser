//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'store_links.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class StoreLinks {
  /// Returns a new [StoreLinks] instance.
  StoreLinks({

     this.android,

     this.ios,
  });

  @JsonKey(
    
    name: r'android',
    required: false,
    includeIfNull: false,
  )


  final String? android;



  @JsonKey(
    
    name: r'ios',
    required: false,
    includeIfNull: false,
  )


  final String? ios;





    @override
    bool operator ==(Object other) => identical(this, other) || other is StoreLinks &&
      other.android == android &&
      other.ios == ios;

    @override
    int get hashCode =>
        android.hashCode +
        ios.hashCode;

  factory StoreLinks.fromJson(Map<String, dynamic> json) => _$StoreLinksFromJson(json);

  Map<String, dynamic> toJson() => _$StoreLinksToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

