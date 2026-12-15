import 'dart:async';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:trackolap_location/trackolap_location.dart';

void main() => runApp(const LocationSample());

class LocationSample extends StatelessWidget {
  const LocationSample({super.key});

  @override
  Widget build(BuildContext context) => MaterialApp(
        debugShowCheckedModeBanner: false,
        theme: ThemeData(
          colorScheme: ColorScheme.fromSeed(seedColor: const Color(0xff00685c)),
          scaffoldBackgroundColor: const Color(0xfff5f8f7),
        ),
        home: const SessionPage(),
      );
}

class SessionPage extends StatefulWidget {
  const SessionPage({super.key});
  @override
  State<SessionPage> createState() => _SessionPageState();
}

class _SessionPageState extends State<SessionPage> {
  Timer? timer;
  String mode = '', status = 'IDLE', attendance = 'UNKNOWN', note = '';
  bool busy = false;

  @override
  void initState() {
    super.initState();
    initialize();
  }

  Future<void> initialize() async {
    try {
      final selected = await TrackOlapLocation.mode();
      final current = await TrackOlapLocation.status();
      final punch = await TrackOlapLocation.punchState();
      if (!mounted) return;
      setState(() {
        mode = selected;
        status = current;
        attendance = punch;
      });
      timer = Timer.periodic(const Duration(milliseconds: 1500), (_) async {
        if (busy ||
            WidgetsBinding.instance.lifecycleState != AppLifecycleState.resumed)
          return;
        try {
          final value = await TrackOlapLocation.status();
          final state = await TrackOlapLocation.punchState();
          if (mounted && !busy && (status != value || attendance != state)) {
            setState(() {
              status = value;
              attendance = state;
            });
          }
        } on PlatformException {
          if (mounted) setState(() => note = 'Status unavailable');
        }
      });
    } catch (_) {
      if (mounted)
        setState(() => note = 'Open this sample with its Android plugin.');
    }
  }

  @override
  void dispose() {
    timer?.cancel();
    super.dispose();
  }

  Future<void> run(Future<String> Function() action,
      {bool review = false}) async {
    if (busy) return;
    setState(() {
      busy = true;
      note = '';
    });
    try {
      final value = await action();
      final state = await TrackOlapLocation.punchState();
      if (!mounted) return;
      setState(() {
        attendance = state;
        if (review) {
          note = value;
        } else {
          status = value;
        }
      });
    } on PlatformException catch (error) {
      if (mounted) setState(() => note = error.code);
    } finally {
      if (mounted) setState(() => busy = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    final preview = mode == 'PREVIEW';
    final active = !{'IDLE', 'STOPPED', 'REVOCATION_PENDING'}.contains(status);
    final theme = Theme.of(context).textTheme;
    return Scaffold(
        body: SafeArea(
            child: Center(
                child: ConstrainedBox(
      constraints: const BoxConstraints(maxWidth: 520),
      child: ListView(
          padding: const EdgeInsets.symmetric(horizontal: 24, vertical: 42),
          children: [
            Text('TrackOlap · Flutter', style: theme.titleMedium),
            const SizedBox(height: 48),
            Text(mode,
                style: const TextStyle(
                    color: Color(0xff00685c),
                    letterSpacing: 1.5,
                    fontWeight: FontWeight.bold)),
            Text('Location SDK', style: theme.headlineLarge),
            const SizedBox(height: 12),
            if (mode.isNotEmpty)
              Text(
                  preview
                      ? 'Simulate a shift on this device. No location is collected or sent.'
                      : 'Use a test account. An enabled heartbeat can start sharing real locations and device alerts, even while minimized.',
                  style: theme.bodyLarge),
            Container(
              decoration: BoxDecoration(
                  color: const Color(0xffdef3ed),
                  borderRadius: BorderRadius.circular(20)),
              margin: const EdgeInsets.symmetric(vertical: 24),
              padding: const EdgeInsets.all(22),
              child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    const Text('Session status'),
                    Semantics(
                        liveRegion: true,
                        child: Text(status, style: theme.titleLarge)),
                    if (active) Text('Attendance · $attendance'),
                  ]),
            ),
            if (mode.isNotEmpty) ...[
              FilledButton(
                style: FilledButton.styleFrom(minimumSize: const Size(0, 56)),
                onPressed: busy
                    ? null
                    : () => run(!active
                        ? TrackOlapLocation.init
                        : preview
                            ? TrackOlapLocation.simulatePunch
                            : TrackOlapLocation.startTracking),
                child: Text(!active
                    ? 'Initialize SDK'
                    : !preview
                        ? 'Start tracking'
                        : attendance == 'IN'
                            ? 'Simulate punch-out'
                            : 'Simulate punch-in'),
              ),
              if (active && preview)
                TextButton(
                    onPressed: busy
                        ? null
                        : () => run(TrackOlapLocation.startTracking),
                    child: const Text('Start tracking')),
              if (active) ...[
                TextButton(
                    onPressed:
                        busy ? null : () => run(TrackOlapLocation.endTracking),
                    child: const Text('End tracking')),
                TextButton(
                    onPressed:
                        busy ? null : () => run(TrackOlapLocation.refresh),
                    child: const Text('Refresh heartbeat')),
              ],
              if (!preview)
                TextButton(
                    onPressed: busy
                        ? null
                        : () => run(TrackOlapLocation.requestPermissions,
                            review: true),
                    child: const Text('Review permissions')),
              if (active)
                TextButton(
                    style: TextButton.styleFrom(
                        foregroundColor: const Color(0xff98372d)),
                    onPressed:
                        busy ? null : () => run(TrackOlapLocation.logout),
                    child: const Text('Sign out')),
            ],
            Text(note),
          ]),
    ))));
  }
}
