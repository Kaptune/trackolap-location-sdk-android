package com.trackolap.bridge;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;

/** Only status values and numeric alert codes cross the bridge. Never retain the activity or a JS runtime here. */
public final class LocationBridge {
    public interface Reply {
        void success(String result);
        void error(String code);
    }

    static final Engine engine = new Engine();

    private LocationBridge() {}

    public static void call(Activity activity, String method, Reply reply) {
        call(activity, method, null, reply);
    }

    public static void call(Activity activity, String method, Number code, Reply reply) {
        new Handler(Looper.getMainLooper()).post(() -> {
            String action = method.equals("start") ? "init" : method;
            // A dialog may own window focus while the host activity is still available for reads.
            boolean needsFocus = (action.equals("init") && !engine.active()) || action.equals("startTracking")
                    || action.equals("showBatteryGuidance") || action.equals("requestPermissions")
                    || action.equals("refresh");
            boolean needsActivity = needsFocus || action.equals("batteryStatus")
                    || action.equals("backgroundRestrictionStatus") || action.equals("recoveryStatus");
            if (needsActivity
                    && (activity == null || activity.isFinishing() || activity.isDestroyed()
                        || (needsFocus && !activity.hasWindowFocus()))) {
                reply.error("FOREGROUND_REQUIRED");
                return;
            }
            try {
                if (action.equals("sendAlert")) {
                    if (code == null || code.doubleValue() != code.intValue()
                            || (code.intValue() != -4 && (code.intValue() < 1 || code.intValue() > 11))) {
                        reply.error("INVALID_ALERT");
                        return;
                    }
                    engine.alert(code.intValue(), reply);
                } else {
                    engine.call(activity, action, reply);
                }
            } catch (RuntimeException failure) {
                reply.error("NATIVE_ERROR");
            }
        });
    }
}
