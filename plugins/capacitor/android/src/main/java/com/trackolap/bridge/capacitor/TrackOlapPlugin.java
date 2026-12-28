package com.trackolap.bridge.capacitor;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.trackolap.bridge.LocationBridge;

@CapacitorPlugin(name = "TrackOlapLocation")
public final class TrackOlapPlugin extends Plugin {
    private void invoke(String method, PluginCall call) { invoke(method, null, call); }

    private void invoke(String method, Number code, PluginCall call) {
        LocationBridge.call(getActivity(), method, code, new LocationBridge.Reply() {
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
    @PluginMethod public void recoveryStatus(PluginCall call) { invoke("recoveryStatus", call); }
    @PluginMethod public void batteryStatus(PluginCall call) { invoke("batteryStatus", call); }
    @PluginMethod public void backgroundRestrictionStatus(PluginCall call) { invoke("backgroundRestrictionStatus", call); }
    @PluginMethod public void showBatteryGuidance(PluginCall call) { invoke("showBatteryGuidance", call); }
    @PluginMethod public void init(PluginCall call) { invoke("init", call); }
    @PluginMethod public void startTracking(PluginCall call) { invoke("startTracking", call); }
    @PluginMethod public void endTracking(PluginCall call) { invoke("endTracking", call); }
    @PluginMethod public void punchState(PluginCall call) { invoke("punchState", call); }
    @PluginMethod public void sendAlert(PluginCall call) {
        Object code = call.getData().opt("code");
        invoke("sendAlert", code instanceof Number ? (Number) code : null, call);
    }
    @PluginMethod public void start(PluginCall call) { invoke("start", call); }
    @PluginMethod public void refresh(PluginCall call) { invoke("refresh", call); }
    @PluginMethod public void logout(PluginCall call) { invoke("logout", call); }
    @PluginMethod public void simulatePunch(PluginCall call) { invoke("simulatePunch", call); }
}
