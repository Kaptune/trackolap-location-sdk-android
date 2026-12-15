package com.trackolap.example.location;

import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.view.View;
import android.widget.TextView;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class PreviewTest {
    @Test public void previewDoesNotRequestPermissions() throws Exception {
        MainActivity screen = Robolectric.buildActivity(MainActivity.class).setup().get();
        PackageInfo info = screen.getPackageManager().getPackageInfo(screen.getPackageName(),
                PackageManager.GET_PERMISSIONS);
        assertTrue(info.requestedPermissions == null || info.requestedPermissions.length == 0);
        assertEquals(View.GONE, screen.findViewById(R.id.review).getVisibility());
    }

    @Test public void previewSurvivesRotationAndStops() {
        var controller = Robolectric.buildActivity(MainActivity.class).setup();
        controller.get().findViewById(R.id.action).performClick();
        controller.recreate();
        MainActivity screen = controller.get();
        TextView status = screen.findViewById(R.id.status);
        assertEquals("Paused\nAttendance · OUT", status.getText().toString());
        screen.findViewById(R.id.action).performClick();
        assertEquals("Tracking\nAttendance · IN", status.getText().toString());
        screen.findViewById(R.id.end_tracking).performClick();
        assertEquals("Paused\nAttendance · IN", status.getText().toString());
        screen.findViewById(R.id.action).performClick();
        screen.findViewById(R.id.action).performClick();
        assertEquals("Paused\nAttendance · IN", status.getText().toString());
        screen.findViewById(R.id.start_tracking).performClick();
        assertEquals("Tracking\nAttendance · IN", status.getText().toString());
        screen.findViewById(R.id.end).performClick();
        assertEquals(screen.getString(R.string.stopped), status.getText().toString());
    }
}
