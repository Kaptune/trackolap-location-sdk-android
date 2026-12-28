package com.trackolap.bridge;

import android.app.Activity;
import com.trackolap.sdk.location.TrackOlapLocation;

/** Process scoped. The SDK owns the foreground service and the session callback. */
final class Engine {
    private String status = "IDLE";
    private boolean open;
    private boolean reviewing;
    private LocationBridge.Reply logoutReply;

    boolean signingOut() { return logoutReply != null; }

    boolean active() { return open && logoutReply == null; }

    void alert(int code, LocationBridge.Reply reply) {
        if (!open || logoutReply != null) { reply.error("NO_SESSION"); return; }
        reply.success(TrackOlapLocation.sendAlert(code) ? "SUBMITTED" : "UNAVAILABLE");
    }

    void call(Activity activity, String method, LocationBridge.Reply reply) {
        switch (method) {
            case "recoveryStatus":
                reply.success(activity.getApplication() instanceof TrackOlapLocation.RecoveryProvider
                        ? "CONFIGURED" : "HOST_REQUIRED");
                return;
            case "batteryStatus":
                reply.success(TrackOlapLocation.batteryStatus(activity).name());
                return;
            case "backgroundRestrictionStatus":
                reply.success(TrackOlapLocation.backgroundRestrictionStatus(activity).name());
                return;
            case "showBatteryGuidance":
                if (reviewing || signingOut()) { reply.error("BUSY"); return; }
                TrackOlapLocation.showBatteryGuidance(activity);
                reply.success("SHOWN");
                return;
            case "mode": reply.success("SANDBOX"); return;
            case "punchState": reply.success(PartnerSession.current != null ? TrackOlapLocation.punchState().name() : "UNKNOWN"); return;
            case "endTracking":
                if (!open) { reply.error("NO_SESSION"); return; }
                if (logoutReply != null) { reply.error("BUSY"); return; }
                TrackOlapLocation.stopTracking();
                status = "PAUSED";
                reply.success(status);
                return;
            case "status": reply.success(status); return;
            case "simulatePunch": reply.error("PREVIEW_ONLY"); return;
            case "logout":
                if (logoutReply != null) { reply.error("BUSY"); return; }
                if (!open && activity == null) { reply.error("FOREGROUND_REQUIRED"); return; }
                PartnerSession previous = PartnerSession.current;
                PartnerSession.current = null;
                if (open || previous != null) {
                    status = "STOPPING";
                    logoutReply = reply;
                    if (!open) {
                        TrackOlapLocation.logout(activity, TrackOlapLocation.Environment.SANDBOX,
                                previous.provider, this::update);
                    } else if (activity != null) {
                        TrackOlapLocation.logout(activity);
                    } else {
                        // A session initialized in this process already holds its app context.
                        TrackOlapLocation.logout();
                    }
                } else {
                    // No native provider after a cold start. The host must revoke on its backend.
                    TrackOlapLocation.logout(activity);
                    status = "STOPPED";
                    reply.success(status);
                }
                return;
        }
        if (method.equals("init") && active() && (reviewing || activity == null
                || activity.isFinishing() || activity.isDestroyed() || !activity.hasWindowFocus())) {
            reply.success(status);
            return;
        }
        if (reviewing || logoutReply != null) { reply.error("BUSY"); return; }
        switch (method) {
            case "requestPermissions":
                reviewing = true;
                try {
                    TrackOlapLocation.requestPermissions(activity, result -> {
                        reviewing = false;
                        reply.success(result.name());
                    });
                } catch (RuntimeException failure) {
                    reviewing = false;
                    throw failure;
                }
                return;
            case "init":
                PartnerSession user = PartnerSession.current;
                if (user == null) { reply.error("SIGN_IN_REQUIRED"); return; }
                // Let the SDK reattach the visible host to a recovered run, or replace
                // a failed background attempt. A live session keeps the same provider.
                TrackOlapLocation.init(activity, TrackOlapLocation.Environment.SANDBOX,
                        user.provider, this::update);
                if (!open && !status.equals("TRACKING") && !status.equals("OFFLINE_TRACKING")
                        && !status.equals("STATIONARY")) status = "CONNECTING";
                open = true;
                break;
            case "startTracking":
                if (!open) { reply.error("NO_SESSION"); return; }
                TrackOlapLocation.startTracking(activity);
                break;
            case "refresh":
                if (!open) { reply.error("NO_SESSION"); return; }
                TrackOlapLocation.refresh(activity);
                break;
            default: reply.error("UNKNOWN_METHOD"); return;
        }
        reply.success(status);
    }

    void update(TrackOlapLocation.Status event) {
        if (signingOut() && event != TrackOlapLocation.Status.STOPPED
                && event != TrackOlapLocation.Status.REVOCATION_PENDING
                && event != TrackOlapLocation.Status.DATA_ERROR) return;
        status = event.name();
        switch (event) {
            case SESSION_DENIED:
            case DISABLED:
            case SECURITY_ERROR:
            case DATA_ERROR:
            case UNCONFIGURED:
                open = false;
                break;
            default: break;
        }
        if (logoutReply != null) {
            LocationBridge.Reply reply = logoutReply;
            logoutReply = null;
            open = false;
            reply.success(status);
        }
    }
}
