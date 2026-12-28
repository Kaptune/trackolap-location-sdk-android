# Android plugins

[React Native](react-native.md) · [Angular + Capacitor](angular-capacitor.md) · [Flutter](flutter.md)

Each sample runs in preview until you supply the [Maven package](integration.md#1-install-the-sandbox-sdk). The plugins support Android. Use native Android APIs for optional one-time location and area checks. See [restart recovery](#restart-recovery) for background setup.

## Connect a sandbox build

1. [Register your app](integration.md#sandbox-registration) and [configure your backend](onboarding.md).
2. Follow your framework guide above to build with the Maven package.
3. Implement [SessionProvider](integration.md#2-connect-the-signed-in-user) in native Android code. After sign-in, connect it on the main thread.

```java
import com.trackolap.bridge.PartnerSession;

// Inside your native sign-in callback
PartnerSession.connect(provider);
```

4. Call `requestPermissions()` and wait for `READY`, then call `init()` from a visible screen. Reconnect the provider after process recreation. Keep credentials out of JavaScript and Dart.
5. Await `logout()` before switching accounts. If sign-out happens before initialization, ensure your backend revokes the session.

## API

TypeScript methods return `Promise<string>`. Dart methods return `Future<String>`. These methods report local status. Check `punchState()` for confirmation. Keep the app visible while Start and Stop acquire a fresh location fix. See [permissions and status](permissions.md).

| Method | Purpose |
| --- | --- |
| `mode()` | Check for `PREVIEW` or `SANDBOX`. |
| `requestPermissions()` | Review [consent and permissions](permissions.md). |
| `init()` | Begin status checks. Tracking can start when authorized. |
| `startTracking()` | Request IN after reviewing permissions. |
| `endTracking()` | Stop collection and request OUT. [Saved events](integration.md#pending-uploads) may still sync. |
| `status()` | Read the current [tracking status](permissions.md#session-status). |
| `punchState()` | Read `IN`, `OUT`, `UNKNOWN` or `NOT_APPLICABLE`. |
| `recoveryStatus()` | Check whether the Android host implements recovery (`CONFIGURED` or `HOST_REQUIRED`). |
| `backgroundRestrictionStatus()` | Check whether Android restricts background activity (`RESTRICTED`, `NOT_RESTRICTED` or `UNKNOWN`). |
| `batteryStatus()` | Check battery optimization (`OPTIMIZED`, `EXEMPT` or `UNKNOWN`). |
| `showBatteryGuidance()` | Show optional battery guidance in response to a user action. |
| `refresh()` | Recheck IN/OUT without changing it. |
| `sendAlert(code)` | Submit a [device alert](integration.md#device-alerts). |
| `simulatePunch()` | Simulate a server state change in preview only. |
| `logout()` | [Sign out](integration.md#4-stop-and-change-accounts) and clear pending events. |

The permission review includes [optional battery guidance](permissions.md#battery-settings). The three background, battery and recovery status checks work while a dialog is open if the Android activity is still available. They return `SIMULATED` in preview mode.

For `SIGN_IN_REQUIRED`, connect your native provider. For `NO_SESSION`, call `init()` first. For `BUSY`, wait for the current action to finish.

## Restart recovery

For optional recovery after Android closes the process, implement [`PartnerSession.RecoveryHost`](../plugins/android/src/sandbox/java/com/trackolap/bridge/PartnerSession.java) on your Android `Application` in the sandbox build. Register it in the manifest. React Native apps can use the existing `MainApplication`.

In `restoreLocationProvider()`, check sign-in and consent in native storage before the framework starts. Return the same provider instance used by `PartnerSession.connect()` for that user, or `null` if unavailable. Keep network calls out of this callback. For offline recovery, implement `matchesOfflineOwner` to verify the customer, asset type, asset ID and consent. For device renewal, also check the session ID in `matchesSession`.

Call `init()` when the app becomes visible again. Android may require reopening after a force-stop. Battery optimization exemption is optional.

## Reuse the source

Keep your plugin beside [plugins/android](../plugins/android). Adjust the paths below to your project layout.

```groovy
// android/settings.gradle
include ':locationBridge'
project(':locationBridge').projectDir = file('../../plugins/android')

// android/build.gradle
apply from: '../../plugins/android/repository.gradle'

// android/app/build.gradle, inside dependencies
implementation project(':locationBridge')
```

If your project defines repositories in settings, follow the [native sample](../sample-android/settings.gradle). For Capacitor, load only trusted app content in the WebView.
