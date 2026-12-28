# Permissions and tracking status

[Android setup](integration.md) · [Framework API](frameworks.md#api)

Preview mode uses simulated data. In sandbox mode, explain what your app collects, who receives it, when it can be sent and how to stop. Show users their tracking status and a stop button inside the app.

## Consent and Android prompts

Turn on Android Location and allow precise location and notifications, including the tracking notification channel. GPS-only tracking requires GPS. When enabled for your account, Start and Stop can also use fused location. On Android 10 and later it also requires **Allow all the time**. The SDK declares background location in its manifest. Review your app’s disclosure and distribution requirements before upgrading.

In the default `SDK_MANAGED` mode, call this from a visible screen and wait for `READY`. The SDK requests background access separately. On Android 11 and later, follow the prompt to open the app’s location settings.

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

**No thanks** blocks tracking in both permission modes until a successful review or logout. Closing a system prompt after agreeing lets the user finish later.

With `HOST_MANAGED`, your app handles disclosure, consent and permissions. Explain how Start and Stop use precise location from GPS or, when enabled, fused location. Include background use, restart recovery, offline collection, later uploads and device, app, network and settings diagnostics. Explain any motion, signal or direction data, approximate location updates, one-time checks and simulated location reporting you enable. Recheck permissions when returning from settings.

## Battery settings

After the required permissions, `SDK_MANAGED` may offer battery guidance if Android or the phone manufacturer limits background activity. Choose **Open settings** to review the app’s battery options or **Continue** to keep the current settings. The SDK rechecks permissions on return and can report `READY` with battery optimization enabled.

If a screen change interrupts the warning, it can appear again when the app resumes. Once the user responds, the SDK skips unchanged advice. In `HOST_MANAGED`, your app decides when to offer guidance.

| Optional Android call | Result |
| --- | --- |
| `TrackOlapLocation.backgroundRestrictionStatus(context)` | `RESTRICTED`, `NOT_RESTRICTED` or `UNKNOWN` |
| `TrackOlapLocation.batteryStatus(context)` | `OPTIMIZED`, `EXEMPT` or `UNKNOWN` |
| `TrackOlapLocation.showBatteryGuidance(activity)` | Open guidance from a visible screen when the user asks for help. |

Use `Listener.onBackgroundStatusChanged(restriction, battery)` to receive updates. These checks are advisory. Manufacturer settings such as Autostart may also affect tracking.

## Ongoing notification

The SDK shows a foreground service notification while tracking. Tracking can continue when the app is minimized. A paused notification means collection has paused. Blocking notifications pauses tracking.

Stop immediately ends local tracking. To confirm OUT, keep the app visible with precise location enabled. Check the confirmed state if no fix is available. OUT can still work if background or notification access was revoked.

## Session status

Call `init` before `startTracking`. IN alone cannot confirm GPS readiness. Read `onStatus` on Android or `status()` in a framework app.

| Status | Meaning or next step |
| --- | --- |
| `CONNECTING`, `RETRYING` | Wait for the connection. |
| `TRACKING` | The SDK has accepted a location. |
| `OFFLINE_TRACKING` | Locations can be saved for later delivery. |
| `STATIONARY`, `WAITING_FOR_FIX` | Sampling has slowed or the SDK is waiting for a reading. |
| `STARTING` | Start is in progress. Wait before tapping again. |
| `WAITING_FOR_GPS` | Keep the screen open while Start or Stop gets a fresh location. |
| `GPS_ACQUIRED` | A location met the accuracy requirement. |
| `CONFIRMING_START` | Wait for the server to confirm IN. |
| `START_CONFIRMED` | The server confirmed IN. Watch for `TRACKING` to confirm location collection. |
| `START_TIMEOUT` | Check the latest verified IN/OUT state before retrying. |
| `GPS_FIX_UNAVAILABLE` | Move to an area with a clear GPS signal and retry the action. |
| `BACKGROUND_LOCATION_REQUIRED` | Allow location all the time in app permissions. |
| `PAUSED` | Check IN/OUT and access. After a local stop, use `startTracking` to resume. |
| `PERMISSION_REQUIRED`, `LOCATION_DISABLED`, `NOTIFICATIONS_DISABLED` | Offer permission review or settings. |
| `IN_OUT_UNCONFIRMED` | Check the server state before retrying Start or Stop. |
| `FOREGROUND_REQUIRED` | Bring the app to the foreground and refresh. |
| `UNCONFIGURED`, `SESSION_DENIED`, `DISABLED` | Check the sandbox build, sign-in and account access. |
| `SECURITY_ERROR`, `SERVICE_ERROR`, `DATA_ERROR` | Contact support with the status, SDK version and Android version. Omit credentials and location data. |
| `STOPPED`, `REVOCATION_PENDING` | Follow the [sign-out steps](integration.md#4-stop-and-change-accounts). |

## Device test checklist

Try permission denial and retry, minimizing the app, losing connectivity and reopening after a local stop. On shared devices, verify logout before signing in as another user.
