# Angular + Capacitor on Android

[Sample](../sample-angular-capacitor) · [Plugin](../plugins/capacitor) · [Shared API](frameworks.md) · [Customer onboarding](onboarding.md)

Use Node.js 20.19 or later in the 20.x line, npm, JDK 21, Gradle 8.11.1 and Android SDK Platform 36. Set `ANDROID_HOME`. Run from the repository root with an Android 7.0+ device or emulator attached.

```sh
cd sample-angular-capacitor
npm ci
npm run sync
gradle -p android :app:installDebug
```

The sync script builds Angular and copies the bundle into the Android app. Repeat it after changing web code. The plugin is registered in [MainActivity](../sample-angular-capacitor/android/app/src/main/java/com/trackolap/example/capacitor/MainActivity.java). A browser tab can display the page but has no native Android bridge.

For a sandbox build, [download and extract the Maven ZIP](integration.md#1-install-the-sandbox-sdk), then replace the final command with

```sh
gradle -p android -PtrackolapMavenDir="/absolute/path/to/maven" :app:installDebug
```

The sandbox ID is `com.trackolap.example.capacitor`. [Connect native sign-in](frameworks.md#connect-a-sandbox-build) before starting real tracking.

## Use the plugin in your app

Include the shared Android module and link the local TypeScript package as in [package.json](../sample-angular-capacitor/package.json). The example includes the package source in [tsconfig.json](../sample-angular-capacitor/tsconfig.json) and preserves symlinks. Add the plugin Java source directory in [app/build.gradle](../sample-angular-capacitor/android/app/build.gradle) and register `TrackOlapPlugin` before `super.onCreate` in your bridge activity.

```ts
import { TrackOlapLocation } from 'trackolap-location-capacitor';

const mode = await TrackOlapLocation.mode();
const status = await TrackOlapLocation.status();
```

Bind these handlers to separate actions after connecting native sign-in.

```ts
const initialize = () => TrackOlapLocation.init();
const start = () => TrackOlapLocation.startTracking();
const stop = () => TrackOlapLocation.endTracking();
const signOut = () => TrackOlapLocation.logout();
```

Read `TrackOlapLocation.punchState()` for attendance and `TrackOlapLocation.status()` for tracking. An enabled heartbeat can start tracking after initialization. Ending tracking leaves attendance unchanged. See the [plugin lifecycle](frameworks.md#api).

See [the Angular component](../sample-angular-capacitor/src/main.ts) for user actions and status handling.
