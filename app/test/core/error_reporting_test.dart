import 'package:flutter_test/flutter_test.dart';
import 'package:miser_app/core/errors/error_reporting.dart';
import 'package:sentry_flutter/sentry_flutter.dart';

void main() {
  test('crash reporting is off unless a DSN is compiled in', () {
    expect(sentryDsn, isEmpty);
  });

  test('scrubEvent drops credentials, bodies, query strings and the user', () {
    final event = SentryEvent(
      request: SentryRequest(
        url: 'https://miser.example.com/api/statements/upload',
        method: 'POST',
        queryString: 'password=hunter2',
        data: 'password=hunter2',
        cookies: 's=1',
        headers: {'Authorization': 'Bearer eyJ.secret', 'Accept': 'application/json'},
      ),
      user: SentryUser(email: 'user@example.com', ipAddress: '203.0.113.9'),
      serverName: 'device',
    );

    final out = scrubEvent(event, Hint())!;
    expect(out.request?.headers, {'Accept': 'application/json'});
    expect(out.request?.queryString, isNull);
    expect(out.request?.data, isNull);
    expect(out.request?.cookies, isNull);
    expect(out.request?.url, 'https://miser.example.com/api/statements/upload');
    expect(out.user, isNull);
    expect(out.serverName, isNull);
  });

  test('breadcrumbs lose URL query strings', () {
    final crumb = Breadcrumb.http(url: Uri.parse('https://x.example/api/transactions?q=salary'), method: 'GET');
    expect(scrubBreadcrumb(crumb, Hint())!.data?['url'], 'https://x.example/api/transactions');
  });

  test('configureSentry keeps PII, tracing and screenshots off', () {
    final options = SentryFlutterOptions();
    configureSentry(options, release: 'miser-app@1.0.0+1');
    expect(options.sendDefaultPii, isFalse);
    expect(options.tracesSampleRate, 0);
    expect(options.attachScreenshot, isFalse);
    expect(options.release, 'miser-app@1.0.0+1');
  });
}
