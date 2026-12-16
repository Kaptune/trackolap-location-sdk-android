# React Native on Android

[Sample](../sample-react-native) · [TurboModule](../plugins/react-native) · [Shared API](frameworks.md) · [Customer onboarding](onboarding.md)

Use Node.js 20.19.4, npm, JDK 21, Gradle 8.14.3, Android SDK Platform 36, NDK 27.1.12297006 and CMake 3.22.1. Set `ANDROID_HOME` and attach an arm64 or x86_64 Android 7.0+ device or emulator.

```sh
cd sample-react-native
npm ci
npm run typecheck
gradle -p android :app:installDebug
```

The app embeds the JavaScript bundle in the debug APK. Rebuild after editing it. You can run the installed sample without a Metro server.

For sandbox testing, [extract the Maven ZIP](integration.md#1-install-the-sandbox-sdk) and use this install command instead.

```sh
gradle -p android -PtrackolapMavenDir="/absolute/path/to/trackolap-1.0.7" :app:installDebug
```

The sandbox ID is `com.trackolap.example.react`. [Connect native sign-in](frameworks.md#connect-a-sandbox-build) before starting real tracking.

## Use the plugin in your app

The sample uses React Native's New Architecture. Include the [shared Android module](frameworks.md#reuse-the-source) and link the local package as in [package.json](../sample-react-native/package.json). Allow Metro to watch the plugin directory as in [metro.config.js](../sample-react-native/metro.config.js). React Native autolinking registers the package and Codegen builds the native interface from the [TypeScript spec](../plugins/react-native/src/NativeTrackOlap.ts). Rebuild the Android application when native code changes.

```ts
import { TrackOlapLocation } from 'trackolap-location-react-native';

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

Use [the plugin API](frameworks.md#api) to check attendance, review permissions and read tracking status.

See [App.tsx](../sample-react-native/App.tsx) for the initialization, tracking controls and logout.
