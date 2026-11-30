import 'dart:typed_data';

import 'package:file_picker/file_picker.dart';
import 'package:miser_api/miser_api.dart';

import '../../core/api/api_error.dart';

typedef SaveBytes = Future<void> Function(String fileName, Uint8List bytes);

/// Saves through the platform: a browser download on web, the system "save
/// as" sheet on Android/iOS.
Future<void> saveWithFilePicker(String fileName, Uint8List bytes) async {
  await FilePicker.saveFile(fileName: fileName, bytes: bytes, mimeType: 'application/zip');
}

/// Downloads the user's data export (`GET /api/me/export`) and hands it to
/// [save]. Returns the file name used. Throws [ApiException] on failure.
Future<String> exportData({
  required DataExportControllerApi api,
  required bool includeFiles,
  SaveBytes save = saveWithFilePicker,
  DateTime? now,
}) async {
  final Uint8List bytes;
  String? serverName;
  try {
    final response = await api.download(includeFiles: includeFiles);
    bytes = response.data ?? Uint8List(0);
    serverName = _fileNameFrom(response.headers.value('content-disposition'));
  } catch (e) {
    throw ApiException.from(e);
  }
  if (bytes.isEmpty) throw const ApiException(message: 'The export was empty. Please try again.');
  final date = (now ?? DateTime.now()).toIso8601String().substring(0, 10);
  final fileName = serverName ?? 'miser-export-$date.zip';
  await save(fileName, bytes);
  return fileName;
}

String? _fileNameFrom(String? disposition) {
  final match = RegExp(r'filename="?([^";]+)"?').firstMatch(disposition ?? '');
  final name = match?.group(1);
  // Only accept a plain file name from the server.
  return name != null && RegExp(r'^[\w.-]+\.zip$').hasMatch(name) ? name : null;
}
