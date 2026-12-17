package com.trackolap.bridge;

import com.trackolap.sdk.location.TrackOlapLocation.*;

/**
 * Call connect from native code after sign-in, on the main thread. Logout clears the binding.
 * Send installation.toJson() and renew to your server. The JSON includes sdkVersion.
 * Configure the customer ID and S2S_BASE_URL on your
 * backend as shown in docs/onboarding.md.
 */
public final class PartnerSession {
    /**
     * Implement on the Android Application. Called before the framework runtime is ready.
     * Resolve the signed-in user and current consent from native storage, without network
     * access. Return null if either is missing. Never restore a token from JS or Dart.
     */
    public interface RecoveryHost extends RecoveryProvider {
        SessionProvider restoreLocationProvider();

        @Override default RecoverySession restoreTrackingSession(Environment environment) {
            if (environment != Environment.SANDBOX || LocationBridge.engine.signingOut()) return null;
            SessionProvider provider = restoreLocationProvider();
            if (provider == null) return null;
            if (current == null) connect(provider);
            if (current.provider != provider) return null;
            return new RecoverySession(provider, LocationBridge.engine::update, PermissionMode.SDK_MANAGED, null);
        }
    }

    final SessionProvider provider;
    static PartnerSession current;

    private PartnerSession(SessionProvider provider) {
        this.provider = provider;
    }

    public static void connect(SessionProvider provider) {
        if (android.os.Looper.myLooper() != android.os.Looper.getMainLooper()
                || provider == null || LocationBridge.engine.signingOut()
                || (current != null && current.provider != provider)) {
            throw new IllegalStateException("Check the user session and provider");
        }
        current = new PartnerSession(provider);
    }
}
