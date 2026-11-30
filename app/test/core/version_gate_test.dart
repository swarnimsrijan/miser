import 'package:dio/dio.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:miser_api/miser_api.dart';
import 'package:miser_app/core/router/app_router.dart';
import 'package:miser_app/core/version/version_gate.dart';

import '../helpers/fakes.dart';

void main() {
  test('compareVersions', () {
    expect(compareVersions('1.10.0', '1.9.9'), 1);
    expect(compareVersions('1.2', '1.2.0'), 0);
    expect(compareVersions('1.2.0+7', '1.3.0'), -1);
    expect(compareVersions('latest', '1.0.0'), isNull);
  });

  group('VersionGate.check', () {
    ClientConfigControllerApi api(Object? body) =>
        MiserApi(dio: fakeDio(FakeAdapter((_) => body)), interceptors: const []).getClientConfigControllerApi();
    const config = {
      'minSupportedVersion': '1.3.0',
      'latestVersion': '1.4.0',
      'storeUrls': {'android': 'https://play.example/miser', 'ios': 'https://apps.example/miser'},
    };

    test('blocks builds below the minimum with the platform store link', () async {
      final gate = VersionGate(currentVersion: '1.2.9+4', platform: 'ios');
      await gate.check(api(config));
      expect(gate.required.value?.minimumVersion, '1.3.0');
      expect(gate.required.value?.storeUrl, 'https://apps.example/miser');
    });

    test('lets current builds through', () async {
      final gate = VersionGate(currentVersion: '1.3.0+1', platform: 'android');
      await gate.check(api(config));
      expect(gate.required.value, isNull);
    });

    test('never blocks web or on network failure', () async {
      final web = VersionGate(currentVersion: null, platform: 'web');
      await web.check(api(config));
      expect(web.required.value, isNull);

      final offline = VersionGate(currentVersion: '0.0.1', platform: 'android');
      await offline.check(api(const FakeResponse(503)));
      expect(offline.required.value, isNull);
    });
  });

  group('VersionInterceptor', () {
    test('sends X-App-Version and turns 426 into the update requirement', () async {
      final gate = VersionGate(currentVersion: '1.0.0+1', platform: 'android');
      final adapter = FakeAdapter((_) => const FakeResponse(426, {
            'status': 426,
            'code': 'UPGRADE_REQUIRED',
            'minSupportedVersion': '1.5.0',
          }));
      final dio = fakeDio(adapter)..interceptors.add(VersionInterceptor(gate));

      await expectLater(dio.get<Object?>('/api/me'), throwsA(isA<DioException>()));
      expect(adapter.requests.single.options.headers['X-App-Version'], '1.0.0+1');
      expect(gate.required.value?.minimumVersion, '1.5.0');
    });

    test('web sends no version header', () async {
      final gate = VersionGate(currentVersion: null, platform: 'web');
      final adapter = FakeAdapter((_) => const {'ok': true});
      final dio = fakeDio(adapter)..interceptors.add(VersionInterceptor(gate));
      await dio.get<Object?>('/api/me');
      expect(adapter.requests.single.options.headers.containsKey('X-App-Version'), isFalse);
    });
  });

  test('appRedirect locks outdated builds to the update screen', () {
    String? auth() => '/sign-in';
    expect(appRedirect(updateRequired: true, auth: auth, location: Uri.parse('/budgets')), updateRequiredPath);
    expect(appRedirect(updateRequired: true, auth: auth, location: Uri.parse(updateRequiredPath)), isNull);
    expect(appRedirect(updateRequired: false, auth: auth, location: Uri.parse(updateRequiredPath)), '/');
    expect(appRedirect(updateRequired: false, auth: auth, location: Uri.parse('/budgets')), '/sign-in');
  });
}
