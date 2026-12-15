package com.trackolap.example.location;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

public final class MainActivity extends Activity {
    private LocationDemo demo;
    private TextView status;
    private Button action, review, end;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_main);
        demo = (LocationDemo) getApplication();
        status = findViewById(R.id.status);
        action = findViewById(R.id.action);
        end = findViewById(R.id.end);
        review = findViewById(R.id.review);
        action.setOnClickListener(v -> demo.primary(this));
        end.setOnClickListener(v -> demo.stop());
        review.setOnClickListener(v -> demo.review(this));
        TextView mode = findViewById(R.id.mode);
        TextView note = findViewById(R.id.note);
        mode.setText(demo.sandbox() ? R.string.sandbox : R.string.preview);
        note.setText(demo.sandbox() ? R.string.sandbox_note : R.string.preview_note);
        end.setText(demo.sandbox() ? R.string.stop : R.string.stop_preview);
        review.setVisibility(demo.sandbox() ? View.VISIBLE : View.GONE);
    }

    @Override protected void onStart() {
        super.onStart();
        demo.bind(this);
    }

    @Override protected void onStop() {
        demo.unbind(this);
        super.onStop();
    }

    void display(String message, int label, boolean running, boolean busy) {
        status.setText(message);
        action.setText(label);
        action.setEnabled(!busy);
        review.setEnabled(!busy);
        end.setVisibility(running ? View.VISIBLE : View.GONE);
    }
}
