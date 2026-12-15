package com.trackolap.bridge.react;

import com.facebook.react.bridge.Promise;
import com.facebook.react.bridge.ReactApplicationContext;
import com.trackolap.bridge.LocationBridge;

public final class TrackOlapModule extends NativeTrackOlapSpec {
    public static final String NAME = "TrackOlapLocation";

    public TrackOlapModule(ReactApplicationContext context) { super(context); }
    @Override public String getName() { return NAME; }

    private void invoke(String method, Promise promise) {
        LocationBridge.call(getReactApplicationContext().getCurrentActivity(), method, new LocationBridge.Reply() {
            public void success(String result) { promise.resolve(result); }
            public void error(String code) { promise.reject(code, code); }
        });
    }

    @Override public void mode(Promise promise) { invoke("mode", promise); }
    @Override public void status(Promise promise) { invoke("status", promise); }
    @Override public void requestPermissions(Promise promise) { invoke("requestPermissions", promise); }
    @Override public void start(Promise promise) { invoke("start", promise); }
    @Override public void refresh(Promise promise) { invoke("refresh", promise); }
    @Override public void logout(Promise promise) { invoke("logout", promise); }
    @Override public void simulatePunch(Promise promise) { invoke("simulatePunch", promise); }
}
