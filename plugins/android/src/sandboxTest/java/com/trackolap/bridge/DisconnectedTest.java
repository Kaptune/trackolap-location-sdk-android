package com.trackolap.bridge;

import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class DisconnectedTest implements LocationBridge.Reply {
    private String result;
    @Override public void success(String value) { result = value; }
    @Override public void error(String code) { result = "error:" + code; }

    @Test public void sandboxRequiresNativeSignInAndRejectsSimulation() {
        Engine engine = new Engine();
        engine.call(null, "mode", this);
        assertEquals("SANDBOX", result);
        engine.call(null, "init", this);
        assertEquals("error:SIGN_IN_REQUIRED", result);
        engine.call(null, "simulatePunch", this);
        assertEquals("error:PREVIEW_ONLY", result);
        engine.call(null, "status", this);
        assertEquals("IDLE", result);
        engine.call(null, "punchState", this);
        assertEquals("UNKNOWN", result);
        for (String action : new String[]{"startTracking", "endTracking", "refresh"}) {
            engine.call(null, action, this);
            assertEquals("error:NO_SESSION", result);
        }
        engine.call(null, "logout", this);
        assertEquals("error:FOREGROUND_REQUIRED", result);
        engine.alert(5, this);
        assertEquals("error:NO_SESSION", result);
    }
}
