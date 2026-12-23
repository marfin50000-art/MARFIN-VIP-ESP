
package com.marfin.vip;

import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

public class OverlayService extends Service {

    private WindowManager wm;
    private LinearLayout panel;
    private WindowManager.LayoutParams params;
    private TextView floating;

    private int RED = Color.rgb(255, 35, 55);
    private int DARK = Color.rgb(13, 13, 17);
    private int WHITE = Color.WHITE;

    private boolean box = true;
    private boolean line = false;
    private boolean fov = true;
    private boolean hud = true;

    private int boxSize = 50;
    private int fovSize = 120;
    private int displayRange = 100;

    private int type;

    @Override
    public void onCreate() {
        super.onCreate();

        wm = (WindowManager) getSystemService(WINDOW_SERVICE);

        type = Build.VERSION.SDK_INT >= 26
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;

        createPanel();
    }

    private GradientDrawable bg(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        d.setStroke(1, Color.rgb(115, 25, 40));
        return d;
    }

    private TextView makeText(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        return t;
    }

    private void createPanel() {

        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(18, 18, 18, 18);
        panel.setBackground(bg(DARK, 22));

        TextView title = makeText("MARFIN VIP", 25, RED);
        title.setTypeface(null, Typeface.BOLD);
        panel.addView(title);

        TextView sub = makeText(
                "PREMIUM CONTROL CENTER", 10, WHITE);
        panel.addView(sub);

        divider();

        TextView status = makeText(
                "● SYSTEM ACTIVE", 12, RED);
        panel.addView(status);

        divider();

        addToggle("ESP BOX DISPLAY", 0);
        addToggle("LINE DISPLAY", 1);
        addToggle("FOV DISPLAY", 2);
        addToggle("HUD DISPLAY", 3);

        divider();

        addSlider("BOX SIZE", 20, 100, boxSize, 0);
        addSlider("FOV SIZE", 50, 250, fovSize, 1);
        addSlider("DISPLAY RANGE", 10, 200, displayRange, 2);

        divider();

        TextView note = makeText(
                "STANDALONE VISUAL CONTROL\n"
                + "No game tracking or player detection",
                10, Color.LTGRAY);

        panel.addView(note);

        addButton("MINIMIZE MENU", () -> {
            panel.setVisibility(View.GONE);
            floating.setVisibility(View.VISIBLE);
        });

        addButton("CLOSE OVERLAY", this::stopSelf);

        params = new WindowManager.LayoutParams(
                300,
                WindowManager.LayoutParams.WRAP_CONTENT,
                type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
        );

        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 20;
        params.y = 100;

        wm.addView(panel, params);

        createFloating();
        addDrag(panel);
    }

    private void divider() {
        View v = new View(this);
        v.setBackgroundColor(Color.rgb(100, 25, 35));

        LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(-1, 1);

        lp.setMargins(0, 12, 0, 12);
        panel.addView(v, lp);
    }

    private void addToggle(String name, int id) {

        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(5, 5, 5, 5);

        TextView label = makeText(name, 12, WHITE);
        label.setGravity(Gravity.CENTER_VERTICAL);

        row.addView(label,
                new LinearLayout.LayoutParams(0, 45, 1));

        TextView state = makeText("ON", 11, WHITE);
        state.setBackground(bg(RED, 30));

        row.addView(state,
                new LinearLayout.LayoutParams(65, 32));

        state.setOnClickListener(v -> {

            boolean value;

            switch (id) {
                case 0:
                    box = !box;
                    value = box;
                    break;
                case 1:
                    line = !line;
                    value = line;
                    break;
                case 2:
                    fov = !fov;
                    value = fov;
                    break;
                default:
                    hud = !hud;
                    value = hud;
                    break;
            }

            state.setText(value ? "ON" : "OFF");
            state.setBackground(bg(
                    value ? RED : Color.DKGRAY, 30));
        });

        panel.addView(row);
    }

    private void addSlider(
            String name, int min, int max, int initial, int id) {

        TextView label = makeText(
                name + " : " + initial, 11, WHITE);

        panel.addView(label);

        SeekBar seek = new SeekBar(this);
        seek.setMax(max - min);
        seek.setProgress(initial - min);
        seek.setProgressTintList(
                android.content.res.ColorStateList.valueOf(RED));
        seek.setThumbTintList(
                android.content.res.ColorStateList.valueOf(RED));

        seek.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

            @Override
            public void onProgressChanged(
                    SeekBar s, int progress, boolean user) {

                int value = progress + min;
                label.setText(name + " : " + value);

                if (id == 0) boxSize = value;
                if (id == 1) fovSize = value;
                if (id == 2) displayRange = value;
            }

            @Override
            public void onStartTrackingTouch(SeekBar s) {}

            @Override
            public void onStopTrackingTouch(SeekBar s) {}
        });

        panel.addView(seek);
    }

    private void addButton(String name, Runnable action) {

        TextView button = makeText(name, 12, WHITE);
        button.setTypeface(null, Typeface.BOLD);
        button.setPadding(10, 13, 10, 13);
        button.setBackground(bg(
                Color.rgb(65, 12, 25), 14));

        LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(-1, -2);

        lp.setMargins(0, 7, 0, 0);
        panel.addView(button, lp);

        button.setOnClickListener(v -> action.run());
    }

    private void createFloating() {

        floating = makeText("M", 23, WHITE);
        floating.setTypeface(null, Typeface.BOLD);
        floating.setBackground(bg(RED, 60));

        WindowManager.LayoutParams fp =
                new WindowManager.LayoutParams(
                        58, 58, type,
                        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                        PixelFormat.TRANSLUCENT);

        fp.gravity = Gravity.TOP | Gravity.START;
        fp.x = 20;
        fp.y = 100;

        floating.setOnClickListener(v -> {
            panel.setVisibility(View.VISIBLE);
            floating.setVisibility(View.GONE);
        });

        wm.addView(floating, fp);
        floating.setVisibility(View.GONE);
    }

    private void addDrag(View view) {

        view.setOnTouchListener(new View.OnTouchListener() {

            float startX, startY;
            int oldX, oldY;

            @Override
            public boolean onTouch(View v, MotionEvent e) {

                if (e.getAction() == MotionEvent.ACTION_DOWN) {
                    startX = e.getRawX();
                    startY = e.getRawY();
                    oldX = params.x;
                    oldY = params.y;
                    return false;
                }

                if (e.getAction() == MotionEvent.ACTION_MOVE) {
                    params.x = oldX
                            + (int)(e.getRawX() - startX);
                    params.y = oldY
                            + (int)(e.getRawY() - startY);

                    wm.updateViewLayout(panel, params);
                }

                return false;
            }
        });
    }

    @Override
    public void onDestroy() {
        if (wm != null) {
            if (panel != null) wm.removeView(panel);
            if (floating != null) wm.removeView(floating);
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
