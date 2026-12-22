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

    WindowManager wm;
    TargetView targetView;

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
        long start = System.currentTimeMillis();

        TargetView() {
            super(OverlayService.this);
            setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        }

        @Override
        protected void onDraw(Canvas c) {
            super.onDraw(c);

            float w = getWidth();
            float h = getHeight();
            float t = (System.currentTimeMillis() - start) / 1000f;

            float x = w / 2 + (float)Math.sin(t) * 110;
            float y = h / 2 + (float)Math.cos(t * 0.7f) * 100;

            p.setColor(Color.RED);
            p.setStrokeWidth(3);
            p.setStyle(Paint.Style.STROKE);

            // FOV
            c.drawCircle(w / 2, h / 2, 150, p);

            // ESP BOX
            c.drawRect(x - 35, y - 85, x + 35, y + 85, p);

            // ESP LINE
            c.drawLine(w / 2, h, x, y + 85, p);

            // SKELETON
            c.drawCircle(x, y - 65, 12, p);
            c.drawLine(x, y - 53, x, y + 40, p);
            c.drawLine(x, y - 30, x - 30, y + 5, p);
            c.drawLine(x, y - 30, x + 30, y + 5, p);
            c.drawLine(x, y + 40, x - 22, y + 80, p);
            c.drawLine(x, y + 40, x + 22, y + 80, p);

            p.setStyle(Paint.Style.FILL);
            p.setTextSize(25);
            c.drawText("TARGET: 1", 25, 65, p);

            postInvalidateDelayed(33);
        }
    }

    @Override
    public void onDestroy() {
        if (targetView != null) {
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
