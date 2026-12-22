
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
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class OverlayService extends Service {

    private WindowManager wm;
    private TargetView drawing;
    private LinearLayout panel;
    private TextView menu;

    private boolean boxOn = true;
    private boolean lineOn = true;
    private boolean skeletonOn = true;
    private boolean fovOn = true;
    private boolean panelOpen = true;

    private int type;

    @Override
    public void onCreate() {
        super.onCreate();

        wm = (WindowManager) getSystemService(WINDOW_SERVICE);

        type = Build.VERSION.SDK_INT >= 26
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;

        drawing = new TargetView();

        WindowManager.LayoutParams drawParams =
                new WindowManager.LayoutParams(
                        -1, -1, type,
                        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                                | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                        PixelFormat.TRANSLUCENT
                );

        drawParams.gravity = Gravity.TOP | Gravity.START;
        wm.addView(drawing, drawParams);

        createPanel();
    }

    private void createPanel() {

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(16, 14, 16, 14);
        root.setBackgroundColor(Color.rgb(15, 7, 7));

        TextView title = new TextView(this);
        title.setText("MARFIN VIP");
        title.setTextColor(Color.RED);
        title.setTextSize(23);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("ESP TRAINING CONTROL");
        sub.setTextColor(Color.WHITE);
        sub.setGravity(Gravity.CENTER);
        root.addView(sub);

        addToggle(root, "ESP BOX", 0);
        addToggle(root, "LINE ESP", 1);
        addToggle(root, "SKELETON", 2);
        addToggle(root, "FOV CIRCLE", 3);

        Button hide = new Button(this);
        hide.setText("HIDE MENU");
        hide.setOnClickListener(v -> {
            panelOpen = false;
            panel.setVisibility(View.GONE);
            menu.setVisibility(View.VISIBLE);
        });
        root.addView(hide);

        Button close = new Button(this);
        close.setText("CLOSE OVERLAY");
        close.setTextColor(Color.WHITE);
        close.setBackgroundColor(Color.RED);
        close.setOnClickListener(v -> stopSelf());
        root.addView(close);

        panel = root;

        WindowManager.LayoutParams pp =
                new WindowManager.LayoutParams(
                        260,
                        WindowManager.LayoutParams.WRAP_CONTENT,
                        type,
                        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                        PixelFormat.TRANSLUCENT
                );

        pp.gravity = Gravity.TOP | Gravity.START;
        pp.x = 20;
        pp.y = 100;

        wm.addView(panel, pp);

        menu = new TextView(this);
        menu.setText(" M ");
        menu.setTextColor(Color.WHITE);
        menu.setTextSize(22);
        menu.setTypeface(null, Typeface.BOLD);
        menu.setGravity(Gravity.CENTER);
        menu.setBackgroundColor(Color.RED);
        menu.setOnClickListener(v -> {
            panelOpen = true;
            panel.setVisibility(View.VISIBLE);
            menu.setVisibility(View.GONE);
        });

        WindowManager.LayoutParams mp =
                new WindowManager.LayoutParams(
                        65, 65, type,
                        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                        PixelFormat.TRANSLUCENT
                );

        mp.gravity = Gravity.TOP | Gravity.START;
        mp.x = 20;
        mp.y = 100;

        wm.addView(menu, mp);
        menu.setVisibility(View.GONE);
    }

    private void addToggle(LinearLayout root, String name, int id) {

        Button b = new Button(this);
        b.setText(name + " : ON");
        b.setTextColor(Color.WHITE);
        b.setBackgroundColor(Color.rgb(120, 0, 0));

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
                    ? Color.rgb(120, 0, 0)
                    : Color.DKGRAY);

            drawing.invalidate();
        });

        root.addView(b);
    }

    class TargetView extends View {

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        float time = 0;

        TargetView() {
            super(OverlayService.this);
        }

        void setup(int color) {
            p.setColor(color);
            p.setStrokeWidth(3);
            p.setStyle(Paint.Style.STROKE);
        }

        @Override
        protected void onDraw(Canvas c) {
            super.onDraw(c);

            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;

            if (fovOn) {
                setup(Color.RED);
                c.drawCircle(cx, cy, 150, p);
            }

            int count = 3;

            for (int i = 0; i < count; i++) {
                float x = cx + (float) Math.sin(time + i * 2.1) * 110;
                float y = cy - 100 + i * 110
                        + (float) Math.cos(time + i * 2.1) * 35;

                drawDummy(c, x, y, Color.RED);
            }

            p.setStyle(Paint.Style.FILL);
            p.setColor(Color.RED);
            p.setTextSize(22);
            p.setTypeface(Typeface.DEFAULT_BOLD);
            c.drawText("MARFIN VIP", 25, 45, p);

            p.setColor(Color.WHITE);
            p.setTextSize(16);
            c.drawText("TRAINING DUMMIES: " + count, 25, 72, p);

            time += 0.025f;
            postInvalidateDelayed(33);
        }

        void drawDummy(Canvas c, float x, float y, int color) {

            if (boxOn) {
                setup(color);
                c.drawRect(x - 35, y - 85, x + 35, y + 85, p);
            }

            if (lineOn) {
                setup(color);
                c.drawLine(getWidth() / 2f, getHeight(),
                        x, y + 85, p);
            }

            if (skeletonOn) {
                setup(color);

                c.drawCircle(x, y - 65, 12, p);
                c.drawLine(x, y - 53, x, y + 40, p);
                c.drawLine(x, y - 30, x - 30, y + 5, p);
                c.drawLine(x, y - 30, x + 30, y + 5, p);
                c.drawLine(x, y + 40, x - 22, y + 80, p);
                c.drawLine(x, y + 40, x + 22, y + 80, p);
            }
        }
    }

    @Override
    public void onDestroy() {
        if (wm != null) {
            if (drawing != null) wm.removeView(drawing);
            if (panel != null) wm.removeView(panel);
            if (menu != null) wm.removeView(menu);
        }

        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
