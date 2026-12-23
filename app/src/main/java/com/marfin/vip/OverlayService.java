
package com.marfin.vip;

import android.app.Service;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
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
    private WindowManager.LayoutParams panelParams;
    private LinearLayout panel;
    private TextView floating;
    private VisualView visual;

    private boolean boxOn = true;
    private boolean lineOn = true;
    private boolean fovOn = true;
    private boolean pointsOn = true;
    private boolean labelsOn = true;

    private int fovSize = 130;
    private int boxSize = 45;
    private int alpha = 220;

    private final int RED = Color.rgb(255, 35, 55);
    private final int DARK = Color.rgb(12, 12, 16);
    private final int WHITE = Color.WHITE;

    private int windowType;

    @Override
    public void onCreate() {
        super.onCreate();

        wm = (WindowManager) getSystemService(WINDOW_SERVICE);

        windowType = Build.VERSION.SDK_INT >= 26
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;

        visual = new VisualView();

        WindowManager.LayoutParams vp =
                new WindowManager.LayoutParams(
                        -1, -1, windowType,
                        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                        PixelFormat.TRANSLUCENT
                );

        vp.gravity = Gravity.TOP | Gravity.START;
        wm.addView(visual, vp);

        createPanel();
    }

    private GradientDrawable background(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        d.setStroke(1, Color.rgb(110, 25, 40));
        return d;
    }

    private TextView text(String value, int size, int color) {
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
        panel.setPadding(16, 16, 16, 16);
        panel.setBackground(background(DARK, 22));

        TextView title = text("MARFIN VIP", 25, RED);
        title.setTypeface(null, Typeface.BOLD);
        panel.addView(title);

        panel.addView(text("PREMIUM VISUAL OVERLAY", 10, WHITE));

        divider();
        panel.addView(text("● VISUAL MODE ACTIVE", 11, RED));
        divider();

        addToggle("FOV CIRCLE", 0);
        addToggle("BOX DISPLAY", 1);
        addToggle("LINE DISPLAY", 2);
        addToggle("POINT INDICATOR", 3);
        addToggle("DISTANCE LABEL", 4);

        divider();

        addSlider("FOV SIZE", 50, 250, fovSize, 0);
        addSlider("BOX SIZE", 20, 100, boxSize, 1);
        addSlider("TRANSPARENCY", 50, 255, alpha, 2);

        divider();

        panel.addView(text(
                "STANDALONE VISUAL MODE\n"
                + "No game tracking or player detection",
                10, Color.LTGRAY));

        addButton("MINIMIZE MENU", () -> {
            panel.setVisibility(View.GONE);
            floating.setVisibility(View.VISIBLE);
        });

        addButton("CLOSE OVERLAY", this::stopSelf);

        panelParams = new WindowManager.LayoutParams(
                290,
                WindowManager.LayoutParams.WRAP_CONTENT,
                windowType,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
        );

        panelParams.gravity = Gravity.TOP | Gravity.START;
        panelParams.x = 20;
        panelParams.y = 100;

        wm.addView(panel, panelParams);

        createFloating();
        addDrag(panel);
    }

    private void divider() {
        View v = new View(this);
        v.setBackgroundColor(Color.rgb(100, 25, 35));

        LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(-1, 1);
        lp.setMargins(0, 10, 0, 10);

        panel.addView(v, lp);
    }

    private void addToggle(String name, int id) {

        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);

        TextView label = text(name, 12, WHITE);
        label.setGravity(Gravity.CENTER_VERTICAL);

        row.addView(label,
                new LinearLayout.LayoutParams(0, 44, 1));

        TextView state = text("ON", 11, WHITE);
        state.setBackground(background(RED, 25));

        row.addView(state,
                new LinearLayout.LayoutParams(65, 30));

        state.setOnClickListener(v -> {

            boolean enabled;

            switch (id) {
                case 0:
                    fovOn = !fovOn;
                    enabled = fovOn;
                    break;
                case 1:
                    boxOn = !boxOn;
                    enabled = boxOn;
                    break;
                case 2:
                    lineOn = !lineOn;
                    enabled = lineOn;
                    break;
                case 3:
                    pointsOn = !pointsOn;
                    enabled = pointsOn;
                    break;
                default:
                    labelsOn = !labelsOn;
                    enabled = labelsOn;
                    break;
            }

            state.setText(enabled ? "ON" : "OFF");
            state.setBackground(background(
                    enabled ? RED : Color.DKGRAY, 25));

            visual.invalidate();
        });

        panel.addView(row);
    }

    private void addSlider(
            String name, int min, int max,
            int initial, int id) {

        TextView label = text(name + " : " + initial, 11, WHITE);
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

                if (id == 0) fovSize = value;
                if (id == 1) boxSize = value;
                if (id == 2) alpha = value;

                visual.invalidate();
            }

            @Override
            public void onStartTrackingTouch(SeekBar s) {}

            @Override
            public void onStopTrackingTouch(SeekBar s) {}
        });

        panel.addView(seek);
    }

    private void addButton(String name, Runnable action) {

        TextView button = text(name, 12, WHITE);
        button.setTypeface(null, Typeface.BOLD);
        button.setPadding(10, 12, 10, 12);
        button.setBackground(background(
                Color.rgb(65, 12, 25), 14));

        LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(-1, -2);

        lp.setMargins(0, 7, 0, 0);
        panel.addView(button, lp);

        button.setOnClickListener(v -> action.run());
    }

    private void createFloating() {

        floating = text("M", 23, WHITE);
        floating.setTypeface(null, Typeface.BOLD);
        floating.setBackground(background(RED, 60));

        WindowManager.LayoutParams fp =
                new WindowManager.LayoutParams(
                        58, 58, windowType,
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
                    oldX = panelParams.x;
                    oldY = panelParams.y;
                    return false;
                }

                if (e.getAction() == MotionEvent.ACTION_MOVE) {
                    panelParams.x = oldX
                            + (int)(e.getRawX() - startX);
                    panelParams.y = oldY
                            + (int)(e.getRawY() - startY);

                    wm.updateViewLayout(panel, panelParams);
                }

                return false;
            }
        });
    }

    private class VisualView extends View {

        private final Paint p =
                new Paint(Paint.ANTI_ALIAS_FLAG);

        VisualView() {
            super(OverlayService.this);
        }

        private void stroke(Canvas c, int color, float width) {
            p.setColor(color);
            p.setStrokeWidth(width);
            p.setStyle(Paint.Style.STROKE);
            p.setAlpha(alpha);
        }

        private void fill(int color) {
            p.setColor(color);
            p.setStyle(Paint.Style.FILL);
            p.setAlpha(alpha);
        }

        @Override
        protected void onDraw(Canvas c) {
            super.onDraw(c);

            float d = getResources()
                    .getDisplayMetrics().density;

            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;

            if (fovOn) {
                stroke(c, RED, 2.5f * d);
                c.drawCircle(cx, cy, fovSize * d, p);
            }

            // Fixed visual markers, not detected game targets.
            float[][] markers = {
                    {cx - 100 * d, cy - 80 * d},
                    {cx + 110 * d, cy + 20 * d},
                    {cx + 20 * d, cy - 160 * d}
            };

            for (int i = 0; i < markers.length; i++) {

                float x = markers[i][0];
                float y = markers[i][1];

                float half = boxSize * d;

                if (boxOn) {
                    stroke(c, RED, 2 * d);
                    c.drawRect(
                            x - half, y - half * 1.5f,
                            x + half, y + half * 1.5f, p);
                }

                if (lineOn) {
                    stroke(c, RED, 1.5f * d);
                    c.drawLine(cx, getHeight(), x, y, p);
                }

                if (pointsOn) {
                    fill(RED);
                    c.drawCircle(x, y, 5 * d, p);
                }

                if (labelsOn) {
                    fill(WHITE);
                    p.setTextSize(11 * d);
                    p.setTypeface(Typeface.DEFAULT_BOLD);
                    c.drawText("MARKER " + (i + 1),
                            x - 25 * d, y - half * 1.8f, p);

                    p.setTextSize(10 * d);
                    c.drawText("MANUAL",
                            x - 20 * d, y + half * 1.9f, p);
                }
            }

            fill(RED);
            p.setTextSize(14 * d);
            p.setTypeface(Typeface.DEFAULT_BOLD);
            c.drawText("MARFIN VIP PREMIUM",
                    16 * d, 28 * d, p);
        }
    }

    @Override
    public void onDestroy() {
        if (wm != null) {
            if (visual != null) wm.removeView(visual);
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
