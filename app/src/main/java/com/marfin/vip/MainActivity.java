package com.marfin.vip;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FrameLayout layout = new FrameLayout(this);
        layout.setBackgroundColor(Color.rgb(9, 7, 7));
        TextView title = new TextView(this);
        title.setText("MARFIN VIP ESP");
        title.setTextColor(Color.RED);
        title.setTextSize(25);
        title.setPadding(25, 35, 10, 10);
        layout.addView(title);
        layout.addView(new ESPView());
        setContentView(layout);
    }
    class ESPView extends View {
        Paint paint = new Paint(3);
        ESPView() { super(MainActivity.this); }
        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            paint.setColor(Color.RED);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(3);
            canvas.drawCircle(cx, cy, 130, paint);
            canvas.drawRect(cx - 40, cy - 100, cx + 40, cy + 100, paint);
            canvas.drawLine(cx, getHeight(), cx, cy + 100, paint);
            canvas.drawLine(cx, cy - 100, cx, cy + 80, paint);
            canvas.drawLine(cx, cy - 40, cx - 35, cy + 10, paint);
            canvas.drawLine(cx, cy - 40, cx + 35, cy + 10, paint);
            paint.setStyle(Paint.Style.FILL);
            paint.setTextSize(24);
            canvas.drawText("ENEMY: 1", 30, 180, paint);
        }
    }
}
