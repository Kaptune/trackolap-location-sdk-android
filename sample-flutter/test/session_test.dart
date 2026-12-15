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
        'start': 'TRACKING',
        'simulatePunch': 'PAUSED',
        'logout': 'STOPPED'
      }[call.method];
    });
    addTearDown(() => messenger.setMockMethodCallHandler(channel, null));
    await tester.pumpWidget(const LocationSample());
    await tester.pumpAndSettle();
    expect(find.text('Review permissions'), findsNothing);
    for (final label in [
      'Start simulation',
      'Simulate punch-out',
      'End simulation'
    ]) {
      await tester.ensureVisible(find.text(label));
      await tester.tap(find.text(label));
      await tester.pumpAndSettle();
    }
    expect(find.text('STOPPED'), findsOneWidget);
    expect(
        calls,
        containsAllInOrder(
            ['mode', 'status', 'start', 'simulatePunch', 'logout']));
    await tester.pumpWidget(const SizedBox());
  });
}
