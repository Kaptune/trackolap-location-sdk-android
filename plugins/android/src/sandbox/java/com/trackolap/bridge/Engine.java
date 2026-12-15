package com.trackolap.bridge;

import android.app.Activity;
import com.trackolap.sdk.location.TrackOlapLocation;

/** Process scoped. The SDK owns the foreground service and the session callback. */
final class Engine {
    private String status = "IDLE";
    private boolean open;
    private boolean reviewing;
    private LocationBridge.Reply logoutReply;

    boolean active() { return open && logoutReply == null; }

    void alert(int code, LocationBridge.Reply reply) {
        if (!open || logoutReply != null) { reply.error("NO_SESSION"); return; }
        reply.success(TrackOlapLocation.sendAlert(code) ? "SUBMITTED" : "UNAVAILABLE");
    }

    void call(Activity activity, String method, LocationBridge.Reply reply) {
        switch (method) {
            case "mode": reply.success("SANDBOX"); return;
            case "punchState": reply.success(open ? TrackOlapLocation.punchState().name() : "UNKNOWN"); return;
            case "endTracking":
                if (!open) { reply.error("NO_SESSION"); return; }
                if (logoutReply != null) { reply.error("BUSY"); return; }
                TrackOlapLocation.endTracking();
                status = "PAUSED";
                reply.success(status);
                return;
            case "status": reply.success(status); return;
            case "simulatePunch": reply.error("PREVIEW_ONLY"); return;
            case "logout":
                if (logoutReply != null) { reply.error("BUSY"); return; }
                PartnerSession.current = null;
                if (open) {
                    status = "STOPPING";
                    logoutReply = reply;
                    TrackOlapLocation.logout();
                } else {
                    TrackOlapLocation.logout();
                    status = "STOPPED";
                    reply.success(status);
                }
                return;
        }
        if (method.equals("init") && active()) { reply.success(status); return; }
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
                TrackOlapLocation.init(activity, TrackOlapLocation.Environment.SANDBOX,
                        user.provider, this::update);
                open = true;
                status = "CONNECTING";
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

    private void update(TrackOlapLocation.Status event) {
        status = event.name();
        if (logoutReply != null) {
            LocationBridge.Reply reply = logoutReply;
            logoutReply = null;
            open = false;
            reply.success(status);
        }
    }
}
