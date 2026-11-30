import 'package:miser_api/miser_api.dart';

/// Builds the PATCH body for an edited goal. The API keeps the current target
/// date when `targetDate` is omitted/null, so removing a date has to be sent
/// explicitly as `clearTargetDate: true`.
UpdateGoalRequest goalUpdateRequest({
  required String name,
  required num targetAmount,
  required DateTime? originalTargetDate,
  required DateTime? targetDate,
  required int priority,
  required UpdateGoalRequestStatusEnum status,
}) {
  final cleared = originalTargetDate != null && targetDate == null;
  return UpdateGoalRequest(
    name: name,
    targetAmount: targetAmount,
    // Calendar date only (local midnight); the server stores a LocalDate.
    targetDate: targetDate == null ? null : DateTime(targetDate.year, targetDate.month, targetDate.day),
    clearTargetDate: cleared,
    priority: priority,
    status: status,
  );
}
