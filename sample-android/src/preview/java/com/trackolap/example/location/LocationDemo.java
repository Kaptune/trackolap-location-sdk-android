package com.trackolap.example.location;

import android.app.Activity;

/** Simulates UI transitions only. This build has no location or network permissions. */
public final class LocationDemo extends DemoApplication {
    private boolean open, in, signedOut;

    @Override boolean sandbox() { return false; }

    @Override void render() {
        if (!open) {
            show(getString(signedOut ? R.string.stopped : R.string.idle), R.string.initialize, false, false);
            return;
        }
        String status = getString(in ? R.string.active : R.string.paused);
        show(getString(R.string.attendance, status, in ? "IN" : "OUT"),
                in ? R.string.pause_preview : R.string.resume_preview, true, false);
    }

    @Override void primary(Activity activity) {
        if (!open) open = true;
        else in = !in;
        render();
    }

    @Override void startTracking(Activity activity) {
        in = true;
        render();
    }

    @Override void endTracking() {
        in = false;
        render();
    }

    @Override void logout() {
        open = in = false;
        signedOut = true;
        render();
    }
}
