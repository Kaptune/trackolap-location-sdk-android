# Android plugins for framework apps

[React Native](react-native.md) · [Angular + Capacitor](angular-capacitor.md) · [Flutter](flutter.md)

Each sample calls the same [Android library](../plugins/android). The bridge selects one engine at build time. The preview runs without the SDK. Sandbox builds use the [Maven ZIP from GitHub Releases](integration.md#1-install-the-sandbox-sdk). There is no JavaScript or Dart option to switch environments or override the server.

## API

The TypeScript methods return `Promise<string>`. Dart methods return `Future<String>`. Invoke them from the visible Android app. Other platforms are outside the scope of these samples.

| Call | Result |
| --- | --- |
| `mode()` | `PREVIEW` or `SANDBOX` |
| `status()` | Latest native state, initially `IDLE`. Read it again when returning to the screen. |
| `requestPermissions()` | User-initiated [permission review](permissions.md) or `SIMULATED` in preview |
| `init()` | Starts in `PAUSED` and OUT in preview. In sandbox returns `CONNECTING` and begins session validation and heartbeat. An enabled first heartbeat can start tracking. |
| `startTracking()` | Requests tracking and returns the current status. Check `status()` for the asynchronous result. Employees must be IN. |
| `endTracking()` | Stops local tracking and reports `PAUSED`. Keeps the session and heartbeat alive until logout. |
| `punchState()` | Latest verified attendance. Returns `IN`, `OUT`, `UNKNOWN` or `NOT_APPLICABLE`. |
| `sendAlert(code)` | Submits a [device alert](integration.md#device-alerts). Returns `SUBMITTED`, `UNAVAILABLE` or `SIMULATED`. Invalid codes reject with `INVALID_ALERT`. |
| `refresh()` | Requests revalidation after a confirmed punch change. Returns the current state while the SDK checks asynchronously. |
| `simulatePunch()` | Toggles simulated attendance. After a local stop, call `startTracking()` while IN to resume. Sandbox rejects it with `PREVIEW_ONLY`. |
| `logout()` | Ends the local session and clears the native sign-in binding. Check for `REVOCATION_PENDING` and `DATA_ERROR`. |

Use `init()` in place of the legacy `start()` alias. In preview, initialize and simulate punch-in before testing the local controls. None of the sandbox methods writes attendance.

The samples poll local status and attendance while visible. This reads a status string in memory. It never requests GPS coordinates or starts network refreshes. The native SDK handles tracking and the foreground notification independently of the framework UI.

Handle rejected calls using the error code. `SIGN_IN_REQUIRED` means no native user is connected. For `FOREGROUND_REQUIRED`, return to a visible activity. For `BUSY`, wait for the current action. Refresh only an existing session. Calling `init()` again returns the current status without resetting the session, attendance or local stop. [Pending uploads](integration.md#pending-uploads) can continue after collection stops.

## Connect a sandbox build

1. Follow [customer onboarding](onboarding.md) to configure `S2S_BASE_URL` and the customer ID on your backend. [Register the sandbox Android application](integration.md#sandbox-registration) with its exact package name and signing certificate. The preview app ID ends with `.preview`.
2. Follow the framework guide to supply the extracted Maven directory. With the package alone you can review permissions. Tracking requires an authenticated session.
3. Implement [SessionProvider](integration.md#2-connect-the-signed-in-user) in native Android code in your private app. Once the user signs in, call this on Android's main thread in the sandbox build only.

   ```java
   import com.trackolap.bridge.PartnerSession;

   // Inside your authenticated native sign-in callback
   PartnerSession.connect(provider);
   ```

4. Call `init()` once after disclosure and consent. Use `endTracking()` to pause locally and `startTracking()` to recheck authorization and resume. Display active tracking only when `status()` reports `TRACKING`. On terminal errors, log out before reconnecting. See [session status](permissions.md#session-status).
5. Await `logout()` before changing accounts. Before initialization, call it with an attached Android activity. Connect the previous employee’s native provider first if you need revocation through the SDK. Without a provider, a pre-init logout only schedules local cleanup and the host must revoke on its backend. Keep the original user's revocation path available until it completes. Handle [pending revocation](integration.md#4-stop-and-change-accounts). Reconnect after sign-in or process recreation.

Keep service credentials on the backend and session tokens in native code. The plugin API accepts no tokens, keys, URLs or user identifiers. If you use Capacitor, load trusted app content only in the WebView that has access to this plugin.

## Reuse the source

Keep the chosen plugin alongside `plugins/android`. Include the shared module in your Android settings and apply its repository script in the root build file, adjusting relative paths for your layout. The examples assume the Android root is two levels below the checkout root.

```groovy
// android/settings.gradle
include ':locationBridge'
project(':locationBridge').projectDir = file('../../plugins/android')
```

```groovy
// android/build.gradle
apply from: '../../plugins/android/repository.gradle'
```

Add `implementation project(':locationBridge')` to the app's dependencies for native sign-in. If your app centralizes repositories in settings, move the exclusive module repository into your settings as shown in [the native sample](../sample-android/settings.gradle). Keep the environment selection aligned across all modules.

To run the shared lifecycle test, use `gradle -p android :locationBridge:testDebugUnitTest` from a configured sample directory. Pass the sandbox property to run the disconnected sandbox test instead.
