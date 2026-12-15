# Connect your Android app and backend

[Quick start](../README.md) · [Customer onboarding](onboarding.md) · [Permissions and status](permissions.md)

The Android SDK creates an installation identity. Your backend authenticates the user and requests authorization from TrackOlap. A copy of the SDK alone cannot authorize a device.

## 1. Install the sandbox SDK

Download the [Maven ZIP](https://github.com/Kaptune/trackolap-location-sdk-android/releases/download/v1.0.6/location-sdk-1.0.6-maven.zip) and [SHA256SUMS](https://github.com/Kaptune/trackolap-location-sdk-android/releases/download/v1.0.6/SHA256SUMS) from [GitHub Releases](https://github.com/Kaptune/trackolap-location-sdk-android/releases/tag/v1.0.6). This build connects only to the TrackOlap sandbox. Selecting production returns `UNCONFIGURED`. Sandbox sessions can send real device locations, so use a test account with consent.

From the download directory, verify the ZIP and unpack it into a new directory.

```sh
grep -F '  location-sdk-1.0.6-maven.zip' SHA256SUMS | shasum -a 256 -c - &&
  unzip location-sdk-1.0.6-maven.zip -d trackolap-1.0.6
```

Use the absolute path of `trackolap-1.0.6` for `-PtrackolapMavenDir`. It should contain `com/trackolap/android/location-sdk/1.0.6/`. The [standalone AAR](https://github.com/Kaptune/trackolap-location-sdk-android/releases/download/v1.0.6/location-sdk-1.0.6.aar) is for builds that manage dependencies separately. The Maven ZIP includes the same AAR, POM and Gradle module metadata. Use one installation method per build.

The Maven coordinate is `com.trackolap.android:location-sdk:1.0.6`. Keep the package directory intact so Gradle can resolve its dependency metadata. The sample [settings](../sample-android/settings.gradle) restrict this module to the supplied local repository. See [build.gradle](../sample-android/build.gradle) for the app dependency.

For an existing app, include the same exclusive repository configuration and add the dependency to your application module.

```groovy
dependencies {
    implementation 'com.trackolap.android:location-sdk:1.0.6'
}
```

## Sandbox registration

1. Sign in to the [Partner SDK portal](https://local.trackwick.com/manager/admin/organization/partner-sdk/list) with your DEV account and create an application.
2. Register the app name, exact Android package name (`applicationId`, including any suffix) and signing certificate SHA-256 for the build you will test. Local and Play-distributed builds may use different signing certificates.
3. After the user signs in to your app, send `installation.toJson()` to your authenticated backend through the [session provider](#2-connect-the-signed-in-user). Your backend enrolls the installation when it [creates the sandbox session](onboarding.md#create-a-session). There is no separate manual device approval step.

To check the values before starting tracking, call `TrackOlapLocation.installation(applicationContext, TrackOlapLocation.Environment.SANDBOX)` on a worker thread. The result includes `packageName`, `certificateSha256` (unpadded base64url) and the installation ID (`id`). Reinstalling the app can generate a new installation ID. Always send the current installation details at sign-in.

The SDK reads the package name automatically. There is no separate `appId` argument to `init()`. Your backend supplies `customerId` in the `tlp-cid` header and uses `S2S_BASE_URL` for TrackOlap session calls. See [where each value goes](onboarding.md#where-each-value-goes).

Use a dedicated test account. Keep your private integration in your own repository.

Version 1.0.6 requires no Play Integrity token, Cloud project number or debug/release flag. Use `init` in place of `start` and omit the old numeric argument. The published Android `start` overloads remain deprecated aliases. Android Keystore request signing and server signature verification remain mandatory. Google Play services still provide fused location.

## 2. Connect the signed-in user

Implement [PartnerSession.forSignedInUser()](../sample-android/src/sandbox/java/com/trackolap/example/location/PartnerSession.java) in your private copy. Return `null` while signed out. After sign-in, return a `PartnerSession` with a provider scoped to that user.

The following adapter assumes your app supplies an authenticated backend client called `client`. Its methods represent your own API. Both provider callbacks run on an SDK worker thread.

```java
import com.trackolap.sdk.location.TrackOlapLocation;
import java.io.IOException;

// Inside forSignedInUser(), after obtaining the signed-in client
TrackOlapLocation.SessionProvider provider = new TrackOlapLocation.SessionProvider() {
    @Override public String accessToken(TrackOlapLocation.Installation installation,
                                        boolean renew) throws IOException {
        return client.fetchLocationToken(installation.toJson(), renew);
    }

    @Override public void revoke(TrackOlapLocation.Installation installation)
            throws IOException {
        client.revokeLocationSession(installation);
    }
};
return new PartnerSession(provider);
```

### Android responsibilities

- Send the installation JSON and `renew` flag to your authenticated backend. Use `installation.toJson()` to include `installation.sdkVersion`. The JSON contains `id`, `publicKey`, `packageName`, `certificateSha256`, `environment` and `sdkVersion`. If your client expects an object, parse the JSON once before embedding it in a request.
- The SDK automatically requests [token renewal](onboarding.md#automatic-token-renewal) while running. You do not need a refresh timer or user action.
- Return a short-lived installation-bound token. When `renew` is true, request a fresh token. Return `null` for an explicit denial and throw `IOException` for a temporary network failure.
- Keep credentials and location data out of logs. Use application-scoped callbacks so screen rotation cannot retain an old activity.

### Backend responsibilities

- Derive the user and organization from the authenticated session. Check that this user may enroll the installation and that the app, signing identity and environment match the registration. Treat client-supplied fields as claims requiring verification.
- Follow the [server configuration](onboarding.md#configure-your-backend) and [session request example](onboarding.md#create-a-session) to enroll the installation. Keep the API key and refresh token on the server. Return only the access token and required expiry information to the app.
- Support idempotent revocation. Arrange durable retry for failures, including a way for the app to retry when the original request never reached your server.

## 3. Initialize and control tracking

After disclosure and sign-in, initialize once per session on the main thread from a visible activity. Repeated calls to `init()` leave the original provider, listener, settings, local stop, queue and heartbeat unchanged. Use `refresh(activity)` to revalidate. Keep your listener application-scoped. The SDK supports one identity at a time.

```java
TrackOlapLocation.Listener listener = new TrackOlapLocation.Listener() {
    @Override public void onStatus(TrackOlapLocation.Status status) {
        // Update your tracking UI. Only TRACKING confirms active location updates.
    }
    @Override public void onPunchStateChanged(TrackOlapLocation.PunchState state) {
        // Show IN, OUT, UNKNOWN or NOT_APPLICABLE (assets).
    }
};
TrackOlapLocation.init(activity, TrackOlapLocation.Environment.SANDBOX,
        provider, listener);
```

Initialization starts session validation and automatic heartbeats without sampling location. A verified, enabled heartbeat can start tracking immediately, including the first response after sign-in. Employees must be IN. Consent, location access and an eligible foreground start are required. [LocationDemo](../sample-android/src/sandbox/java/com/trackolap/example/location/LocationDemo.java) shows SDK-managed permissions and a custom notification.

Wire each call to its own user action on the main thread.

```java
// Start or resume button
startButton.setOnClickListener(v -> TrackOlapLocation.startTracking(activity));

// End tracking button
endButton.setOnClickListener(v -> TrackOlapLocation.endTracking());

// Optional refresh after the host backend confirms an attendance change
refreshButton.setOnClickListener(v -> TrackOlapLocation.refresh(activity));
```

- `startTracking(activity)` returns the last verified attendance immediately. The SDK rechecks authorization asynchronously. An OUT employee stays paused until an enabled IN heartbeat.
- `endTracking()` stops new location and alert collection. Heartbeats continue and authorized pending uploads can finish. During this session even an enabled heartbeat cannot undo the local stop until the app requests `startTracking(activity)` again.
- A server OUT or disabled switch pauses tracking. A later enabled IN can resume it unless the app explicitly stopped tracking. The SDK rechecks on resume. Android can delay polling in a suspended process. Reinitialize after process death.
- Use the host attendance workflow for punch changes. To display “Already IN”, read `TrackOlapLocation.punchState()` or handle `onPunchStateChanged`. Session and tracking calls never create attendance records.

### Pending uploads

With sandbox support for 1.0.6, previously saved locations and alerts can upload while the employee is OUT, after a local stop, or during a later punch. Each batch stays linked to its original employee, app installation and punch. Sending saved data never starts GPS or changes attendance. Explain delayed delivery in your disclosure.

After Android kills the process, call `init()` again from a visible activity after sign-in. Pending events survive process death. Delivery requires fresh server authorization, consent and location permission. The SDK can ask to send saved events separately while tracking is paused. Host-managed apps must cover this in their consent flow. If the server only supports current-punch uploads, older batches wait. Upgrading from 1.0.3 may require the server to identify the previous punch.

Use `endTracking()` for a local stop. Logout and disabled accounts clear pending data. Repeated HTTP 401 responses pause collection and retry with increasing delays. A denied renewal stops the session and preserves the queue. Check device time, access and server version support before signing out.

A historical batch rejected with `OUTSIDE_PUNCH` is deferred for 15 minutes, then retried with increasing delays up to one day. The SDK deletes that rejected batch on the first queue cleanup at least seven days after its first rejection. Newer rows and batches waiting for network access are unaffected.

### Location sampling

The server supplies the location interval in the signed heartbeat. There is no mobile interval setter. With the default settings the SDK requests high-accuracy updates every 30 seconds. After the first accepted fix, the SDK requires 20 metres of movement and allows up to 5% timing variation, capped at one second. A point at 29.5 seconds can qualify for a 30-second interval. Reported accuracy must be 40 metres or better. Android delivery can vary, and a stationary device may produce no new points.

Heartbeat polling defaults to 60 seconds. It checks authorization and settings independently of GPS. A changed interval takes effect on the next valid heartbeat. `refresh(activity)` checks the server and does not force a new GPS fix.

### Device alerts

While tracking, the SDK listens for power, shutdown, airplane mode, battery and location-provider changes. Avoid sending these a second time. The host may submit quick boot off/on (8/9) or network off/on (10/11) using `TrackOlapLocation.sendAlert(activityCode)`. A true result means submitted for background processing. Eligibility is checked again before storage.

Eligible alerts share the encrypted upload queue with location fixes. An alert may include the previous accepted fix from the current punch. It never requests a new location. Include these events in your disclosure and test only with authorized accounts.

## 4. Stop and change accounts

Use `endTracking()` to stop collection while staying signed in. **Logout deletes pending events and saved agreements across environments.** Call it on the main thread before switching employees.

- After `init()`, call `TrackOlapLocation.logout(context)`. The SDK requests revocation through the original provider and reports the result to the original listener.
- If the process restarted and `init()` has not run, use `TrackOlapLocation.logout(context, TrackOlapLocation.Environment.SANDBOX, provider, listener)` with the previous employee’s provider to request revocation. With an existing session, its original provider and listener still handle logout.
- Without a provider or initialized session, `logout(context)` schedules local cleanup only. Revoke the installation on your backend. Avoid plain `logout()` on shared phones because it can lose a cleanup request if the process exits before the SDK receives a context.

Keep the previous employee’s revocation path available and wait for the result when using a provider.

- `STOPPED` indicates that logout completed.
- `REVOCATION_PENDING` means local tracking has stopped and server revocation still needs attention. Retry for the original installation.
- `DATA_ERROR` during logout requires investigation before reusing local state.

Check the [device test checklist](permissions.md#device-test-checklist) before requesting production access. The sample always selects the sandbox.
