package com.ucstatusbar;

import android.app.Service;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;

public class OverlayService extends Service {
    private WindowManager windowManager;
    private View overlay;

    @Override public void onCreate() {
        super.onCreate();
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        overlay = new StatusOverlayView(this);
        int type = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
            ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            : WindowManager.LayoutParams.TYPE_PHONE;
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT, dp(34), type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        params.y = 0;
        try { windowManager.addView(overlay, params); } catch (Exception ignored) { stopSelf(); }
    }

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }

    @Override public int onStartCommand(Intent intent, int flags, int startId) { return START_STICKY; }

    @Override public void onDestroy() {
        if (overlay != null && windowManager != null) {
            try { windowManager.removeView(overlay); } catch (Exception ignored) {}
            overlay = null;
        }
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }

    private class StatusOverlayView extends View {
        private final Paint p = new Paint(3);
        StatusOverlayView(android.content.Context c) { super(c); setLayerType(View.LAYER_TYPE_SOFTWARE, null); }

        @Override protected void onDraw(Canvas c) {
            super.onDraw(c);
            float d = getResources().getDisplayMetrics().density;
            float right = getWidth() - 12*d;
            float cy = 17*d;

            // Cellular signal bars
            p.setColor(Color.WHITE); p.setStyle(Paint.Style.FILL);
            float base = cy + 6*d;
            for (int i=0; i<4; i++) {
                float h = (5 + i*3)*d;
                c.drawRoundRect(right-(58-i*6)*d, base-h, right-(54-i*6)*d, base, 1.2f*d, 1.2f*d, p);
            }

            // 5G UC label
            p.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
            p.setTextSize(14*d); p.setColor(Color.WHITE);
            c.drawText("5G", right-48*d, cy+5*d, p);
            p.setTextSize(7*d);
            c.drawText("UC", right-26*d, cy-3*d, p);

            // Green battery with charging bolt
            float bx = right-15*d, by = cy-7*d;
            p.setColor(Color.WHITE); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(1.4f*d);
            c.drawRoundRect(bx, by, bx+13*d, by+15*d, 2*d, 2*d, p);
            c.drawRect(bx+4*d, by-2*d, bx+9*d, by, p);
            p.setStyle(Paint.Style.FILL); p.setColor(Color.rgb(45, 220, 105));
            c.drawRoundRect(bx+2*d, by+2*d, bx+11*d, by+13*d, 1*d, 1*d, p);
            p.setColor(Color.WHITE);
            android.graphics.Path bolt = new android.graphics.Path();
            bolt.moveTo(bx+7*d, by+3*d); bolt.lineTo(bx+4*d, by+8*d);
            bolt.lineTo(bx+7*d, by+8*d); bolt.lineTo(bx+5*d, by+12*d);
            bolt.lineTo(bx+10*d, by+6*d); bolt.lineTo(bx+7*d, by+6*d);
            bolt.close(); c.drawPath(bolt, p);
        }
    }
}
