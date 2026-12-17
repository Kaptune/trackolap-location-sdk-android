# TrackOlap Location SDK for Android

**1.0.12 · Sandbox · Android 7.0+ (API 24)**

Add location tracking and device alerts to an Android app. Your app handles sign-in. For employees, Start requests IN and Stop requests OUT. Start requires a fresh, precise location. Check the confirmed OUT state after Stop. The SDK manages location updates and shows an ongoing notification during tracking.

[Download Maven ZIP](https://github.com/Kaptune/trackolap-location-sdk-android/releases/download/v1.0.12/location-sdk-1.0.12-maven.zip) · [Standalone AAR](https://github.com/Kaptune/trackolap-location-sdk-android/releases/download/v1.0.12/location-sdk-1.0.12.aar) · [Checksums](https://github.com/Kaptune/trackolap-location-sdk-android/releases/download/v1.0.12/SHA256SUMS) · [Release notes](https://github.com/Kaptune/trackolap-location-sdk-android/releases/tag/v1.0.12)

## Integration flow

After [registering your app](docs/integration.md#sandbox-registration), use this flow for an employee’s first sign-in.

```mermaid
sequenceDiagram
    participant A as Your app + SDK
    participant B as Your backend
    participant T as TrackOlap
    Note over A: Sign in, review permissions, call init()
    A->>B: Send installation details after sign-in
    B->>B: Verify the user and look up the employee ID
    B->>T: Create session with customer ID and API key
    T-->>B: Return session tokens
    B-->>A: Return the access token
    A->>T: Check current state
    T-->>A: IN or OUT
    opt Employee is OUT and taps Start
        A->>T: startTracking() requests IN with a location fix
        T-->>A: Return current state
    end
    opt Employee is IN and tracking is authorized
        A->>T: Upload locations and alerts
    end
    opt Employee taps Stop
        A->>T: stopTracking() requests OUT with a fix if available
        T-->>A: Return current state
    end
```

- **[Your backend](docs/onboarding.md)** keeps the API key private and manages session renewal by default.
- **[Your app](docs/integration.md)** displays the state confirmed by TrackOlap. Start and Stop need no separate call from your backend.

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

## Upgrading to 1.0.12

Update the Maven package and dependency together. Review [permissions](docs/permissions.md) before starting. Turn on Android Location and allow precise location and notifications. On Android 10 and later, allow location **all the time**.

Keep the app visible during Start and Stop. If your account allows it, both actions can use [fused location](docs/integration.md#3-initialize-and-control-tracking) when GPS is unavailable. Stop ends local tracking immediately. Confirm OUT before signing out.

Native Android apps can [wait for a result](docs/integration.md#wait-for-a-result) and opt into [device renewal](docs/onboarding.md#optional-device-renewal). Existing session providers continue to work.
