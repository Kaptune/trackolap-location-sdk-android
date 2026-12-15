# Connect your Android app and backend

[Quick start](../README.md) · [Permissions and status](permissions.md)

The Android SDK creates an installation identity. Your backend authenticates the user and requests authorization from TrackOlap. A copy of the SDK alone cannot authorize a device.

## 1. Install the sandbox SDK

Download the [Maven ZIP](https://github.com/Kaptune/trackolap-location-sdk-android/releases/download/v1.0.2/location-sdk-1.0.2-maven.zip) and [SHA256SUMS](https://github.com/Kaptune/trackolap-location-sdk-android/releases/download/v1.0.2/SHA256SUMS) from [GitHub Releases](https://github.com/Kaptune/trackolap-location-sdk-android/releases/tag/v1.0.2). This build connects only to the TrackOlap sandbox. Selecting production returns `UNCONFIGURED`. Sandbox sessions can send real device locations, so use a test account with consent.

From the download directory, verify the ZIP and unpack it into a new directory.

```sh
grep -F '  location-sdk-1.0.2-maven.zip' SHA256SUMS | shasum -a 256 -c - &&
  unzip location-sdk-1.0.2-maven.zip -d trackolap-1.0.2
```

Use the absolute path of `trackolap-1.0.2` for `-PtrackolapMavenDir`. It should contain `com/trackolap/android/location-sdk/1.0.2/`. The [standalone AAR](https://github.com/Kaptune/trackolap-location-sdk-android/releases/download/v1.0.2/location-sdk-1.0.2.aar) is for builds that manage dependencies separately. The Maven ZIP includes the same AAR, POM and Gradle module metadata. Use one installation method per build.

The Maven coordinate is `com.trackolap.android:location-sdk:1.0.2`. Keep the package directory intact so Gradle can resolve its dependency metadata. The sample [settings](../sample-android/settings.gradle) restrict this module to the supplied local repository. See [build.gradle](../sample-android/build.gradle) for the app dependency.

For an existing app, include the same exclusive repository configuration and add the dependency to your application module.

```groovy
dependencies {
    implementation 'com.trackolap.android:location-sdk:1.0.2'
}
```

Arrange sandbox approval for your actual application ID, signing certificate and distribution method. A local debug build and a Play-distributed build may have different signing certificates. Use a dedicated test account. Keep your private integration in your own repository.

## Sandbox registration

For approval, share the installed app name, exact package name, signing certificate SHA-256 and sandbox installation ID through your private onboarding channel. To obtain the last three fields without starting tracking, call `TrackOlapLocation.installation(applicationContext, TrackOlapLocation.Environment.SANDBOX)` on a worker thread. Use `packageName`, `certificateSha256` and `id` from the result. The two digests already use unpadded base64url. Re-enroll after a reinstall that creates a new installation key.

Version 1.0.2 requires no Play Integrity token, Cloud project number or debug/release flag. Remove the numeric argument from `start` and `PartnerSession.connect` when upgrading. Android Keystore request signing and server signature verification remain mandatory. Google Play services still provide fused location.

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
        return client.fetchLocationToken(installation, renew);
    }

    @Override public void revoke(TrackOlapLocation.Installation installation)
            throws IOException {
        client.revokeLocationSession(installation);
    }
};
return new PartnerSession(provider);
```

### Android responsibilities

- Send the installation's `id`, `publicKey`, `packageName`, `certificateSha256` and `environment` to your authenticated backend using the agreed enrollment format. The SDK provides these fields on the first token request.
- Return a short-lived installation-bound token. When `renew` is true, request a fresh token. Return `null` for an explicit denial and throw `IOException` for a temporary network failure.
- Keep credentials and location data out of logs. Use application-scoped callbacks so screen rotation cannot retain an old activity.

### Backend responsibilities

- Derive the user and organization from the authenticated session. Check that this user may enroll the installation and that the app, signing identity and environment are approved. Treat client-supplied fields as claims requiring verification.
- Use the private TrackOlap onboarding contract to enroll the installation and obtain or renew its scoped token. Keep service credentials on the server. Return only the mobile session data the app needs.
- Support idempotent revocation. Arrange durable retry for failures, including a way for the app to retry when the original request never reached your server.

## 3. Start and refresh

Call the lifecycle methods on the main thread from a visible screen after sign-in and user disclosure. Start once per session. The SDK supports one active identity per process.

```java
TrackOlapLocation.start(activity, TrackOlapLocation.Environment.SANDBOX,
        provider, listener);
```

The default flow uses SDK-managed permissions. [LocationDemo](../sample-android/src/sandbox/java/com/trackolap/example/location/LocationDemo.java) shows how to customize the notification and receive status updates. Wait for `TRACKING` before displaying an active state. A successful sign-in alone does not establish tracking.

The SDK rechecks on activity resume. Call `TrackOlapLocation.refresh(activity)` after your backend confirms a punch change or after your own permission flow. A refresh asks for current authorization. It does not record a punch.

## 4. Stop and change accounts

Call `TrackOlapLocation.logout()` when the user stops the session and before switching users or environments. Keep the original user's revocation path available until the callback completes. Wait for the logout result before starting another session.

- `STOPPED` indicates that logout completed.
- `REVOCATION_PENDING` means local tracking has stopped and server revocation still needs attention. Retry for the original installation.
- `DATA_ERROR` during logout requires investigation before reusing local state.

Check the [device test checklist](permissions.md#device-test-checklist) before requesting production access. The sample always selects the sandbox.
