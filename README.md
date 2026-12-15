# TrackOlap Location SDK for Android

**Version 1.0.6** · Android 7.0 (API 24) and later

**Connecting your own app?** See [Customer onboarding and authentication](docs/onboarding.md) for the customer ID, Android app ID, employee or asset ID, `S2S_BASE_URL` and a session request example. Your backend holds the customer credentials.

Choose an Android sample. Each project builds independently from this checkout and runs a local simulation by default. For sandbox testing, [download the Maven ZIP](https://github.com/Kaptune/trackolap-location-sdk-android/releases/download/v1.0.6/location-sdk-1.0.6-maven.zip) and [follow the installation guide](docs/integration.md#1-install-the-sandbox-sdk).

**Sandbox only.** [Release v1.0.6](https://github.com/Kaptune/trackolap-location-sdk-android/releases/tag/v1.0.6) includes the [standalone AAR](https://github.com/Kaptune/trackolap-location-sdk-android/releases/download/v1.0.6/location-sdk-1.0.6.aar) and [SHA-256 checksums](https://github.com/Kaptune/trackolap-location-sdk-android/releases/download/v1.0.6/SHA256SUMS). Use the Maven ZIP for all four samples. The binary includes the sandbox hostname and public verification keys. Production tracking is disabled.

Version 1.0.6 improves [permission recovery](docs/permissions.md), uses signed server time and adds [logout options for shared phones](docs/integration.md#4-stop-and-change-accounts). Users upgrading from 1.0.5 should expect one fresh consent review in SDK-managed mode.

**Sandbox rollout** requires server support for version 1.0.6. Confirm version support before upgrading an installation with pending data. Version 1.0.4 may clear pending events on repeated authentication failures. Version 1.0.6 retains them on HTTP 401. Earlier punches stay queued until the server authorizes delivery.

| Framework | Get started | Source |
| --- | --- | --- |
| Native Android (Java) | [Run the native preview](#run-the-native-preview) | [App](sample-android) |
| React Native (TypeScript) | [Build the React Native sample](docs/react-native.md) | [App](sample-react-native) · [TurboModule](plugins/react-native) |
| Angular + Capacitor (TypeScript) | [Build the Angular sample](docs/angular-capacitor.md) | [App](sample-angular-capacitor) · [Capacitor plugin](plugins/capacitor) |
| Flutter (Dart) | [Build the Flutter sample](docs/flutter.md) | [App](sample-flutter) · [Flutter plugin](plugins/flutter) |

The three framework plugins share an [Android bridge](plugins/android). They are local source packages for Android. See the [API and native sign-in guide](docs/frameworks.md) before connecting a real session. Keep the sibling directories together when cloning.

| | Offline preview | Sandbox |
| --- | --- | --- |
| What you can try | Simulate tracking, punch-out, punch-in and stop | Review Android permissions and integrate real tracking |
| What you need | Android build tools | Maven ZIP, then a registered app and an authenticated session for tracking |
| Location and network | No location permission or location collection | Can send real device locations while the app is minimized |

## Tracking controls

| Android call | What happens |
| --- | --- |
| `init(activity, environment, provider, listener)` | Validates the session and starts heartbeat polling. Repeated calls keep the existing session. The first authorized heartbeat can start GPS if the employee is IN and tracking is enabled. |
| `startTracking(activity)` | Requests a fresh tracking decision. This also resumes tracking after a local stop when authorized. |
| `endTracking()` | Stops new collection. [Saved locations and alerts](docs/integration.md#pending-uploads) can still upload when authorized. Heartbeats continue and the local stop stays in effect until the next start request in this session. |
| `refresh(activity)` | Rechecks the server after an attendance change. |
| `logout(context)` | Clears consent and pending data, even before initialization. An initialized session also requests revocation. |

Attendance and tracking are separate. The host app records attendance. The SDK reports server IN/OUT and local tracking status. See [Android lifecycle and alerts](docs/integration.md#3-initialize-and-control-tracking), [sampling intervals](docs/integration.md#location-sampling) and [framework methods](docs/frameworks.md#api).

## Run the native preview

Use JDK 17 or 21, Gradle 8.11.1 and Android SDK Platform 36. Set `ANDROID_HOME` to your Android SDK directory. Use an emulator or device running Android 7.0 (API 24) or later.

```sh
git clone https://github.com/Kaptune/trackolap-location-sdk-android.git
cd trackolap-location-sdk-android/sample-android
gradle assembleDebug testDebugUnitTest lintDebug
gradle installDebug
```

The first build needs internet access to download dependencies. The installed preview runs offline. If you prefer Android Studio, run `gradle wrapper --gradle-version 8.11.1` locally, then open the `sample-android` directory.

Open **TrackOlap Location**. Choose **Initialize SDK** to begin OUT and paused. Tap **Simulate punch-in** to begin tracking. Tap **End tracking** and confirm attendance stays IN. Tap **Start tracking** to resume, then **Sign out**. The simulation runs entirely in memory.

## Connect the native Android sandbox

1. Extract the [Maven ZIP](https://github.com/Kaptune/trackolap-location-sdk-android/releases/download/v1.0.6/location-sdk-1.0.6-maven.zip) outside this checkout. [Register your sandbox application](docs/integration.md#sandbox-registration) before testing real tracking.
2. From `sample-android`, point Gradle at the directory containing the top-level `com/` folder. Use an absolute path.

   ```sh
   gradle -PtrackolapMavenDir="/absolute/path/to/maven" assembleDebug lintDebug
   gradle -PtrackolapMavenDir="/absolute/path/to/maven" installDebug
   ```

3. Open the app labeled **SANDBOX**. **Review permissions** works before sign-in. **Initialize SDK** stays disconnected until you implement [PartnerSession](sample-android/src/sandbox/java/com/trackolap/example/location/PartnerSession.java) in your private app and complete enrollment.

The Gradle property selects the [sandbox code](sample-android/src/sandbox/java/com/trackolap/example/location/LocationDemo.java) instead of the [simulation](sample-android/src/preview/java/com/trackolap/example/location/LocationDemo.java). Omit the property to return to the preview. Each mode installs under a different application ID.

## Integration guides

- [Connect your Android app and backend](docs/integration.md) covers installation, enrollment, token renewal and logout.
- [Permissions and tracking status](docs/permissions.md) covers consent, the ongoing notification and device checks.

Keep customer configuration, private packages, signing files, access tokens and real device or location data out of public commits, issues and screenshots.
