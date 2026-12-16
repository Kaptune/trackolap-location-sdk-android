# Permissions and tracking status

[Android setup](integration.md) · [Framework API](frameworks.md#api)

Preview mode uses simulated data. In sandbox mode, explain what your app collects, who receives it, when it can be sent and how to stop. Show users their tracking status and a stop button inside the app.

## Consent and Android prompts

By default (`SDK_MANAGED`), the SDK asks for consent and Android permissions on a visible screen when tracking is authorized. Before requesting IN, call this from a button and wait for `READY`. If access is missing or Location is off, resolve the issue and call Start again.

```java
TrackOlapLocation.requestPermissions(activity, result -> {
    // Show the result and let the user choose the next step.
});
```

| Result | What to do |
| --- | --- |
| `READY` | Continue with [initialization](integration.md#3-initialize-and-control-tracking). |
| `DENIED`, `CANCELLED` | Respect the choice. Offer another review when requested. |
| `SETTINGS_REQUIRED`, `LOCATION_DISABLED`, `NOTIFICATIONS_DISABLED` | Offer the relevant Android settings. |
| `BUSY`, `NOT_DECLARED` | Wait for the current prompt or check your manifest. |

**No thanks** blocks tracking in both permission modes until a successful review or logout. Closing a system prompt after agreeing lets the user finish later. SDK-managed users review the updated disclosure once when upgrading from 1.0.6 or earlier.

With `HOST_MANAGED`, your app handles disclosure, consent and permissions. Include background use, restart recovery, offline collection and later uploads where enabled. Explain any motion, signal or direction data, approximate location updates, one-time checks and simulated location reporting you enable. Recheck permissions when returning from settings.

## Ongoing notification

The SDK shows a foreground service notification while tracking. Tracking can continue when the app is minimized. A paused notification means collection has paused. Notification visibility depends on Android settings. In SDK-managed mode, blocking notifications pauses tracking unless the user explicitly chooses **Continue anyway**.

Starting from a visible screen normally needs foreground location permission. For [automatic recovery](integration.md#optional-android-features) on Android 10+, declare and request background location separately if appropriate. See [Android background location guidance](https://developer.android.com/develop/sensors-and-location/location/permissions/background). Recovery needs visible notifications and Android may require the user to reopen the app.

## Session status

Call `init` before `startTracking`. IN alone cannot confirm GPS readiness. Read `onStatus` on Android or `status()` in a framework app.

| Status | Meaning or next step |
| --- | --- |
| `CONNECTING`, `RETRYING` | Wait for the connection. |
| `TRACKING` | The SDK has accepted a location. |
| `OFFLINE_TRACKING` | Locations can be saved for later delivery. |
| `STATIONARY`, `WAITING_FOR_FIX` | Sampling has slowed or the SDK is waiting for a reading. |
| `APPROXIMATE_LOCATION` | Explain why precise location may be needed. |
| `PAUSED` | Check IN/OUT and access. After a local stop, use `startTracking` to resume. |
| `PERMISSION_REQUIRED`, `LOCATION_DISABLED`, `NOTIFICATIONS_DISABLED` | Offer permission review or settings. |
| `IN_OUT_UNCONFIRMED` | Check the server state before retrying Start or Stop. |
| `FOREGROUND_REQUIRED` | Bring the app to the foreground and refresh. |
| `UNCONFIGURED`, `SESSION_DENIED`, `DISABLED` | Check the sandbox build, sign-in and account access. |
| `SECURITY_ERROR`, `SERVICE_ERROR`, `DATA_ERROR` | Contact support with the status, SDK version and Android version. Omit credentials and location data. |
| `STOPPED`, `REVOCATION_PENDING` | Follow the [sign-out steps](integration.md#4-stop-and-change-accounts). |

## Device test checklist

Try permission denial and retry, minimizing the app, losing connectivity and reopening after a local stop. On shared devices, verify logout before signing in as another user.
