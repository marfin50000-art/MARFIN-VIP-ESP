package com.marfin.vip;

import android.app.Service;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class OverlayService extends Service {

    private WindowManager wm;
    private TargetView drawing;
    private LinearLayout panel;
    private TextView menuButton;

    private boolean boxOn = true;
    private boolean lineOn = true;
    private boolean skeletonOn = true;
    private boolean fovOn = true;
    private boolean panelOpen = true;

    private int windowType;

    @Override
    public void onCreate() {
        super.onCreate();

        wm = (WindowManager) getSystemService(WINDOW_SERVICE);

        windowType = Build.VERSION.SDK_INT >= 26
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;

        createDrawing();
        createPanel();
    }

    private WindowManager.LayoutParams params(
            int width, int height, int flags) {

        WindowManager.LayoutParams p =
                new WindowManager.LayoutParams(
                        width,
                        height,
                        windowType,
                        flags,
                        PixelFormat.TRANSLUCENT
                );

        p.gravity = Gravity.TOP | Gravity.START;
        return p;
    }

    private void createDrawing() {
        drawing = new TargetView();

        WindowManager.LayoutParams p = params(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
        );

        wm.addView(drawing, p);
    }

    private void createPanel() {
        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(18, 16, 18, 16);
        panel.setBackgroundColor(Color.rgb(18, 8, 8));

        TextView title = new TextView(this);
        title.setText("MARFIN VIP");
        title.setTextColor(Color.RED);
        title.setTextSize(22);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        panel.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("TRAINING OVERLAY");
        subtitle.setTextColor(Color.WHITE);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setTextSize(11);
        panel.addView(subtitle);

        addToggle("BOX", 0);
        addToggle("LINE", 1);
        addToggle("SKELETON", 2);
        addToggle("FOV CIRCLE", 3);

        Button close = new Button(this);
        close.setText("CLOSE OVERLAY");
        close.setTextColor(Color.WHITE);
        close.setBackgroundColor(Color.rgb(170, 0, 0));
        close.setOnClickListener(v -> stopSelf());
        panel.addView(close);

        WindowManager.LayoutParams p = params(
                260,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
        );

        p.x = 25;
        p.y = 120;

        wm.addView(panel, p);
    }

    private void addToggle(String name, int id) {
        Button b = new Button(this);
        b.setText(name + " : ON");
        b.setTextColor(Color.WHITE);
        b.setBackgroundColor(Color.rgb(100, 0, 0));

        b.setOnClickListener(v -> {
            boolean enabled;

            if (id == 0) {
                boxOn = !boxOn;
                enabled = boxOn;
            } else if (id == 1) {
                lineOn = !lineOn;
                enabled = lineOn;
            } else if (id == 2) {
                skeletonOn = !skeletonOn;
                enabled = skeletonOn;
            } else {
                fovOn = !fovOn;
                enabled = fovOn;
            }

            b.setText(name + (enabled ? " : ON" : " : OFF"));
            b.setBackgroundColor(enabled
                    ? Color.rgb(100, 0, 0)
                    : Color.rgb(45, 45, 45));

            if (drawing != null) drawing.invalidate();
        });

        panel.addView(b);
    }

    class TargetView extends View {

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        TargetView() {
            super(OverlayService.this);
        }

        private void red(Paint.Style style) {
            paint.setColor(Color.RED);
            paint.setStrokeWidth(3);
            paint.setStyle(style);
        }

        @Override
        protected void onDraw(Canvas c) {
            super.onDraw(c);

            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;

            red(Paint.Style.STROKE);

            if (fovOn) {
                c.drawCircle(cx, cy, 150, paint);
            }

            float[] positions = {
                    cx - 120, cy - 70,
                    cx + 120, cy + 30,
                    cx, cy + 190
            };

            for (int i = 0; i < positions.length; i += 2) {
                drawDummy(c, positions[i], positions[i + 1]);
            }

            paint.setStyle(Paint.Style.FILL);
            paint.setTextSize(22);
            paint.setTypeface(Typeface.DEFAULT_BOLD);
            paint.setColor(Color.RED);
            c.drawText("MARFIN VIP | TRAINING", 25, 45, paint);

            paint.setTextSize(16);
            paint.setColor(Color.WHITE);
            c.drawText("DUMMY TARGETS: 3", 25, 72, paint);
        }

        private void drawDummy(Canvas c, float x, float y) {
            if (boxOn) {
                red(Paint.Style.STROKE);
                c.drawRect(x - 35, y - 85, x + 35, y + 85, paint);
            }

            if (lineOn) {
                red(Paint.Style.STROKE);
                c.drawLine(getWidth() / 2f, getHeight(),
                        x, y + 85, paint);
            }

            if (skeletonOn) {
                red(Paint.Style.STROKE);

                c.drawCircle(x, y - 65, 12, paint);
                c.drawLine(x, y - 53, x, y + 40, paint);
                c.drawLine(x, y - 30, x - 30, y + 5, paint);
                c.drawLine(x, y - 30, x + 30, y + 5, paint);
                c.drawLine(x, y + 40, x - 22, y + 80, paint);
                c.drawLine(x, y + 40, x + 22, y + 80, paint);
            }
        }
    }

    @Override
    public void onDestroy() {
        if (wm != null) {
            if (panel != null) wm.removeView(panel);
            if (drawing != null) wm.removeView(drawing);
        }

        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
