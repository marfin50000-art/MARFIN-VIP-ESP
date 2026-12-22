package com.marfin.vip;

import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

public class OverlayService extends Service {

    private WindowManager wm;
    private View panel;

    @Override
    public void onCreate() {
        super.onCreate();

        wm = (WindowManager) getSystemService(WINDOW_SERVICE);

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(18, 14, 18, 14);
        box.setBackgroundColor(Color.rgb(20, 5, 5));

        TextView title = new TextView(this);
        title.setText("MARFIN VIP");
        title.setTextColor(Color.RED);
        title.setTextSize(20);
        box.addView(title);

        String[] features = {
            "ESP BOX",
            "ESP LINE",
            "SKELETON",
            "ENEMY COUNTER",
            "FOV CIRCLE"
        };

        for (String feature : features) {
            TextView item = new TextView(this);
            item.setText(feature + " : OFF");
            item.setTextColor(Color.WHITE);
            item.setTextSize(14);
            item.setPadding(8, 14, 8, 14);

            item.setOnClickListener(v -> {
                boolean active = item.getTag() == null;
                item.setTag(active ? "ON" : null);
                item.setText(feature + " : " + (active ? "ON" : "OFF"));
                item.setTextColor(active ? Color.RED : Color.WHITE);
            });

            box.addView(item);
        }

        panel = box;

        int type = Build.VERSION.SDK_INT >= 26
            ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            : WindowManager.LayoutParams.TYPE_PHONE;

        WindowManager.LayoutParams params =
            new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
            );

        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 30;
        params.y = 150;

        box.setOnTouchListener(new View.OnTouchListener() {
            int startX, startY;
            float touchX, touchY;

            public boolean onTouch(View v, MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    startX = params.x;
                    startY = params.y;
                    touchX = event.getRawX();
                    touchY = event.getRawY();
                    return true;
                }
                if (event.getAction() == MotionEvent.ACTION_MOVE) {
                    params.x = startX + (int)(event.getRawX() - touchX);
                    params.y = startY + (int)(event.getRawY() - touchY);
                    wm.updateViewLayout(panel, params);
                    return true;
                }
                return true;
            }
        });

        wm.addView(panel, params);
    }

    @Override
    public void onDestroy() {
        if (panel != null && wm != null) {
            wm.removeView(panel);
            panel = null;
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
