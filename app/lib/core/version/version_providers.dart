import 'package:flutter/foundation.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import 'version_gate.dart';

/// This build's version ("1.0.0+1"), read in main() via package_info_plus.
/// Null on web, where the app is always served at its latest version.
final appVersionProvider = Provider<String?>((_) => null);

final versionGateProvider = Provider<VersionGate>((ref) {
  final platform = kIsWeb
      ? 'web'
      : switch (defaultTargetPlatform) {
          TargetPlatform.android => 'android',
          TargetPlatform.iOS => 'ios',
          _ => 'other',
        };
  return VersionGate(currentVersion: kIsWeb ? null : ref.watch(appVersionProvider), platform: platform);
});
