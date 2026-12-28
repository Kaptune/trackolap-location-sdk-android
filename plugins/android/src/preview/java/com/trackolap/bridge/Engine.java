package com.trackolap.bridge;

import android.app.Activity;

/** No SDK dependency, location access or backend calls in preview builds. */
final class Engine {
    private String status = "IDLE";

    private boolean in;

    void alert(int code, LocationBridge.Reply reply) {
        if (!active()) { reply.error("NO_SESSION"); return; }
        reply.success(status.equals("TRACKING") ? "SIMULATED" : "UNAVAILABLE");
    }

    void call(Activity activity, String method, LocationBridge.Reply reply) {
        switch (method) {
            case "mode": reply.success("PREVIEW"); return;
            case "batteryStatus":
            case "backgroundRestrictionStatus":
            case "recoveryStatus":
            case "showBatteryGuidance":
            case "requestPermissions": reply.success("SIMULATED"); return;
            case "punchState": reply.success(active() ? (in ? "IN" : "OUT") : "UNKNOWN"); return;
            case "init":
                if (active()) break;
                in = false;
                status = "PAUSED";
                break;
            case "startTracking":
            case "endTracking":
                if (!active()) { reply.error("NO_SESSION"); return; }
                in = method.equals("startTracking");
                status = in ? "TRACKING" : "PAUSED";
                break;
            case "simulatePunch":
                if (!active()) { reply.error("NO_SESSION"); return; }
                in = !in;
                status = in ? "TRACKING" : "PAUSED";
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

    boolean active() {
        return status.equals("TRACKING") || status.equals("PAUSED");
    }
}
