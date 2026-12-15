package com.trackolap.bridge;

import com.trackolap.sdk.location.TrackOlapLocation.SessionProvider;

/** Call connect from native code after sign-in, on the main thread. Logout clears the binding. */
public final class PartnerSession {
    final long projectNumber;
    final SessionProvider provider;
    static PartnerSession current;

    private PartnerSession(long projectNumber, SessionProvider provider) {
        this.projectNumber = projectNumber;
        this.provider = provider;
    }

    public static void connect(long projectNumber, SessionProvider provider) {
        if (android.os.Looper.myLooper() != android.os.Looper.getMainLooper()
                || current != null || projectNumber < 0 || provider == null) {
            throw new IllegalStateException("Check the user session and project configuration");
        }
        current = new PartnerSession(projectNumber, provider);
    }
}
