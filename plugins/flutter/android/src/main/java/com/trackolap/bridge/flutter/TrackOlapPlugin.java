package com.trackolap.bridge.flutter;

import android.app.Activity;
import com.trackolap.bridge.LocationBridge;
import io.flutter.embedding.engine.plugins.FlutterPlugin;
import io.flutter.embedding.engine.plugins.activity.ActivityAware;
import io.flutter.embedding.engine.plugins.activity.ActivityPluginBinding;
import io.flutter.plugin.common.MethodCall;
import io.flutter.plugin.common.MethodChannel;

public final class TrackOlapPlugin implements FlutterPlugin, ActivityAware, MethodChannel.MethodCallHandler {
    private Activity activity;
    private MethodChannel channel;

    @Override public void onAttachedToEngine(FlutterPluginBinding binding) {
        channel = new MethodChannel(binding.getBinaryMessenger(), "com.trackolap/location");
        channel.setMethodCallHandler(this);
    }

    @Override public void onDetachedFromEngine(FlutterPluginBinding binding) {
        channel.setMethodCallHandler(null);
        channel = null;
        activity = null;
    }

    @Override public void onAttachedToActivity(ActivityPluginBinding binding) {
        activity = binding.getActivity();
    }

    @Override public void onDetachedFromActivity() { activity = null; }
    @Override public void onDetachedFromActivityForConfigChanges() { activity = null; }
    @Override public void onReattachedToActivityForConfigChanges(ActivityPluginBinding binding) {
        onAttachedToActivity(binding);
    }

    @Override public void onMethodCall(MethodCall call, MethodChannel.Result result) {
        Number code = call.arguments instanceof Number ? (Number) call.arguments : null;
        LocationBridge.call(activity, call.method, code, new LocationBridge.Reply() {
            public void success(String value) { result.success(value); }
            public void error(String code) {
                if (code.equals("UNKNOWN_METHOD")) result.notImplemented();
                else result.error(code, code, null);
            }
        });
    }
}
