package com.trackolap.bridge;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;

/** The adapters exchange status names only. Never retain the activity or a JS runtime here. */
public final class LocationBridge {
    public interface Reply {
        void success(String result);
        void error(String code);
    }

    private static final Engine engine = new Engine();

    private LocationBridge() {}

    public static void call(Activity activity, String method, Reply reply) {
        new Handler(Looper.getMainLooper()).post(() -> {
            if ((method.equals("start") || method.equals("requestPermissions") || method.equals("refresh"))
                    && (activity == null || activity.isFinishing() || activity.isDestroyed()
                        || !activity.hasWindowFocus())) {
                reply.error("FOREGROUND_REQUIRED");
                return;
            }
            try {
                engine.call(activity, method, reply);
            } catch (RuntimeException failure) {
                reply.error("NATIVE_ERROR");
            }
        });
    }
}
