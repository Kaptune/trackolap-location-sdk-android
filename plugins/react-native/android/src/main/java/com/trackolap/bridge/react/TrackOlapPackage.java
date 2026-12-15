package com.trackolap.bridge.react;

import com.facebook.react.BaseReactPackage;
import com.facebook.react.bridge.NativeModule;
import com.facebook.react.bridge.ReactApplicationContext;
import com.facebook.react.module.model.ReactModuleInfo;
import com.facebook.react.module.model.ReactModuleInfoProvider;
import java.util.Collections;

public final class TrackOlapPackage extends BaseReactPackage {
    @Override public NativeModule getModule(String name, ReactApplicationContext context) {
        return TrackOlapModule.NAME.equals(name) ? new TrackOlapModule(context) : null;
    }

    @Override public ReactModuleInfoProvider getReactModuleInfoProvider() {
        String name = TrackOlapModule.NAME;
        return () -> Collections.singletonMap(name, new ReactModuleInfo(name,
                TrackOlapModule.class.getName(), false, false, false, true));
    }
}
