import 'package:material_ui/material_ui.dart';
import 'package:miser_api/miser_api.dart';

import '../../core/api/api_error.dart';
import '../../core/auth/auth_service.dart';

/// The word the user must type to confirm. Kept simple and locale-neutral.
const deleteConfirmationWord = 'DELETE';

/// Permanently deletes the account on the server (data, files and the
/// Keycloak identity), then drops the local session so the router returns to
/// sign-in. The Keycloak session no longer exists, so there is no remote
/// logout to perform. Throws [ApiException] on failure; the session is kept so
/// the user can retry.
Future<void> deleteAccount({
  required AccountDeletionControllerApi api,
  required AuthService auth,
}) async {
  try {
    await api.deleteMe();
  } catch (e) {
    throw ApiException.from(e);
  }
  await auth.handleUnauthorized();
}

/// Asks the user to type [deleteConfirmationWord]. Returns true only when they
/// confirm.
Future<bool> confirmAccountDeletion(BuildContext context) async {
  final result = await showDialog<bool>(
    context: context,
    builder: (_) => const DeleteAccountDialog(),
  );
  return result ?? false;
}

class DeleteAccountDialog extends StatefulWidget {
  const DeleteAccountDialog({super.key});

  @override
  State<DeleteAccountDialog> createState() => _DeleteAccountDialogState();
}

class _DeleteAccountDialogState extends State<DeleteAccountDialog> {
  final _controller = TextEditingController();

  @override
  void dispose() {
    _controller.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final scheme = Theme.of(context).colorScheme;
    final matches = _controller.text.trim() == deleteConfirmationWord;
    return AlertDialog(
      icon: Icon(Icons.warning_amber_rounded, color: scheme.error),
      title: const Text('Delete your account?'),
      content: Column(
        mainAxisSize: MainAxisSize.min,
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          const Text(
            'This permanently deletes your login, accounts, cards, uploaded statements, '
            'transactions, budgets and goals. It cannot be undone.',
          ),
          const SizedBox(height: 16),
          Text('Type $deleteConfirmationWord to confirm.'),
          const SizedBox(height: 8),
          TextField(
            key: const Key('delete-confirm-field'),
            controller: _controller,
            autofocus: true,
            autocorrect: false,
            textCapitalization: TextCapitalization.characters,
            decoration: const InputDecoration(border: OutlineInputBorder()),
            onChanged: (_) => setState(() {}),
          ),
        ],
      ),
      actions: [
        TextButton(onPressed: () => Navigator.pop(context, false), child: const Text('Cancel')),
        FilledButton(
          key: const Key('delete-confirm-button'),
          style: FilledButton.styleFrom(backgroundColor: scheme.error, foregroundColor: scheme.onError),
          onPressed: matches ? () => Navigator.pop(context, true) : null,
          child: const Text('Delete account'),
        ),
      ],
    );
  }
}
