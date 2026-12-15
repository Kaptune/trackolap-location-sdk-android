package com.trackolap.example.location;

import com.trackolap.sdk.location.TrackOlapLocation;

/** Connect your own authenticated host session here. Never put a token in source code. */
final class PartnerSession {
    final TrackOlapLocation.SessionProvider provider;

    PartnerSession(TrackOlapLocation.SessionProvider provider) {
        this.provider = provider;
    }

    static PartnerSession forSignedInUser() {
        // Return a PartnerSession only after sign-in. See docs/integration.md for the provider contract.
        // Leaving this disconnected still lets you review the real SDK permission flow.
        return null;
    }
}
