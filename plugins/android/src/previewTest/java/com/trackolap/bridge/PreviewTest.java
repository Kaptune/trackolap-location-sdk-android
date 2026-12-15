package com.trackolap.bridge;

import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class PreviewTest implements LocationBridge.Reply {
    private final Engine engine = new Engine();
    private String result;

    @Override public void success(String value) { result = value; }
    @Override public void error(String code) { result = "error:" + code; }

    private String invoke(String method) {
        result = null;
        engine.call(null, method, this);
        return result;
    }

    @Test public void lifecycle() {
        assertEquals("PREVIEW", invoke("mode"));
        assertEquals("SIMULATED", invoke("requestPermissions"));
        assertEquals("IDLE", invoke("status"));
        assertEquals("TRACKING", invoke("start"));
        assertEquals("error:ALREADY_STARTED", invoke("start"));
        assertEquals("PAUSED", invoke("simulatePunch"));
        assertEquals("PAUSED", invoke("refresh"));
        assertEquals("TRACKING", invoke("simulatePunch"));
        assertEquals("STOPPED", invoke("logout"));
        assertEquals("error:NO_SESSION", invoke("refresh"));
        assertEquals("error:NO_SESSION", invoke("simulatePunch"));
        assertEquals("STOPPED", invoke("status"));
    }
}
