import 'package:flutter_test/flutter_test.dart';
import 'package:miser_api/miser_api.dart';
import 'package:miser_app/features/goals/goal_requests.dart';

void main() {
  UpdateGoalRequest build(DateTime? original, DateTime? next) => goalUpdateRequest(
        name: 'Trip',
        targetAmount: 1000,
        originalTargetDate: original,
        targetDate: next,
        priority: 2,
        status: UpdateGoalRequestStatusEnum.ACTIVE,
      );

  test('removing an existing date sends clearTargetDate', () {
    final r = build(DateTime(2030, 1, 1), null);
    expect(r.clearTargetDate, isTrue);
    expect(r.targetDate, isNull);
    expect(r.toJson()['clearTargetDate'], isTrue);
  });

  test('changing or keeping a date does not clear it', () {
    expect(build(DateTime(2030, 1, 1), DateTime(2031, 5, 6)).clearTargetDate, isFalse);
    expect(build(null, null).clearTargetDate, isFalse);
  });

  test('dates are sent as calendar dates (local midnight)', () {
    final r = build(null, DateTime(2031, 5, 6, 18, 45));
    expect(r.targetDate, DateTime(2031, 5, 6));
    expect(r.toJson()['targetDate'], startsWith('2031-05-06T00:00:00'));
  });
}
