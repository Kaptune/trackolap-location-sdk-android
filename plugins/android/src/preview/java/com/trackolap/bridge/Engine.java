package com.trackolap.bridge;

import android.app.Activity;

/** No SDK dependency, location access or backend calls in preview builds. */
final class Engine {
    private String status = "IDLE";

    void call(Activity activity, String method, LocationBridge.Reply reply) {
        switch (method) {
            case "mode": reply.success("PREVIEW"); return;
            case "requestPermissions": reply.success("SIMULATED"); return;
            case "start":
                if (active()) { reply.error("ALREADY_STARTED"); return; }
                status = "TRACKING";
                break;
            case "simulatePunch":
                if (!active()) { reply.error("NO_SESSION"); return; }
                status = status.equals("TRACKING") ? "PAUSED" : "TRACKING";
                break;
            case "refresh":
                if (!active()) { reply.error("NO_SESSION"); return; }
                break;
            case "logout": status = "STOPPED"; break;
            case "status": break;
            default: reply.error("UNKNOWN_METHOD"); return;
        }
        reply.success(status);
    }

    private boolean active() {
        return status.equals("TRACKING") || status.equals("PAUSED");
    }
}
