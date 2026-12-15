package com.trackolap.example.capacitor;

import android.os.Bundle;
import com.getcapacitor.BridgeActivity;
import com.trackolap.bridge.capacitor.TrackOlapPlugin;

public class MainActivity extends BridgeActivity {
    @Override public void onCreate(Bundle state) {
        registerPlugin(TrackOlapPlugin.class);
        super.onCreate(state);
    }
}
