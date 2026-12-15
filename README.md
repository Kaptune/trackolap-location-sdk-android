# TrackOlap Location SDK for Android

Try the [sample app](sample) without an account, or connect it to a TrackOlap sandbox after onboarding. The public repository contains documentation and sample source. TrackOlap supplies the SDK separately.

| | Offline preview | Sandbox |
| --- | --- | --- |
| What you can try | Simulate tracking, punch-out, punch-in and stop | Review Android permissions and integrate real tracking |
| What you need | Android build tools | Private SDK package, then an authenticated host app and approved enrollment for tracking |
| Location and network | No permissions or data collection | Can send real device locations while the app is minimized |

## Run the preview

Use JDK 17 or 21, Gradle 8.11.1 and Android SDK Platform 36. Set `ANDROID_HOME` to your Android SDK directory. Use an emulator or device running Android 7.0 (API 24) or later.

```sh
git clone https://github.com/Kaptune/trackolap-location-sdk-android.git
cd trackolap-location-sdk-android/sample
gradle assembleDebug testDebugUnitTest lintDebug
gradle installDebug
```

The first build needs internet access to download dependencies. The installed preview runs offline. If you prefer Android Studio, run `gradle wrapper --gradle-version 8.11.1` locally, then open the `sample` directory.

Open **TrackOlap Location** and tap **Start simulation**. Simulate a punch-out, punch back in, then end the simulation. The preview keeps state in memory and makes no SDK calls.

## Connect the sandbox

1. Ask your TrackOlap contact for the Android SDK Maven package and sandbox onboarding. Keep the extracted repository outside this checkout.
2. From `sample`, point Gradle at the directory containing the top-level `com/` folder. Use an absolute path.

   ```sh
   gradle -PtrackolapMavenDir="/absolute/path/to/maven" assembleDebug lintDebug
   gradle -PtrackolapMavenDir="/absolute/path/to/maven" installDebug
   ```

3. Open the app labeled **SANDBOX**. **Review permissions** works before sign-in. **Start sandbox tracking** stays disconnected until you implement [PartnerSession](sample/src/sandbox/java/com/trackolap/example/location/PartnerSession.java) in your private app and complete enrollment.

The Gradle property selects the [sandbox code](sample/src/sandbox/java/com/trackolap/example/location/LocationDemo.java) instead of the [simulation](sample/src/preview/java/com/trackolap/example/location/LocationDemo.java). Omit the property to return to the preview. Each mode installs under a different application ID.

## Integration guides

- [Connect your Android app and backend](docs/integration.md) covers installation, enrollment, token renewal and logout.
- [Permissions and tracking status](docs/permissions.md) covers consent, the ongoing notification and device checks.

Keep customer configuration, private packages, signing files, access tokens and real device or location data out of public commits, issues and screenshots.
