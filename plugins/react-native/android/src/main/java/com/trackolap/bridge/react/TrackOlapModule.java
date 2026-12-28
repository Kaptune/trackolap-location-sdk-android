package com.trackolap.bridge.react;

import com.facebook.react.bridge.Promise;
import com.facebook.react.bridge.ReactApplicationContext;
import com.trackolap.bridge.LocationBridge;

public final class TrackOlapModule extends NativeTrackOlapSpec {
    public static final String NAME = "TrackOlapLocation";

    public TrackOlapModule(ReactApplicationContext context) { super(context); }
    @Override public String getName() { return NAME; }

    private void invoke(String method, Promise promise) { invoke(method, null, promise); }

    private void invoke(String method, Number code, Promise promise) {
        LocationBridge.call(getReactApplicationContext().getCurrentActivity(), method, code, new LocationBridge.Reply() {
            public void success(String result) { promise.resolve(result); }
            public void error(String code) { promise.reject(code, code); }
        });
    }

    @Override public void mode(Promise promise) { invoke("mode", promise); }
    @Override public void status(Promise promise) { invoke("status", promise); }
    @Override public void requestPermissions(Promise promise) { invoke("requestPermissions", promise); }
    @Override public void recoveryStatus(Promise promise) { invoke("recoveryStatus", promise); }
    @Override public void batteryStatus(Promise promise) { invoke("batteryStatus", promise); }
    @Override public void backgroundRestrictionStatus(Promise promise) { invoke("backgroundRestrictionStatus", promise); }
    @Override public void showBatteryGuidance(Promise promise) { invoke("showBatteryGuidance", promise); }
    @Override public void init(Promise promise) { invoke("init", promise); }
    @Override public void startTracking(Promise promise) { invoke("startTracking", promise); }
    @Override public void endTracking(Promise promise) { invoke("endTracking", promise); }
    @Override public void punchState(Promise promise) { invoke("punchState", promise); }
    @Override public void sendAlert(double code, Promise promise) { invoke("sendAlert", code, promise); }
    @Override public void start(Promise promise) { invoke("start", promise); }
    @Override public void refresh(Promise promise) { invoke("refresh", promise); }
    @Override public void logout(Promise promise) { invoke("logout", promise); }
    @Override public void simulatePunch(Promise promise) { invoke("simulatePunch", promise); }
}
