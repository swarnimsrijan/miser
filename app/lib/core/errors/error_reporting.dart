import 'dart:async';

import 'package:sentry_flutter/sentry_flutter.dart';

/// DSN of the self-hosted GlitchTip project (Sentry protocol). Empty = off.
const sentryDsn = String.fromEnvironment('SENTRY_DSN');
const sentryEnvironment = String.fromEnvironment('SENTRY_ENVIRONMENT', defaultValue: 'production');

const _sensitiveHeaders = {'authorization', 'cookie', 'set-cookie', 'proxy-authorization'};

/// Removes anything that could identify the user or carry secrets before an
/// event leaves the device: auth headers, cookies, bodies, query strings,
/// user info, and HTTP breadcrumb URLs' query parts.
SentryEvent? scrubEvent(SentryEvent event, Hint hint) {
  final request = event.request;
  final scrubbedRequest = request == null
      ? null
      : SentryRequest(
          url: request.url,
          method: request.method,
          headers: {
            for (final e in request.headers.entries)
              if (!_sensitiveHeaders.contains(e.key.toLowerCase())) e.key: e.value,
          },
        );
  event.request = scrubbedRequest;
  event.user = null;
  event.serverName = null;
  return event;
}

Breadcrumb? scrubBreadcrumb(Breadcrumb? crumb, Hint hint) {
  if (crumb == null) return null;
  final url = crumb.data?['url'];
  if (url is String && url.contains('?')) {
    crumb.data = {...?crumb.data, 'url': url.substring(0, url.indexOf('?'))};
  }
  return crumb;
}

void configureSentry(SentryFlutterOptions options, {String? release}) {
  options
    ..dsn = sentryDsn
    ..environment = sentryEnvironment
    ..release = release
    ..sendDefaultPii = false
    ..tracesSampleRate = 0
    ..attachScreenshot = false
    ..attachViewHierarchy = false
    ..beforeSend = scrubEvent
    ..beforeBreadcrumb = scrubBreadcrumb;
}

/// Runs the app with crash reporting when a DSN was given at build time
/// (`--dart-define=SENTRY_DSN=...`); otherwise runs it unchanged.
Future<void> runWithErrorReporting(FutureOr<void> Function() appRunner, {String? release}) async {
  if (sentryDsn.isEmpty) {
    await appRunner();
    return;
  }
  await SentryFlutter.init((o) => configureSentry(o, release: release), appRunner: appRunner);
}
