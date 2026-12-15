package com.trackolap.bridge.capacitor;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.trackolap.bridge.LocationBridge;

@CapacitorPlugin(name = "TrackOlapLocation")
public final class TrackOlapPlugin extends Plugin {
    private void invoke(String method, PluginCall call) {
        LocationBridge.call(getActivity(), method, new LocationBridge.Reply() {
            public void success(String value) {
                JSObject result = new JSObject();
                result.put("value", value);
                call.resolve(result);
            }
            public void error(String code) { call.reject(code, code); }
        });
    }

    @PluginMethod public void mode(PluginCall call) { invoke("mode", call); }
    @PluginMethod public void status(PluginCall call) { invoke("status", call); }
    @PluginMethod public void requestPermissions(PluginCall call) { invoke("requestPermissions", call); }
    @PluginMethod public void start(PluginCall call) { invoke("start", call); }
    @PluginMethod public void refresh(PluginCall call) { invoke("refresh", call); }
    @PluginMethod public void logout(PluginCall call) { invoke("logout", call); }
    @PluginMethod public void simulatePunch(PluginCall call) { invoke("simulatePunch", call); }
}
