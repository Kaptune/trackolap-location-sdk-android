# Android integration

[Samples](../README.md) · [Backend setup](onboarding.md) · [Permissions and status](permissions.md) · [Framework plugins](frameworks.md)

## Sandbox registration

1. Sign in to the [Partner SDK portal](https://local.trackwick.com/manager/admin/organization/partner-sdk/list) and create an application.
2. Enter the app name, exact Android `applicationId` including any suffix, and the signing certificate SHA-256 of the installed build. Enable access for your test employee or asset.
3. After sign-in, your backend [creates a session](onboarding.md#create-a-session) and enrolls the device automatically.

To read the values, call `TrackOlapLocation.installation(applicationContext, TrackOlapLocation.Environment.SANDBOX)` on a worker thread after installation. Use `packageName` and `certificateSha256` (unpadded base64url) for registration. The SDK reads the app ID automatically. Your backend supplies the customer ID.

## 1. Install the sandbox SDK

Download the [Maven ZIP](https://github.com/Kaptune/trackolap-location-sdk-android/releases/download/v1.0.7/location-sdk-1.0.7-maven.zip) and [SHA256SUMS](https://github.com/Kaptune/trackolap-location-sdk-android/releases/download/v1.0.7/SHA256SUMS). From the download folder, verify and extract the package.

```sh
grep -F '  location-sdk-1.0.7-maven.zip' SHA256SUMS | shasum -a 256 -c - &&
  unzip location-sdk-1.0.7-maven.zip -d trackolap-1.0.7
```

Use the absolute path to the extracted folder containing `com/`. To run the [native sample](../sample-android), run this from `sample-android`.

```sh
gradle -PtrackolapMavenDir="/absolute/path/to/trackolap-1.0.7" installDebug
```

For your own app, add the repository inside `dependencyResolutionManagement.repositories` in [settings.gradle](../sample-android/settings.gradle) and the dependency in your app module.

```groovy
// settings.gradle, inside repositories
exclusiveContent {
    forRepository { maven { url = uri(providers.gradleProperty('trackolapMavenDir').get()) } }
    filter { includeModule('com.trackolap.android', 'location-sdk') }
}

// app/build.gradle
dependencies {
    implementation 'com.trackolap.android:location-sdk:1.0.7'
}
```

Pass the same Gradle property when building your app. The Maven package includes dependency metadata. Use the standalone AAR only if you manage dependencies yourself.

## 2. Connect the signed-in user

In your copy of [PartnerSession.java](../sample-android/src/sandbox/java/com/trackolap/example/location/PartnerSession.java), return `null` while signed out. After login, return `new PartnerSession(provider)`. In this example, `client` is your app’s authenticated [backend client](onboarding.md).

```java
import com.trackolap.sdk.location.TrackOlapLocation;
import java.io.IOException;

// Inside your sign-in flow
TrackOlapLocation.SessionProvider provider = new TrackOlapLocation.SessionProvider() {
    @Override public String accessToken(TrackOlapLocation.Installation installation,
                                        boolean renew) throws IOException {
        return client.fetchLocationToken(installation.toJson(), renew);
    }

    @Override public void revoke(TrackOlapLocation.Installation installation)
            throws IOException {
        client.revokeLocationSession(installation.id);
    }
};
```

Return `null` for denied access. Throw `IOException` for temporary connection issues. The SDK requests renewal automatically. The sample lets you review permissions before connecting sign-in.

## 3. Initialize and control tracking

After sign-in and [disclosure](permissions.md), call `init` on the main thread from a visible activity. Use an app-scoped listener.

```java
TrackOlapLocation.Listener listener = new TrackOlapLocation.Listener() {
    @Override public void onStatus(TrackOlapLocation.Status status) {
        // Display tracking status in your app.
    }
    @Override public void onPunchStateChanged(TrackOlapLocation.PunchState state) {
        // Display IN, OUT, UNKNOWN or NOT_APPLICABLE.
    }
};
TrackOlapLocation.init(activity, TrackOlapLocation.Environment.SANDBOX,
        provider, listener);
```

`init` starts periodic status checks. Tracking can start on the first check when permitted and the employee is IN. Repeating `init` keeps the current session. Assets have no attendance requirement.

| Call on `TrackOlapLocation` | When to use it |
| --- | --- |
| `startTracking(activity)` | Start or resume. Returns the last attendance state immediately. Watch `onStatus` for the result. |
| `endTracking()` | Stop collection, including across restarts. Status checks and authorized uploads can continue. |
| `punchState()` | Read the latest attendance state. |
| `refresh(activity)` | Recheck after your app records a punch-in or punch-out. |
| `logout(context)` | Sign out and clear local data. |

### Location sampling

In the [Partner SDK portal](https://local.trackwick.com/manager/admin/organization/partner-sdk/list), open **Location settings** for your app. Defaults are 30 seconds between readings, 40 metres maximum error and 20 metres minimum movement. Changes apply automatically. Android may delay readings while stationary or in power-saving mode.

### Device alerts

The SDK reports power, battery, shutdown, airplane mode and location setting changes during tracking. For network loss or recovery, your app can call `TrackOlapLocation.sendAlert(10)` or `sendAlert(11)`. A `true` result means the SDK accepted the alert for background processing.

### Pending uploads

Saved locations and alerts can sync after a stop, while OUT or on a later shift, when authorized. They stay associated with the original user and shift. Let the device sync before signing out.

## 4. Stop and change accounts

Use `endTracking()` for a pause. **Logout clears unsent data and saved consent.** Call `logout(context)` before switching users. Wait for `STOPPED`. If you receive `REVOCATION_PENDING`, retry revocation on your backend.

After a process restart, call `init` again once sign-in is restored. To sign out before initialization, use `logout(context, TrackOlapLocation.Environment.SANDBOX, provider, listener)` with the previous user’s provider, or revoke the session on your backend and call `logout(context)`.

## Optional Android features

These native APIs require the corresponding account settings and [permissions](permissions.md). Framework apps can integrate them in native Android code.

- **One-time location** — Call `captureLocation(activity, callback)` from a visible screen during authorized tracking. Use the returned point only on `CaptureResult.SUCCESS`.
- **Attendance areas** — Call `validatePunchLocation(activity, action, fix)` with `PunchState.IN` or `OUT` and a fresh location. `INSIDE` passes the local check. Your app still records attendance.
- **Restart recovery** — Implement `TrackOlapLocation.RecoveryProvider` on your Android `Application`. In `restoreTrackingSession(environment)` return a `RecoverySession` with the same provider, listener, permission mode and notification settings. Return `null` without a signed-in user and current consent. An authenticated push can request a recheck via `onRecoveryPush(context)`.
- **Offline tracking** — When enabled, tracking can continue for up to 15 days, subject to authorization. For offline restart, override `SessionProvider.matchesOfflineOwner(customerId, assetType, assetId)`. Return true only when all three match the locally signed-in account and consent is current. Uploads wait for reconnection. A local stop takes effect immediately.
