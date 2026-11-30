import 'package:dio/dio.dart';
import 'package:flutter/foundation.dart';
import 'package:miser_api/miser_api.dart';

/// Compares dotted numeric versions ("1.4.2", "1.4.2+17"); missing parts are 0.
/// Returns null when either side isn't a version.
int? compareVersions(String a, String b) {
  List<int>? parse(String v) {
    final match = RegExp(r'^\d{1,6}(\.\d{1,6}){0,3}').firstMatch(v.trim());
    return match?.group(0)!.split('.').map(int.parse).toList();
  }

  final x = parse(a), y = parse(b);
  if (x == null || y == null) return null;
  for (var i = 0; i < (x.length > y.length ? x.length : y.length); i++) {
    final c = (i < x.length ? x[i] : 0).compareTo(i < y.length ? y[i] : 0);
    if (c != 0) return c;
  }
  return 0;
}

@immutable
class UpdateRequirement {
  const UpdateRequirement({required this.minimumVersion, this.storeUrl});

  final String minimumVersion;

  /// Store page for this platform, if the server knows it.
  final String? storeUrl;
}

/// Holds whether this build is too old to talk to the server. Set from the
/// startup config check or from any 426 response; the router then shows the
/// blocking update screen. Never set on web (always the latest build).
class VersionGate {
  VersionGate({required this.currentVersion, required this.platform});

  /// This app's version, or null on web.
  final String? currentVersion;

  /// 'android', 'ios' or 'web' – picks the store link.
  final String platform;

  final ValueNotifier<UpdateRequirement?> required = ValueNotifier(null);

  void requireUpdate(String minimumVersion, {StoreLinks? links}) {
    if (currentVersion == null) return;
    required.value = UpdateRequirement(
      minimumVersion: minimumVersion,
      storeUrl: switch (platform) {
        'android' => links?.android,
        'ios' => links?.ios,
        _ => null,
      },
    );
  }

  /// Fetches the public client config and blocks the app if it's outdated.
  /// Network errors are ignored: the server will answer 426 later if needed.
  Future<void> check(ClientConfigControllerApi api) async {
    final current = currentVersion;
    if (current == null) return;
    try {
      final config = (await api.config()).data;
      final minimum = config?.minSupportedVersion;
      if (minimum == null) return;
      final cmp = compareVersions(current, minimum);
      if (cmp != null && cmp < 0) requireUpdate(minimum, links: config?.storeUrls);
    } catch (_) {
      // Offline or server down: don't block the app on a failed check.
    }
  }
}

/// Sends `X-App-Version` from mobile builds and turns a 426 response into the
/// blocking update screen.
class VersionInterceptor extends Interceptor {
  VersionInterceptor(this._gate);

  final VersionGate _gate;

  @override
  void onRequest(RequestOptions options, RequestInterceptorHandler handler) {
    final version = _gate.currentVersion;
    if (version != null) options.headers['X-App-Version'] = version;
    handler.next(options);
  }

  @override
  void onError(DioException err, ErrorInterceptorHandler handler) {
    final response = err.response;
    if (response?.statusCode == 426) {
      final data = response?.data;
      final minimum = data is Map && data['minSupportedVersion'] is String
          ? data['minSupportedVersion'] as String
          : _gate.currentVersion ?? '';
      _gate.requireUpdate(minimum);
    }
    handler.next(err);
  }
}
