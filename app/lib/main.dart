import 'dart:async';

import 'package:flutter/foundation.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_web_plugins/url_strategy.dart';
import 'package:material_ui/material_ui.dart';
import 'package:package_info_plus/package_info_plus.dart';

import 'app.dart';
import 'core/auth/auth_providers.dart';
import 'core/errors/error_reporting.dart';
import 'core/version/version_providers.dart';

Future<void> main() async {
  WidgetsFlutterBinding.ensureInitialized();
  // Mobile builds report their version (X-App-Version) so the server can
  // require an update; web is always the latest build.
  String? version;
  if (!kIsWeb) {
    final info = await PackageInfo.fromPlatform();
    version = '${info.version}+${info.buildNumber}';
  }
  // Path URLs (/transactions, not /#/transactions) so the OIDC redirect URI
  // http://localhost:5000/auth/callback maps onto a real path.
  usePathUrlStrategy();

  final container = ProviderContainer(
    // Errors are shown with a Retry button; don't silently re-hit the API.
    retry: (_, _) => null,
    overrides: [appVersionProvider.overrideWithValue(version)],
  );
  // Restore the session (or finish a web redirect) while the splash shows.
  unawaited(container.read(authServiceProvider).init());

  await runWithErrorReporting(
    () => runApp(UncontrolledProviderScope(container: container, child: const MiserApp())),
    release: version == null ? null : 'miser-app@$version',
  );
}
