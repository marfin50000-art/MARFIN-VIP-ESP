package com.marfin.vip;

import android.app.Activity;
import android.os.Bundle;
import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class DetectorActivity extends Activity {

    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(24, 30, 24, 24);
        root.setBackgroundColor(Color.rgb(9, 7, 7));

        TextView title = new TextView(this);
        title.setText("MARFIN VIP");
        title.setTextColor(Color.RED);
        title.setTextSize(28);
        title.setGravity(Gravity.CENTER);

        TextView subtitle = new TextView(this);
        subtitle.setText("AI OBJECT DETECTOR");
        subtitle.setTextColor(Color.WHITE);
        subtitle.setTextSize(16);
        subtitle.setGravity(Gravity.CENTER);

        status = new TextView(this);
        status.setText("CAMERA NOT STARTED");
        status.setTextColor(Color.LTGRAY);
        status.setTextSize(14);
        status.setGravity(Gravity.CENTER);
        status.setPadding(10, 35, 10, 35);

        Button start = new Button(this);
        start.setText("ACTIVATE CAMERA");

        start.setOnClickListener(v -> {
            if (checkSelfPermission(Manifest.permission.CAMERA)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(
                    new String[]{Manifest.permission.CAMERA}, 100);
            } else {
                status.setText(
                    "CAMERA PERMISSION ACTIVE\nAI MODEL NOT INSTALLED");
            }
        });

        root.addView(title);
        root.addView(subtitle);
        root.addView(status);

        root.addView(start, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT));

        setContentView(root);
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(
            requestCode, permissions, results);

        if (requestCode == 100 && results.length > 0
                && results[0] == PackageManager.PERMISSION_GRANTED) {
            status.setText(
                "CAMERA PERMISSION ACTIVE\nAI MODEL NOT INSTALLED");
        }
    }
}
