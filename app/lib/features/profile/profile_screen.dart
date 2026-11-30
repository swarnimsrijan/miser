import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:material_ui/material_ui.dart';
import 'package:miser_api/miser_api.dart';

import '../../core/api/api_error.dart';
import '../../core/api/api_providers.dart';
import '../../core/auth/auth_providers.dart';
import '../../core/theme/theme_mode_provider.dart';
import '../../core/widgets/common.dart';
import 'data_export.dart';
import 'delete_account.dart';

final meProvider = FutureProvider.autoDispose<MeResponse>((ref) async {
  final res = await ref.watch(miserApiProvider).getMeControllerApi().me();
  return res.data!;
});

class ProfileScreen extends ConsumerWidget {
  const ProfileScreen({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final me = ref.watch(meProvider);
    final mode = ref.watch(themeModeProvider);
    final config = ref.watch(appConfigProvider);
    return PageScaffold(
      title: 'Profile',
      maxWidth: 640,
      onRefresh: () async => ref.invalidate(meProvider),
      children: [
        Card(
          child: AsyncValueView(
            value: me,
            compact: true,
            onRetry: () => ref.invalidate(meProvider),
            data: (m) => ListTile(
              contentPadding: const EdgeInsets.all(16),
              leading: CircleAvatar(
                radius: 24,
                child: Text(
                  (m.name?.isNotEmpty == true ? m.name! : (m.email ?? '?')).characters.first.toUpperCase(),
                ),
              ),
              title: Text(m.name ?? 'Miser user'),
              subtitle: Text(m.email ?? ''),
            ),
          ),
        ),
        SectionCard(
          title: 'Appearance',
          child: SegmentedButton<ThemeMode>(
            segments: const [
              ButtonSegment(value: ThemeMode.system, icon: Icon(Icons.brightness_auto), label: Text('System')),
              ButtonSegment(value: ThemeMode.light, icon: Icon(Icons.light_mode), label: Text('Light')),
              ButtonSegment(value: ThemeMode.dark, icon: Icon(Icons.dark_mode), label: Text('Dark')),
            ],
            selected: {mode},
            onSelectionChanged: (s) => ref.read(themeModeProvider.notifier).set(s.first),
          ),
        ),
        const SectionCard(title: 'Your data', child: _ExportDataTile()),
        SectionCard(
          title: 'Connection',
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text('API: ${config.apiBaseUrl}'),
              Text('Identity provider: ${config.oidcIssuer}'),
            ],
          ),
        ),
        FilledButton.tonalIcon(
          key: const Key('sign-out-button'),
          onPressed: () async {
            final ok = await confirmDialog(
              context,
              title: 'Sign out?',
              message: 'You will need to sign in again to see your data.',
              confirmLabel: 'Sign out',
              destructive: false,
            );
            if (ok) await ref.read(authServiceProvider).signOut();
          },
          icon: const Icon(Icons.logout),
          label: const Text('Sign out'),
        ),
        const SizedBox(height: 24),
        const _DeleteAccountButton(),
      ],
    );
  }
}


class _DeleteAccountButton extends ConsumerStatefulWidget {
  const _DeleteAccountButton();

  @override
  ConsumerState<_DeleteAccountButton> createState() => _DeleteAccountButtonState();
}

class _DeleteAccountButtonState extends ConsumerState<_DeleteAccountButton> {
  bool _busy = false;

  Future<void> _delete() async {
    if (!await confirmAccountDeletion(context)) return;
    setState(() => _busy = true);
    try {
      await deleteAccount(
        api: ref.read(miserApiProvider).getAccountDeletionControllerApi(),
        auth: ref.read(authServiceProvider),
      );
    } on ApiException catch (e) {
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(e.message)));
      }
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    final scheme = Theme.of(context).colorScheme;
    return OutlinedButton.icon(
      key: const Key('delete-account-button'),
      style: OutlinedButton.styleFrom(
        foregroundColor: scheme.error,
        side: BorderSide(color: scheme.error),
      ),
      onPressed: _busy ? null : _delete,
      icon: _busy
          ? const SizedBox.square(dimension: 18, child: CircularProgressIndicator(strokeWidth: 2))
          : const Icon(Icons.delete_forever),
      label: const Text('Delete account'),
    );
  }
}


class _ExportDataTile extends ConsumerStatefulWidget {
  const _ExportDataTile();

  @override
  ConsumerState<_ExportDataTile> createState() => _ExportDataTileState();
}

class _ExportDataTileState extends ConsumerState<_ExportDataTile> {
  bool _includeFiles = false;
  bool _busy = false;

  Future<void> _export() async {
    setState(() => _busy = true);
    final messenger = ScaffoldMessenger.of(context);
    try {
      final name = await exportData(
        api: ref.read(miserApiProvider).getDataExportControllerApi(),
        includeFiles: _includeFiles,
      );
      messenger.showSnackBar(SnackBar(content: Text('Saved $name')));
    } on ApiException catch (e) {
      messenger.showSnackBar(SnackBar(content: Text(e.message)));
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        const Text('Download everything Miser stores about you as a ZIP (JSON files plus transactions.csv).'),
        CheckboxListTile(
          key: const Key('export-include-files'),
          contentPadding: EdgeInsets.zero,
          value: _includeFiles,
          onChanged: _busy ? null : (v) => setState(() => _includeFiles = v ?? false),
          title: const Text('Include original statement files'),
        ),
        FilledButton.tonalIcon(
          key: const Key('export-data-button'),
          onPressed: _busy ? null : _export,
          icon: _busy
              ? const SizedBox.square(dimension: 18, child: CircularProgressIndicator(strokeWidth: 2))
              : const Icon(Icons.download),
          label: const Text('Export my data'),
        ),
      ],
    );
  }
}
