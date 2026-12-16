import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:trackolap_sample/main.dart';

void main() {
  testWidgets('simulation routes actions through the plugin', (tester) async {
    const channel = MethodChannel('com.trackolap/location');
    final messenger = tester.binding.defaultBinaryMessenger;
    final calls = <String>[];
    messenger.setMockMethodCallHandler(channel, (call) async {
      calls.add(call.method);
      return {
        'mode': 'PREVIEW',
        'status': 'IDLE',
        'punchState': calls.contains('simulatePunch') ? 'IN' : 'OUT',
        'init': 'PAUSED',
        'simulatePunch': 'TRACKING',
        'endTracking': 'PAUSED',
        'startTracking': 'TRACKING',
        'refresh': 'TRACKING',
        'logout': 'STOPPED'
      }[call.method];
    });
    addTearDown(() => messenger.setMockMethodCallHandler(channel, null));
    await tester.pumpWidget(const LocationSample());
    await tester.pumpAndSettle();
    expect(find.text('Review permissions'), findsNothing);
    for (final label in [
      'Initialize SDK',
      'Simulate punch-in',
      'Stop tracking',
      'Start tracking',
      'Refresh heartbeat',
      'Sign out'
    ]) {
      await tester.ensureVisible(find.text(label));
      await tester.tap(find.text(label));
      await tester.pumpAndSettle();
    }
    expect(find.text('STOPPED'), findsOneWidget);
    expect(
        calls,
        containsAllInOrder([
          'mode',
          'status',
          'init',
          'simulatePunch',
          'endTracking',
          'startTracking',
          'refresh',
          'logout'
        ]));
    await tester.pumpWidget(const SizedBox());
  });
}
