import 'package:flutter_test/flutter_test.dart';
import 'package:material_ui/material_ui.dart';
import 'package:miser_api/miser_api.dart';
import 'package:miser_app/core/api/api_error.dart';
import 'package:miser_app/core/auth/auth_service.dart';
import 'package:miser_app/features/profile/delete_account.dart';

import '../helpers/fakes.dart';

void main() {
  group('deleteAccount', () {
    test('calls DELETE /api/me, then drops the local session', () async {
      final adapter = FakeAdapter((_) => const FakeResponse(204));
      final auth = FakeAuthService(initial: const AuthState(AuthStatus.signedIn));
      final api = MiserApi(dio: fakeDio(adapter), interceptors: const []).getAccountDeletionControllerApi();

      await deleteAccount(api: api, auth: auth);

      expect(adapter.requests.single.options.method, 'DELETE');
      expect(adapter.requests.single.uri.path, '/api/me');
      expect(auth.unauthorizedCalls, 1);
      expect(auth.state.value.status, AuthStatus.signedOut);
    });

    test('on failure keeps the session and surfaces the server message', () async {
      final adapter = FakeAdapter((_) => const FakeResponse(502, {
            'status': 502,
            'code': 'IDENTITY_DELETE_FAILED',
            'message': 'Your data was not fully deleted. Please try again.',
          }));
      final auth = FakeAuthService(initial: const AuthState(AuthStatus.signedIn));
      final api = MiserApi(dio: fakeDio(adapter), interceptors: const []).getAccountDeletionControllerApi();

      await expectLater(
        deleteAccount(api: api, auth: auth),
        throwsA(isA<ApiException>()
            .having((e) => e.code, 'code', 'IDENTITY_DELETE_FAILED')
            .having((e) => e.message, 'message', contains('try again'))),
      );
      expect(auth.unauthorizedCalls, 0);
      expect(auth.state.value.status, AuthStatus.signedIn);
    });
  });

  testWidgets('confirm button stays disabled until DELETE is typed', (tester) async {
    bool? result;
    await tester.pumpWidget(MaterialApp(
      home: Builder(
        builder: (context) => TextButton(
          onPressed: () async => result = await confirmAccountDeletion(context),
          child: const Text('open'),
        ),
      ),
    ));
    await tester.tap(find.text('open'));
    await tester.pumpAndSettle();

    FilledButton button() => tester.widget(find.byKey(const Key('delete-confirm-button')));
    expect(button().onPressed, isNull);

    await tester.enterText(find.byKey(const Key('delete-confirm-field')), 'delete me');
    await tester.pump();
    expect(button().onPressed, isNull, reason: 'only the exact word confirms');

    await tester.enterText(find.byKey(const Key('delete-confirm-field')), 'DELETE');
    await tester.pump();
    expect(button().onPressed, isNotNull);

    await tester.tap(find.byKey(const Key('delete-confirm-button')));
    await tester.pumpAndSettle();
    expect(result, isTrue);
  });

  testWidgets('cancel returns false', (tester) async {
    bool? result;
    await tester.pumpWidget(MaterialApp(
      home: Builder(
        builder: (context) => TextButton(
          onPressed: () async => result = await confirmAccountDeletion(context),
          child: const Text('open'),
        ),
      ),
    ));
    await tester.tap(find.text('open'));
    await tester.pumpAndSettle();
    await tester.tap(find.text('Cancel'));
    await tester.pumpAndSettle();
    expect(result, isFalse);
  });
}
