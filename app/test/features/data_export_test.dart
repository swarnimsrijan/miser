import 'dart:typed_data';

import 'package:dio/dio.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:miser_api/miser_api.dart';
import 'package:miser_app/core/api/api_error.dart';
import 'package:miser_app/features/profile/data_export.dart';

/// Returns raw bytes (the shared FakeAdapter JSON-encodes bodies).
class _BytesAdapter implements HttpClientAdapter {
  _BytesAdapter(this.status, this.bytes, {this.disposition});

  final int status;
  final List<int> bytes;
  final String? disposition;
  final List<RequestOptions> requests = [];

  @override
  Future<ResponseBody> fetch(RequestOptions options, Stream<Uint8List>? requestStream, Future<void>? cancelFuture) async {
    requests.add(options);
    return ResponseBody.fromBytes(bytes, status, headers: {
      Headers.contentTypeHeader: [status == 200 ? 'application/zip' : Headers.jsonContentType],
      if (disposition != null) 'content-disposition': [disposition!],
    });
  }

  @override
  void close({bool force = false}) {}
}

DataExportControllerApi _api(_BytesAdapter adapter) => MiserApi(
      dio: Dio(BaseOptions(baseUrl: 'http://localhost:8080'))..httpClientAdapter = adapter,
      interceptors: const [],
    ).getDataExportControllerApi();

void main() {
  final zip = [0x50, 0x4b, 0x03, 0x04, 1, 2, 3]; // "PK.." + payload

  test('downloads the ZIP as bytes and saves it under the server file name', () async {
    final adapter = _BytesAdapter(200, zip, disposition: 'attachment; filename="miser-export-2026-11-30.zip"');
    String? savedName;
    Uint8List? savedBytes;

    final name = await exportData(
      api: _api(adapter),
      includeFiles: true,
      save: (n, b) async {
        savedName = n;
        savedBytes = b;
      },
    );

    expect(name, 'miser-export-2026-11-30.zip');
    expect(savedName, name);
    expect(savedBytes, zip, reason: 'binary must arrive unchanged');
    expect(adapter.requests.single.uri.path, '/api/me/export');
    expect(adapter.requests.single.uri.queryParameters['includeFiles'], 'true');
  });

  test('ignores unsafe server file names', () async {
    final adapter = _BytesAdapter(200, zip, disposition: 'attachment; filename="../../evil.sh"');
    final name = await exportData(
      api: _api(adapter),
      includeFiles: false,
      save: (_, _) async {},
      now: DateTime(2026, 12, 1),
    );
    expect(name, 'miser-export-2026-12-01.zip');
  });

  test('surfaces server errors and saves nothing', () async {
    final adapter = _BytesAdapter(500, '{"status":500,"message":"boom"}'.codeUnits);
    var saved = false;
    await expectLater(
      exportData(api: _api(adapter), includeFiles: false, save: (_, _) async => saved = true),
      throwsA(isA<ApiException>()),
    );
    expect(saved, isFalse);
  });
}
