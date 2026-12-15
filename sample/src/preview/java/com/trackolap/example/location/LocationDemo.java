package com.trackolap.example.location;

import android.app.Activity;

/** Simulates UI transitions only. This build has no location or network permissions. */
public final class LocationDemo extends DemoApplication {
    private int state = R.string.idle;

    @Override boolean sandbox() { return false; }

    @Override void render() {
        boolean active = state == R.string.active;
        boolean paused = state == R.string.paused;
        int label = active ? R.string.pause_preview : paused ? R.string.resume_preview : R.string.start_preview;
        show(getString(state), label, active || paused, false);
    }

    @Override void primary(Activity activity) {
        state = state == R.string.active ? R.string.paused : R.string.active;
        render();
    }

    @Override void stop() {
        state = R.string.stopped;
        render();
    }
}
