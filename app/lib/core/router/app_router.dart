import 'dart:async';

import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:material_ui/material_ui.dart';

import '../../features/accounts/accounts_screen.dart';
import '../../features/auth/sign_in_screen.dart';
import '../../features/budgets/budgets_screen.dart';
import '../../features/goals/goals_screen.dart';
import '../../features/home/home_screen.dart';
import '../../features/planner/planner_screen.dart';
import '../../features/profile/profile_screen.dart';
import '../../features/recurring/recurring_screen.dart';
import '../../features/shell/app_shell.dart';
import '../../features/statements/upload_screen.dart';
import '../../features/transactions/transactions_screen.dart';
import '../../features/update/update_required_screen.dart';
import '../api/api_providers.dart';
import '../auth/auth_providers.dart';
import '../version/version_providers.dart';
import 'auth_redirect.dart';

const updateRequiredPath = '/update-required';

/// Outdated builds are locked to the update screen; otherwise the auth guard applies.
String? appRedirect({required bool updateRequired, required String? Function() auth, required Uri location}) {
  if (updateRequired) return location.path == updateRequiredPath ? null : updateRequiredPath;
  if (location.path == updateRequiredPath) return '/';
  return auth();
}

NoTransitionPage<void> _page(Widget child) => NoTransitionPage(child: child);

final routerProvider = Provider<GoRouter>((ref) {
  final auth = ref.watch(authServiceProvider);
  final gate = ref.watch(versionGateProvider);
  // Check once at startup whether this build is still supported.
  unawaited(gate.check(ref.read(miserApiProvider).getClientConfigControllerApi()));
  final router = GoRouter(
    initialLocation: '/',
    refreshListenable: Listenable.merge([auth.state, gate.required]),
    redirect: (context, state) => appRedirect(
      updateRequired: gate.required.value != null,
      auth: () => authRedirect(auth.state.value, state.uri),
      location: state.uri,
    ),
    routes: [
      GoRoute(path: updateRequiredPath, builder: (_, _) => const UpdateRequiredScreen()),
      GoRoute(path: splashPath, builder: (_, _) => const SplashScreen()),
      GoRoute(path: signInPath, builder: (_, _) => const SignInScreen()),
      // Web OIDC callbacks normally go through web/redirect.html (see
      // web/index.html); these routes only show a spinner if the app itself
      // gets loaded on them.
      GoRoute(path: '/auth/callback', builder: (_, _) => const SplashScreen()),
      GoRoute(path: '/auth/logout', builder: (_, _) => const SplashScreen()),
      ShellRoute(
        builder: (context, state, child) =>
            AppShell(location: state.uri.path, child: child),
        routes: [
          GoRoute(path: '/', pageBuilder: (_, _) => _page(const HomeScreen())),
          GoRoute(path: '/accounts', pageBuilder: (_, _) => _page(const AccountsScreen())),
          GoRoute(path: '/upload', pageBuilder: (_, _) => _page(const UploadScreen())),
          GoRoute(
            path: '/transactions',
            pageBuilder: (_, _) => _page(const TransactionsScreen()),
          ),
          GoRoute(path: '/budgets', pageBuilder: (_, _) => _page(const BudgetsScreen())),
          GoRoute(path: '/goals', pageBuilder: (_, _) => _page(const GoalsScreen())),
          GoRoute(path: '/planner', pageBuilder: (_, _) => _page(const PlannerScreen())),
          GoRoute(path: '/recurring', pageBuilder: (_, _) => _page(const RecurringScreen())),
          GoRoute(path: '/profile', pageBuilder: (_, _) => _page(const ProfileScreen())),
          GoRoute(path: '/more', pageBuilder: (_, _) => _page(const MoreScreen())),
        ],
      ),
    ],
  );
  ref.onDispose(router.dispose);
  return router;
});
