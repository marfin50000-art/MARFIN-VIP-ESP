package com.marfin.vip;

import android.app.Service;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;

public class OverlayService extends Service {

    private WindowManager wm;
    private TargetView targetView;

    @Override
    public void onCreate() {
        super.onCreate();

        wm = (WindowManager)getSystemService(WINDOW_SERVICE);
        targetView = new TargetView();

        int type = Build.VERSION.SDK_INT >= 26
            ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            : WindowManager.LayoutParams.TYPE_PHONE;

        WindowManager.LayoutParams params =
            new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
            );

        params.gravity = Gravity.TOP | Gravity.START;
        wm.addView(targetView, params);
    }

    class TargetView extends View {
        Paint p = new Paint(3);

        TargetView() {
            super(OverlayService.this);
        }

        @Override
        protected void onDraw(Canvas c) {
            super.onDraw(c);

            float cx = getWidth() * 0.5f;
            float cy = getHeight() * 0.5f;

            float x = cx + 100;
            float y = cy;

            p.setColor(Color.RED);
            p.setStrokeWidth(3);
            p.setStyle(Paint.Style.STROKE);

            // FOV CIRCLE
            c.drawCircle(cx, cy, 150, p);

            // TARGET BOX
            c.drawRect(x-35, y-85, x+35, y+85, p);

            // TARGET LINE
            c.drawLine(cx, getHeight(), x, y+85, p);

            // SKELETON
            c.drawCircle(x, y-65, 12, p);
            c.drawLine(x, y-53, x, y+40, p);
            c.drawLine(x, y-30, x-30, y+5, p);
            c.drawLine(x, y-30, x+30, y+5, p);
            c.drawLine(x, y+40, x-22, y+80, p);
            c.drawLine(x, y+40, x+22, y+80, p);

            p.setStyle(Paint.Style.FILL);
            p.setTextSize(24);
            c.drawText("TRAINING TARGET: 1", 25, 65, p);
        }
    }

    @Override
    public void onDestroy() {
        if (targetView != null && wm != null) {
            wm.removeView(targetView);
            targetView = null;
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
