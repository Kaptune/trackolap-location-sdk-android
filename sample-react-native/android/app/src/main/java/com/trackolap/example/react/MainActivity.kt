package com.trackolap.example.react

import com.facebook.react.ReactActivity
import com.facebook.react.defaults.DefaultReactActivityDelegate

class MainActivity : ReactActivity() {
    override fun getMainComponentName() = "TrackOlapSample"
    override fun createReactActivityDelegate() =
        DefaultReactActivityDelegate(this, mainComponentName, true)
}
