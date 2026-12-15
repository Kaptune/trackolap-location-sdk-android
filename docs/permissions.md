# Permissions and tracking status

[Quick start](../README.md) · [Integration guide](integration.md)

The preview requests no permissions. The following behavior applies when the SDK is present.

## What happens when the app calls `startTracking()`?

Call `init()` first. On Android, `startTracking(activity)` immediately returns the latest attendance state. Before initialization it returns `UNKNOWN` and starts nothing. An IN result alone does not confirm tracking. Wait for `onStatus(TRACKING)`. The framework plugins return a status string and reject a start before initialization with `NO_SESSION`.

While OUT, the SDK waits for an authorized IN heartbeat. With an enabled grant, the default permission flow can open on a visible screen. If the user declines, GPS stays off and the listener receives `PERMISSION_REQUIRED`. Offer a user-initiated retry with `requestPermissions`. A duplicate `init()` leaves the decision unchanged. Host-managed integrations provide their own prompts.

## Consent and Android prompts

Explain who receives locations, when tracking is active, how to stop collection and when saved locations and alerts may upload after a shift. If the app restarts while OUT, the SDK can ask to send saved events. Agreeing to this request does not authorize new location collection. Let the user choose when to begin. In the default `SDK_MANAGED` mode the SDK presents its permission flow when an authorized session needs it. To review permissions first or retry after a denial, call this from a user action on a visible activity.

```java
TrackOlapLocation.requestPermissions(activity, result -> {
    // Display the result. Wait for this callback before calling init().
});
```

- `READY` means the permission check passed. Starting a session still requires user authorization from the backend.
- For `DENIED`, `CANCELLED` or `SETTINGS_REQUIRED`, respect the choice. Offer a user-initiated retry or a link to app settings.
- For `LOCATION_DISABLED`, ask the user to enable device location. For `NOTIFICATIONS_DISABLED`, offer notification settings and explain how the user can check tracking in the app.
- For `BUSY`, wait for the current request. For `NOT_DECLARED`, check the merged manifest.

With SDK-managed permissions, consent is remembered for the same customer, installation, subject and disclosure across process restarts. Call [`logout(context)`](integration.md#4-stop-and-change-accounts) before switching employees to clear that choice. Android permissions are still checked. If consent is missing and saved uploads are eligible while OUT, the SDK can ask separately to send those events.

Only **No thanks** on the disclosure saves an explicit refusal. It continues to block tracking in either permission mode until a successful review or logout. Agreeing and then closing a settings prompt or denying an Android permission allows another review after the missing setting changes or on the next launch. A request from a closing screen returns `CANCELLED` without disturbing active tracking. Upgrading from 1.0.5 requires one fresh SDK-managed review.

The SDK declares coarse and fine location, foreground service permissions, notifications and internet access. Users can choose approximate location. Reduced accuracy can affect which readings are accepted.

Choose `PermissionMode.HOST_MANAGED` only if your app handles disclosure, consent and permissions itself. Check grants again when the user returns from settings, then refresh the session.

The default manifest omits `ACCESS_BACKGROUND_LOCATION`. Starting a location foreground service while the app is visible lets an authorized session continue when the user minimizes the app. If a separate feature genuinely requires background access, review [Android's background location guidance](https://developer.android.com/develop/sensors-and-location/location/permissions/background), declare the permission in the host and request it separately using `requestBackgroundLocation(activity, reason, callback)` after foreground permission.

## Ongoing notification

During active tracking the SDK runs its own Android location foreground service and posts an ongoing notification. The host app does not need to create a service. OUT or `endTracking()` stops that service. Heartbeats, automatic token renewal and authorized uploads can continue while the process survives. After process death, call `init()` on a visible activity once sign-in is restored.

If an active session loses authorization due to expiry or token renewal, or location services are turned off, the SDK pauses sampling. The existing foreground service can wait up to seven days from the first pause with a paused notification where permitted. Collection stops when the signed authorization expires, within 15 minutes at most. The seven-day wait does not extend authorization. A fresh grant and enabled location services allow it to resume without reopening the app. When the service has stopped, Android may require a visible activity to start it again. See [Android foreground service restrictions](https://developer.android.com/develop/background-work/services/fgs/restrictions-bg-start).

The sandbox supplies its own title, text, icon and tap destination through [NotificationConfig](../sample-android/src/sandbox/java/com/trackolap/example/location/LocationDemo.java). Tapping the notification returns to the app. Employees see IN while tracking. A separate paused notification can show IN or OUT while signed attendance remains valid. An IN employee can be paused locally. The SDK removes the attendance notice on expiry or logout while running. Android 7 may retain a paused notice after process death.

In SDK-managed mode, blocking notifications pauses tracking unless the employee explicitly chooses **Continue anyway**. Restoring notifications allows an authorized session to resume on return to the app or a heartbeat. A later **No thanks** still blocks tracking. Once the SDK observes notifications enabled, any earlier **Continue anyway** choice expires.

Visibility depends on Android and user settings. On [Android 13 and later](https://developer.android.com/develop/ui/compose/notifications/notification-permission), users can deny the notification permission. The SDK explains the consequences and allows an explicit choice to continue. The system may show the service only in Task Manager. [Android 14](https://developer.android.com/about/versions/14/behavior-changes-all#non-dismissable-notifications) also allows users to dismiss many ongoing notifications. Always show tracking status and a stop control inside your app.

## Session status

| Listener result | What to do |
| --- | --- |
| `CONNECTING`, `RETRYING` | Show connection progress. Keep the existing session. |
| `WAITING_FOR_FIX` | The provider is registered. Wait for a location that passes the signed filters. |
| `APPROXIMATE_LOCATION` | Approximate access may prevent fixes from meeting the accuracy limit. Explain the effect and offer a user-initiated precise location request. |
| `TRACKING` | At least one qualifying fix has entered the local queue. Keep the stop action available. Upload acknowledgement is separate. |
| `PAUSED` | Check attendance and authorization. After a local stop, call `startTracking(activity)` to resume. |
| `FOREGROUND_REQUIRED` | Return to a visible screen and refresh. |
| `PERMISSION_REQUIRED`, `LOCATION_DISABLED`, `NOTIFICATIONS_DISABLED` | Offer the relevant permission review or settings action. |
| `UNCONFIGURED` | Check whether the supplied package supports the selected environment. |
| `SESSION_DENIED`, `DISABLED` | Stop the session and verify access with your administrator. |
| `SECURITY_ERROR`, `DATA_ERROR`, `SERVICE_ERROR` | Stop and investigate. Share only the SDK version, Android version and sanitized status with support. |
| `STOPPED`, `REVOCATION_PENDING` | Follow the [logout handling steps](integration.md#4-stop-and-change-accounts). |

## Device test checklist

Use a [registered sandbox app](integration.md#sandbox-registration) and a test account with the user’s consent. The sandbox can transmit real locations.

1. Decline location access. Confirm that tracking stays off and review works when explicitly requested.
2. Grant location and notification access, then start an authorized session. Confirm the active status and tap the notification to return to the app.
3. Minimize the app. Verify behavior when notifications are blocked and when device location is disabled.
4. Confirm punch-out and punch-in on the backend. Refresh after each change and check the displayed state.
5. Sign out online, then repeat offline. Confirm local tracking stops and any pending revocation reaches the backend when connectivity returns.
