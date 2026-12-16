# Flutter on Android

[Sample](../sample-flutter) · [Flutter plugin](../plugins/flutter) · [Shared API](frameworks.md) · [Customer onboarding](onboarding.md)

Use Flutter 3.41.9, JDK 21, Gradle 8.14.3, Android SDK Platform 36 and NDK 27.1.12297006. Set `ANDROID_HOME` and `FLUTTER_ROOT` to the Android and Flutter SDK directories. Put Flutter's `bin` directory on your path. Attach an Android 7.0+ device or emulator.

```sh
cd sample-flutter
flutter pub get
flutter analyze
flutter test
gradle -p android :app:installDebug
```

For sandbox testing, [extract the Maven ZIP](integration.md#1-install-the-sandbox-sdk) and use this install command instead.

```sh
gradle -p android -PtrackolapMavenDir="/absolute/path/to/trackolap-1.0.7" :app:installDebug
```

The sandbox ID is `com.trackolap.example.flutter`. [Connect native sign-in](frameworks.md#connect-a-sandbox-build) before starting real tracking.

## Use the plugin in your app

Include the [shared Android module](frameworks.md#reuse-the-source). Add the plugin as a local path dependency under `dependencies` in `pubspec.yaml`, adjusting the path for your checkout.

```yaml
  trackolap_location:
    path: ../plugins/flutter
```

Run `flutter pub get` and rebuild the Android app. Flutter registers the plugin through its Android embedding. The plugin uses a method channel and releases the activity when detached.

```dart
import 'package:trackolap_location/trackolap_location.dart';

Future<String> readSession() async {
  final mode = await TrackOlapLocation.mode();
  final status = await TrackOlapLocation.status();
  return '$mode · $status';
}
```

Bind these handlers to separate actions after connecting native sign-in.

```dart
Future<String> initialize() => TrackOlapLocation.init();
Future<String> start() => TrackOlapLocation.startTracking();
Future<String> stop() => TrackOlapLocation.endTracking();
Future<String> signOut() => TrackOlapLocation.logout();
```

Use [the plugin API](frameworks.md#api) to check attendance, review permissions and read tracking status.

See [the widget](../sample-flutter/lib/main.dart) for permission review and session controls. The [widget test](../sample-flutter/test/session_test.dart) uses a mock channel and no real locations.
