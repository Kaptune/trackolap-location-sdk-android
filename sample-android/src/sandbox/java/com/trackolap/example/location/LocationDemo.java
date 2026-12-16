package com.trackolap.example.location;

import android.app.Activity;

import com.trackolap.sdk.location.TrackOlapLocation;
import com.trackolap.sdk.location.TrackOlapLocation.Status;

/** This source set compiles only when the partner supplies the SDK Maven directory. */
public final class LocationDemo extends DemoApplication implements TrackOlapLocation.Listener {
    private boolean sessionOpen;
    private boolean busy;
    private boolean needsLogout;
    private String message;

    @Override boolean sandbox() { return true; }

    @Override void render() {
        String status = message == null ? getString(R.string.idle) : message;
        if (sessionOpen) status = getString(R.string.attendance, status, TrackOlapLocation.punchState().name());
        show(status, sessionOpen ? R.string.refresh : R.string.initialize, sessionOpen, busy || needsLogout);
    }

    @Override void review(Activity activity) {
        if (busy) return;
        busy = true;
        render();
        TrackOlapLocation.requestPermissions(activity, result -> {
            busy = false;
            message = getString(R.string.permission_result, result.name());
            render();
        });
    }

    @Override void primary(Activity activity) {
        if (busy) return;
        if (sessionOpen) {
            TrackOlapLocation.refresh(activity);
            return;
        }
        PartnerSession session = PartnerSession.forSignedInUser();
        if (session == null) {
            message = getString(R.string.needs_sign_in);
            render();
            return;
        }
        TrackOlapLocation.NotificationConfig notification = new TrackOlapLocation.NotificationConfig(
                getString(R.string.notification_title), getString(R.string.notification_text),
                R.drawable.ic_pin, MainActivity.class);
        message = getString(R.string.starting);
        TrackOlapLocation.init(activity, TrackOlapLocation.Environment.SANDBOX,
                session.provider, this,
                TrackOlapLocation.PermissionMode.SDK_MANAGED, notification);
        sessionOpen = true;
        render();
    }

    @Override void startTracking(Activity activity) {
        if (sessionOpen && !busy && !needsLogout) TrackOlapLocation.startTracking(activity);
    }

    @Override void endTracking() {
        if (sessionOpen) TrackOlapLocation.stopTracking();
    }

    @Override public void onPunchStateChanged(TrackOlapLocation.PunchState state) {
        render();
    }

    @Override void logout() {
        if (!sessionOpen) return;
        sessionOpen = false;
        needsLogout = false;
        message = getString(R.string.finishing);
        TrackOlapLocation.logout(this);
        busy = true;
        render();
    }

    @Override public void onStatus(Status status) {
        if (!sessionOpen) {
            busy = false;
        } else {
            switch (status) {
                case UNCONFIGURED:
                case SESSION_DENIED:
                case SECURITY_ERROR:
                case DISABLED:
                case DATA_ERROR:
                    // End this session before trying a fresh sign-in.
                    needsLogout = true;
                    break;
                default:
                    break;
            }
        }
        message = status.name().replace('_', ' ');
        render();
    }
}
