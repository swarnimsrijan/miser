import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:material_ui/material_ui.dart';
import 'package:url_launcher/url_launcher.dart';

import '../../core/version/version_providers.dart';

/// Blocking screen for builds older than the server's minimum version.
class UpdateRequiredScreen extends ConsumerWidget {
  const UpdateRequiredScreen({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final gate = ref.watch(versionGateProvider);
    final requirement = gate.required.value;
    final url = requirement?.storeUrl;
    final theme = Theme.of(context);
    return Scaffold(
      body: Center(
        child: ConstrainedBox(
          constraints: const BoxConstraints(maxWidth: 420),
          child: Padding(
            padding: const EdgeInsets.all(24),
            child: Column(
              mainAxisSize: MainAxisSize.min,
              children: [
                Icon(Icons.system_update, size: 64, color: theme.colorScheme.primary),
                const SizedBox(height: 16),
                Text('Update required', style: theme.textTheme.headlineSmall),
                const SizedBox(height: 8),
                Text(
                  'This version of Miser (${gate.currentVersion ?? '?'}) is no longer supported. '
                  'Please update to ${requirement?.minimumVersion ?? 'the latest version'} or newer to keep using the app.',
                  textAlign: TextAlign.center,
                ),
                const SizedBox(height: 24),
                if (url != null)
                  FilledButton.icon(
                    key: const Key('open-store-button'),
                    onPressed: () => launchUrl(Uri.parse(url), mode: LaunchMode.externalApplication),
                    icon: const Icon(Icons.open_in_new),
                    label: const Text('Update now'),
                  )
                else
                  const Text('Open your app store to update Miser.'),
              ],
            ),
          ),
        ),
      ),
    );
  }
}
