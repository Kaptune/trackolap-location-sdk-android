package com.trackolap.bridge;

import com.trackolap.sdk.location.TrackOlapLocation.SessionProvider;

/**
 * Call connect from native code after sign-in, on the main thread. Logout clears the binding.
 * Send installation.toJson() and renew to your server. The JSON includes sdkVersion.
 * Configure the customer ID and S2S_BASE_URL on your
 * backend as shown in docs/onboarding.md.
 */
public final class PartnerSession {
    final SessionProvider provider;
    static PartnerSession current;

    private PartnerSession(SessionProvider provider) {
        this.provider = provider;
    }

    public static void connect(SessionProvider provider) {
        if (android.os.Looper.myLooper() != android.os.Looper.getMainLooper()
                || current != null || provider == null) {
            throw new IllegalStateException("Check the user session and provider");
        }
        current = new PartnerSession(provider);
    }
}
