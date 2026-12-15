package com.trackolap.example.location;

import android.app.Activity;
import android.app.Application;

/** One session per process. Only the visible screen receives UI updates. */
abstract class DemoApplication extends Application {
    private MainActivity screen;

    final void bind(MainActivity activity) {
        screen = activity;
        render();
    }

    final void unbind(MainActivity activity) {
        if (screen == activity) screen = null;
    }

    final void show(String message, int action, boolean running, boolean busy) {
        if (screen != null) screen.display(message, action, running, busy);
    }

    abstract boolean sandbox();
    abstract void render();
    abstract void primary(Activity activity);
    abstract void startTracking(Activity activity);
    abstract void endTracking();
    abstract void logout();
    void review(Activity activity) {}
}
