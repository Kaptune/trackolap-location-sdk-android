# TrackOlap Location SDK for Android

**1.0.8 · Sandbox · Android 7.0+ (API 24)**

Add location tracking and device alerts to an Android app. Your app handles sign-in. Start and Stop request IN and OUT for employees. The SDK manages location updates and shows an ongoing notification during tracking.

[Download Maven ZIP](https://github.com/Kaptune/trackolap-location-sdk-android/releases/download/v1.0.8/location-sdk-1.0.8-maven.zip) · [Standalone AAR](https://github.com/Kaptune/trackolap-location-sdk-android/releases/download/v1.0.8/location-sdk-1.0.8.aar) · [Checksums](https://github.com/Kaptune/trackolap-location-sdk-android/releases/download/v1.0.8/SHA256SUMS) · [Release notes](https://github.com/Kaptune/trackolap-location-sdk-android/releases/tag/v1.0.8)

> **Sandbox limitation in 1.0.8** — Initialization works, but Start and Stop returned `BACKEND_ERROR` in our latest sandbox test. The employee remained OUT. Stop still ends local collection. Confirm IN or OUT before updating your UI. Live location and alert delivery for a new shift remain unverified.

## Try a sample

Clone this repository and keep the sample and plugin folders together. Each sample starts in preview mode. You can try the controls without an account or sharing a location.

| Android app | Setup | Sample |
| --- | --- | --- |
| Native Android (Java) | [Quick start](#run-the-native-preview) | [Android](sample-android) |
| React Native | [React Native guide](docs/react-native.md) | [React Native](sample-react-native) |
| Angular with Capacitor | [Capacitor guide](docs/angular-capacitor.md) | [Angular](sample-angular-capacitor) |
| Flutter | [Flutter guide](docs/flutter.md) | [Flutter](sample-flutter) |

## Run the native preview

Use JDK 17 or 21, Gradle 8.11.1 and Android SDK Platform 36. Set `ANDROID_HOME` and connect an Android device or emulator.

```sh
git clone https://github.com/Kaptune/trackolap-location-sdk-android.git
cd trackolap-location-sdk-android/sample-android
gradle installDebug
```

Open **TrackOlap Location**. Tap **Initialize SDK**, then **Start tracking** to simulate IN. Tap **Stop tracking** to simulate OUT. Tap **Sign out** to finish.

## Connect your app

1. [Register your Android app](docs/integration.md#sandbox-registration) with its package name and signing certificate.
2. [Install the Maven ZIP](docs/integration.md#1-install-the-sandbox-sdk) and [connect your backend](docs/onboarding.md) for sign-in.
3. [Review permissions](docs/permissions.md) and initialize tracking from a visible screen. Use a test account with consent. Sandbox builds can send real locations.

Use the [Android API guide](docs/integration.md#3-initialize-and-control-tracking) or the [framework API guide](docs/frameworks.md#api) to add tracking controls.

## Upgrading to 1.0.8

Update the Maven package and dependency together. **Stop now requests OUT**, including calls to `endTracking()`. Remove any calls used for a temporary pause. Let saved events sync before signing out.

Native Android apps can [wait for a result](docs/integration.md#wait-for-a-result) and opt into [device renewal](docs/onboarding.md#optional-device-renewal). Existing session providers continue to work.
