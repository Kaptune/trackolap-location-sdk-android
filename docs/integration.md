# Android integration

[Integration flow](../README.md#integration-flow) · [Samples](../README.md#try-a-sample) · [Backend setup](onboarding.md) · [Permissions and status](permissions.md) · [Framework plugins](frameworks.md)

## Sandbox registration

1. Sign in to the [Partner SDK portal](https://local.trackwick.com/manager/admin/organization/partner-sdk/list) and create an application.
2. Enter the app name, exact Android `applicationId` including any suffix, and the signing certificate SHA-256 of the installed build. Enable access for your test employee or asset.
3. After sign-in, your backend [creates a session](onboarding.md#create-a-session) and enrolls the device automatically.

To read the values, call `TrackOlapLocation.installation(applicationContext, TrackOlapLocation.Environment.SANDBOX)` on a worker thread after installation. Use `packageName` and `certificateSha256` (unpadded base64url) for registration. The SDK reads the app ID automatically. Your backend supplies the customer ID.

## 1. Install the sandbox SDK

Download the [Maven ZIP](https://github.com/Kaptune/trackolap-location-sdk-android/releases/download/v1.0.13/location-sdk-1.0.13-maven.zip) and [SHA256SUMS](https://github.com/Kaptune/trackolap-location-sdk-android/releases/download/v1.0.13/SHA256SUMS). From the download folder, verify and extract the package.

```sh
grep -F '  location-sdk-1.0.13-maven.zip' SHA256SUMS | shasum -a 256 -c - &&
  unzip location-sdk-1.0.13-maven.zip -d trackolap-1.0.13
```

Use a fresh folder for each download, even if you previously tested the same version. Set `trackolapMavenDir` to the absolute path of the folder containing `com/`. To run the [native sample](../sample-android), run this from `sample-android`.

```sh
gradle -PtrackolapMavenDir="/absolute/path/to/trackolap-1.0.13" installDebug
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
    implementation 'com.trackolap.android:location-sdk:1.0.13'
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

After sign-in and [permission review](permissions.md), call `init` on the main thread from a visible activity. Use an app-scoped listener.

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

`init` starts periodic status checks. Tracking can start on the first check when permitted and the employee is IN. Repeating `init` keeps the current session. IN and OUT apply only to employees.

| Call on `TrackOlapLocation` | When to use it |
| --- | --- |
| `startTracking(activity)` | Get a fresh location fix and request IN. Returns the previous state. Watch `onPunchStateChanged` and `onStatus`. |
| `stopTracking()` or `endTracking()` | Stop local tracking immediately and request OUT. Keep the screen open for a fresh location fix. Authorized uploads can continue. |
| `punchState()` | Read the latest verified IN/OUT state. |
| `refresh(activity)` | Check the server state without requesting IN or OUT. |
| `logout(context)` | Sign out and clear local data. |

For employees, keep the app visible during both actions. Start waits up to 60 seconds for a fresh location and Stop waits up to 30 seconds. The default accuracy requirement is 40 metres or better. Keep Android Location on. When GPS is unavailable, Start and Stop can use a fresh, precise fused location if your account allows it and Google Play services is available. Continuous tracking uses a separate provider setting. If Stop cannot get a fix, it still requests OUT. Check the confirmed state before signing out.

On Android, the optional listener method `onGpsProgress(target, elapsedMillis, limitMillis, bestAccuracyMeters, requiredAccuracyMeters)` lets you show progress. A best accuracy of zero means no reading is available yet.

### Wait for a result

On native Android, add a timeout in milliseconds to `init`, `startTracking` or `stopTracking`. Use an app worker thread. Keep calls without a timeout on the main thread.

```java
// Inside a Start button handler, after initialization and permission review
executor.execute(() -> {
    TrackOlapLocation.ControlResult result =
            TrackOlapLocation.startTracking(activity, TrackOlapLocation.START_TIMEOUT_MS);
    activity.runOnUiThread(() -> showResult(result.code, result.state));
});
```

Start allows up to 90 seconds in total, including server confirmation. A shorter timeout limits the entire call. Use `init(activity, environment, provider, listener, 60_000L)` and `stopTracking(60_000L)` the same way. `isSuccess()` checks for `OK`. For employees, initialization can succeed while OUT. Start requires a verified IN and permission to track. Watch `onStatus` for GPS readiness.

For missing permissions or `GPS_FIX_UNAVAILABLE`, follow the [status guide](permissions.md#session-status). If the server declines an action, native apps can read `result.reasonCode` or implement `onTrackingDenied(requested, reasonCode)`. On `NETWORK_ERROR`, `BACKEND_ERROR`, `TIMEOUT` or `IN_OUT_UNCONFIRMED`, check the next verified state before retrying. A timeout can occur after the server received the request.

### Location sampling

In the [Partner SDK portal](https://local.trackwick.com/manager/admin/organization/partner-sdk/list), open **Location settings** for your app. Defaults are 30 seconds between readings, 40 metres maximum error and 20 metres minimum movement. Changes apply automatically. Android may delay readings while stationary or in power-saving mode.

### Device alerts

The SDK reports power, battery, shutdown, airplane mode and location setting changes during tracking. For network loss or recovery, your app can call `TrackOlapLocation.sendAlert(10)` or `sendAlert(11)`. A `true` result means the SDK accepted the alert for background processing.

### Pending uploads

Saved locations and alerts can sync after a stop, while OUT or on a later shift, when authorized. They stay associated with the original user and shift. Let the device sync before signing out.

## 4. Stop and change accounts

Confirm OUT before signing out. If precise location was revoked, restore it and retry Stop. **Logout clears unsent data and saved consent.** Call `logout(context)` before switching users. Wait for `STOPPED`. If you receive `REVOCATION_PENDING`, retry revocation on your backend.

After a process restart, call `init` again once sign-in is restored. To sign out before initialization, use `logout(context, TrackOlapLocation.Environment.SANDBOX, provider, listener)` with the previous user’s provider, or revoke the session on your backend and call `logout(context)`.

## Optional Android features

These native APIs require the corresponding account settings and [permissions](permissions.md). Framework apps can integrate them in native Android code.

- **One-time location** — Call `captureLocation(activity, callback)` from a visible screen during authorized tracking. Use the returned point only on `CaptureResult.SUCCESS`.
- **IN/OUT areas** — Call `validatePunchLocation(activity, action, fix)` with `PunchState.IN` or `OUT` and a fresh location. `INSIDE` passes the local check. This check alone never requests IN or OUT.
- **Restart recovery** — Implement `TrackOlapLocation.RecoveryProvider` on your Android `Application`. In `restoreTrackingSession(environment)` return a `RecoverySession` with the same provider, listener, permission mode and notification settings. Return `null` without a signed-in user and current consent. An authenticated push can request a recheck via `onRecoveryPush(context)`.
- **Offline tracking** — When enabled, tracking can continue for up to 7 days, subject to authorization. For offline restart, override `SessionProvider.matchesOfflineOwner(customerId, assetType, assetId)`. Return true only when all three match the locally signed-in account and consent is current. Uploads wait for reconnection. A local stop takes effect immediately.
