//
// AUTO-GENERATED FILE, DO NOT MODIFY!
//

// ignore_for_file: unused_element
import 'package:miser_api/src/model/store_links.dart';
import 'package:copy_with_extension/copy_with_extension.dart';
import 'package:json_annotation/json_annotation.dart';

part 'client_config.g.dart';


@CopyWith()
@JsonSerializable(
  checked: true,
  createToJson: true,
  disallowUnrecognizedKeys: false,
  explicitToJson: true,
)
class ClientConfig {
  /// Returns a new [ClientConfig] instance.
  ClientConfig({

     this.minSupportedVersion,

     this.latestVersion,

     this.storeUrls,
  });

  @JsonKey(
    
    name: r'minSupportedVersion',
    required: false,
    includeIfNull: false,
  )


  final String? minSupportedVersion;



  @JsonKey(
    
    name: r'latestVersion',
    required: false,
    includeIfNull: false,
  )


  final String? latestVersion;



  @JsonKey(
    
    name: r'storeUrls',
    required: false,
    includeIfNull: false,
  )


  final StoreLinks? storeUrls;





    @override
    bool operator ==(Object other) => identical(this, other) || other is ClientConfig &&
      other.minSupportedVersion == minSupportedVersion &&
      other.latestVersion == latestVersion &&
      other.storeUrls == storeUrls;

    @override
    int get hashCode =>
        minSupportedVersion.hashCode +
        latestVersion.hashCode +
        storeUrls.hashCode;

  factory ClientConfig.fromJson(Map<String, dynamic> json) => _$ClientConfigFromJson(json);

  Map<String, dynamic> toJson() => _$ClientConfigToJson(this);

  @override
  String toString() {
    return toJson().toString();
  }

}

