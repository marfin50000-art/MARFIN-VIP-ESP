
package com.marfin.vip;

import android.app.Service;
import android.content.Intent;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.IBinder;
import android.view.*;
import android.widget.*;

public class OverlayService extends Service {

    private WindowManager wm;
    private TargetView drawing;
    private LinearLayout panel;
    private TextView floatingButton;
    private WindowManager.LayoutParams panelParams;

    private boolean boxOn = true;
    private boolean lineOn = true;
    private boolean skeletonOn = true;
    private boolean fovOn = true;
    private boolean aimOn = false;

    private int windowType;

    private int RED = Color.rgb(255, 35, 55);
    private int WHITE = Color.WHITE;
    private int DARK = Color.rgb(13, 13, 17);

    @Override
    public void onCreate() {
        super.onCreate();

        wm = (WindowManager) getSystemService(WINDOW_SERVICE);

        windowType = Build.VERSION.SDK_INT >= 26
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;

        drawing = new TargetView();

        WindowManager.LayoutParams dp =
                new WindowManager.LayoutParams(
                        -1, -1, windowType,
                        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                                | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                        PixelFormat.TRANSLUCENT
                );

        dp.gravity = Gravity.TOP | Gravity.START;
        wm.addView(drawing, dp);

        createPanel();
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        d.setStroke(1, Color.rgb(100, 25, 35));
        return d;
    }

    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER_VERTICAL);
        return t;
    }

    private void createPanel() {

        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(16, 15, 16, 15);
        panel.setBackground(shape(DARK, 22));

        TextView title = text("MARFIN VIP", 23, RED);
        title.setTypeface(null, 1);
        title.setGravity(Gravity.CENTER);
        panel.addView(title);

        TextView subtitle = text(
                "P R O   •   TRAINING SYSTEM", 10, WHITE);
        subtitle.setGravity(Gravity.CENTER);
        panel.addView(subtitle);

        addDivider();

        TextView status = text(
                "●  TRAINING MODE ACTIVE", 11,
                Color.rgb(255, 90, 90));
        status.setGravity(Gravity.CENTER);
        panel.addView(status);

        addToggle("ESP BOX", 0);
        addToggle("LINE ESP", 1);
        addToggle("SKELETON", 2);
        addToggle("FOV CIRCLE", 3);
        addToggle("SILENT AIM TRAINER", 4);

        addDivider();

        TextView info = text(
                "DUMMY TARGETS : 03", 12, WHITE);
        info.setGravity(Gravity.CENTER);
        panel.addView(info);

        Button hide = new Button(this);
        hide.setText("MINIMIZE MENU");
        hide.setTextColor(WHITE);
        hide.setBackground(shape(Color.rgb(55, 15, 22), 15));
        hide.setOnClickListener(v -> {
            panel.setVisibility(View.GONE);
            floatingButton.setVisibility(View.VISIBLE);
        });
        panel.addView(hide);

        Button close = new Button(this);
        close.setText("CLOSE OVERLAY");
        close.setTextColor(WHITE);
        close.setBackground(shape(Color.rgb(170, 10, 25), 15));
        close.setOnClickListener(v -> stopSelf());
        panel.addView(close);

        panelParams = new WindowManager.LayoutParams(
                285,
                WindowManager.LayoutParams.WRAP_CONTENT,
                windowType,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
        );

        panelParams.gravity = Gravity.TOP | Gravity.START;
        panelParams.x = 20;
        panelParams.y = 100;

        wm.addView(panel, panelParams);

        addDrag(panel);

        floatingButton = text("M", 23, WHITE);
        floatingButton.setGravity(Gravity.CENTER);
        floatingButton.setTypeface(null, 1);
        floatingButton.setBackground(shape(
                Color.rgb(180, 0, 30), 50));

        floatingButton.setOnClickListener(v -> {
            panel.setVisibility(View.VISIBLE);
            floatingButton.setVisibility(View.GONE);
        });

        WindowManager.LayoutParams fp =
                new WindowManager.LayoutParams(
                        58, 58, windowType,
                        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                        PixelFormat.TRANSLUCENT
                );

        fp.gravity = Gravity.TOP | Gravity.START;
        fp.x = 20;
        fp.y = 100;

        wm.addView(floatingButton, fp);
        floatingButton.setVisibility(View.GONE);
    }

    private void addDivider() {
        View line = new View(this);
        line.setBackgroundColor(Color.rgb(90, 25, 35));

        LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(-1, 1);
        lp.setMargins(0, 10, 0, 10);
        panel.addView(line, lp);
    }

    private void addToggle(String name, int id) {

        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(10, 4, 8, 4);

        TextView label = text(name, 12, WHITE);
        label.setTypeface(null, 1);

        row.addView(label,
                new LinearLayout.LayoutParams(0, 48, 1));

        TextView toggle = text("ON", 11, WHITE);
        toggle.setGravity(Gravity.CENTER);
        toggle.setTypeface(null, 1);
        toggle.setBackground(shape(RED, 30));

        LinearLayout.LayoutParams tp =
                new LinearLayout.LayoutParams(65, 32);
        row.addView(toggle, tp);

        toggle.setOnClickListener(v -> {

            boolean value;

            switch (id) {
                case 0:
                    boxOn = !boxOn;
                    value = boxOn;
                    break;
                case 1:
                    lineOn = !lineOn;
                    value = lineOn;
                    break;
                case 2:
                    skeletonOn = !skeletonOn;
                    value = skeletonOn;
                    break;
                case 3:
                    fovOn = !fovOn;
                    value = fovOn;
                    break;
                default:
                    aimOn = !aimOn;
                    value = aimOn;
                    break;
            }

            toggle.setText(value ? "ON" : "OFF");
            toggle.setBackground(shape(
                    value ? RED : Color.DKGRAY, 30));

            drawing.invalidate();
        });

        panel.addView(row);
    }

    private void addDrag(View view) {
        view.setOnTouchListener(new View.OnTouchListener() {

            float startX, startY;
            int originalX, originalY;

            @Override
            public boolean onTouch(View v, MotionEvent event) {

                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    startX = event.getRawX();
                    startY = event.getRawY();
                    originalX = panelParams.x;
                    originalY = panelParams.y;
                    return false;
                }

                if (event.getAction() == MotionEvent.ACTION_MOVE) {
                    panelParams.x = originalX
                            + (int)(event.getRawX() - startX);
                    panelParams.y = originalY
                            + (int)(event.getRawY() - startY);

                    wm.updateViewLayout(panel, panelParams);
                    return false;
                }

                return false;
            }
        });
    }

    class TargetView extends View {

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        float time = 0;

        TargetView() {
            super(OverlayService.this);
        }

        void setup(int color, float width) {
            p.setColor(color);
            p.setStrokeWidth(width);
            p.setStyle(Paint.Style.STROKE);
        }

        @Override
        protected void onDraw(Canvas c) {
            super.onDraw(c);

            float w = getWidth();
            float h = getHeight();
            float cx = w / 2f;
            float cy = h / 2f;

            float density = getResources()
                    .getDisplayMetrics().density;

            if (fovOn) {
                setup(RED, 2.5f);
                c.drawCircle(cx, cy, 120 * density, p);
            }

            int count = 3;

            for (int i = 0; i < count; i++) {

                float x = w * (0.25f + i * 0.25f)
                        + (float)Math.sin(time + i) * 30 * density;

                float y = h * (0.35f + (i % 2) * 0.18f)
                        + (float)Math.cos(time + i) * 25 * density;

                drawDummy(c, x, y, density);
            }

            if (aimOn) {
                setup(Color.WHITE, 2.5f);
                c.drawCircle(cx, cy, 12 * density, p);
                c.drawLine(cx - 22 * density, cy,
                        cx + 22 * density, cy, p);
                c.drawLine(cx, cy - 22 * density,
                        cx, cy + 22 * density, p);
            }

            p.setStyle(Paint.Style.FILL);
            p.setColor(RED);
            p.setTextSize(15 * density);
            p.setTypeface(Typeface.DEFAULT_BOLD);
            c.drawText("MARFIN VIP PRO", 18 * density,
                    30 * density, p);

            p.setColor(WHITE);
            p.setTextSize(12 * density);
            c.drawText("TRAINING TARGETS : 03",
                    18 * density, 50 * density, p);

            time += 0.025f;
            postInvalidateDelayed(33);
        }

        private void drawDummy(Canvas c, float x,
                               float y, float d) {

            float bw = 34 * d;
            float bh = 75 * d;

            if (boxOn) {
                setup(RED, 2.5f);
                c.drawRoundRect(x - bw, y - bh,
                        x + bw, y + bh, 5 * d, 5 * d, p);
            }

            if (lineOn) {
                setup(RED, 2 * d);
                c.drawLine(getWidth() / 2f,
                        getHeight(), x, y + bh, p);
            }

            if (skeletonOn) {
                setup(RED, 2 * d);

                c.drawCircle(x, y - 55 * d, 10 * d, p);
                c.drawLine(x, y - 45 * d,
                        x, y + 30 * d, p);
                c.drawLine(x, y - 25 * d,
                        x - 25 * d, y + 5 * d, p);
                c.drawLine(x, y - 25 * d,
                        x + 25 * d, y + 5 * d, p);
                c.drawLine(x, y + 30 * d,
                        x - 20 * d, y + 70 * d, p);
                c.drawLine(x, y + 30 * d,
                        x + 20 * d, y + 70 * d, p);
            }
        }
    }

    @Override
    public void onDestroy() {
        if (wm != null) {
            if (drawing != null) wm.removeView(drawing);
            if (panel != null) wm.removeView(panel);
            if (floatingButton != null)
                wm.removeView(floatingButton);
        }

        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
