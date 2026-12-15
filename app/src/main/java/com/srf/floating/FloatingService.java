package com.srf.floating;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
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
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class FloatingService extends Service {
    private static final String CHANNEL_ID = "srf_floating_channel";
    private WindowManager windowManager;
    private TextView bubble;
    private View appPanel;
    private WindowManager.LayoutParams bubbleParams;
    private boolean panelShown = false;
    private float downRawX, downRawY;
    private int startX, startY;
    private boolean dragged;

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        startForeground(41, buildNotification());
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        showBubble();
    }

    private void showBubble() {
        if (bubble != null) return;

        bubble = new TextView(this);
        bubble.setText("SRF");
        bubble.setTextColor(Color.WHITE);
        bubble.setTextSize(14);
        bubble.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        bubble.setGravity(Gravity.CENTER);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(0xFF1565C0);
        bg.setStroke(3, Color.WHITE);
        bubble.setBackground(bg);
        bubble.setElevation(12f);

        int type = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;

        bubbleParams = new WindowManager.LayoutParams(
                dp(58), dp(58), type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
        bubbleParams.gravity = Gravity.TOP | Gravity.START;
        bubbleParams.x = dp(16);
        bubbleParams.y = dp(180);

        bubble.setOnTouchListener((view, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    downRawX = event.getRawX();
                    downRawY = event.getRawY();
                    startX = bubbleParams.x;
                    startY = bubbleParams.y;
                    dragged = false;
                    return true;
                case MotionEvent.ACTION_MOVE:
                    float dx = event.getRawX() - downRawX;
                    float dy = event.getRawY() - downRawY;
                    if (Math.abs(dx) > dp(5) || Math.abs(dy) > dp(5)) dragged = true;
                    bubbleParams.x = startX + (int) dx;
                    bubbleParams.y = startY + (int) dy;
                    windowManager.updateViewLayout(bubble, bubbleParams);
                    return true;
                case MotionEvent.ACTION_UP:
                    if (!dragged) togglePanel();
                    return true;
            }
            return false;
        });

        windowManager.addView(bubble, bubbleParams);
    }

    private void togglePanel() {
        if (panelShown) {
            hidePanel();
        } else {
            showPanel();
        }
    }

    private void showPanel() {
        if (appPanel != null) return;

        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(dp(14), dp(12), dp(14), dp(12));
        GradientDrawable panelBg = new GradientDrawable();
        panelBg.setColor(0xF51B2633);
        panelBg.setCornerRadius(dp(18));
        panelBg.setStroke(dp(1), 0xFF607D8B);
        container.setBackground(panelBg);

        TextView heading = new TextView(this);
        heading.setText("PILIH APLIKASI");
        heading.setTextColor(Color.WHITE);
        heading.setTextSize(15);
        heading.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        heading.setPadding(dp(4), dp(2), dp(4), dp(10));
        container.addView(heading);

        ScrollView scroll = new ScrollView(this);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);

        List<ResolveInfo> apps = getLaunchableApps();
        int count = Math.min(5, apps.size());
        for (int i = 0; i < count; i++) {
            ResolveInfo info = apps.get(i);
            String label = info.loadLabel(getPackageManager()).toString();
            String packageName = info.activityInfo.packageName;

            TextView item = new TextView(this);
            item.setText((i + 1) + ".  " + label);
            item.setTextColor(Color.WHITE);
            item.setTextSize(15);
            item.setPadding(dp(10), dp(12), dp(10), dp(12));
            item.setBackground(makeItemBackground());
            LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            ip.setMargins(0, 0, 0, dp(5));
            list.addView(item, ip);
            item.setOnClickListener(v -> launchApp(packageName));
        }

        if (count == 0) {
            TextView empty = new TextView(this);
            empty.setText("Tidak ada aplikasi yang ditemukan.");
            empty.setTextColor(Color.WHITE);
            list.addView(empty);
        }

        scroll.addView(list);
        container.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        TextView close = new TextView(this);
        close.setText("TUTUP");
        close.setTextColor(0xFF90CAF9);
        close.setGravity(Gravity.CENTER);
        close.setPadding(0, dp(10), 0, dp(2));
        container.addView(close);
        close.setOnClickListener(v -> hidePanel());

        int type = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                dp(250), dp(330), type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = Math.max(dp(8), bubbleParams.x - dp(180));
        params.y = Math.max(dp(70), bubbleParams.y - dp(120));

        appPanel = container;
        windowManager.addView(appPanel, params);
        panelShown = true;
    }

    private GradientDrawable makeItemBackground() {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF34495E);
        bg.setCornerRadius(dp(10));
        return bg;
    }

    private List<ResolveInfo> getLaunchableApps() {
        Intent intent = new Intent(Intent.ACTION_MAIN, null);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> apps = getPackageManager().queryIntentActivities(intent, 0);
        Collections.sort(apps, Comparator.comparing(
                a -> a.loadLabel(getPackageManager()).toString().toLowerCase()));
        return apps;
    }

    private void launchApp(String packageName) {
        Intent launch = getPackageManager().getLaunchIntentForPackage(packageName);
        if (launch != null) {
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(launch);
        }
        hidePanel();
    }

    private void hidePanel() {
        if (appPanel != null) {
            try { windowManager.removeView(appPanel); } catch (Exception ignored) {}
            appPanel = null;
        }
        panelShown = false;
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "SRF Floating", NotificationManager.IMPORTANCE_LOW);
            channel.setDescription("Menjaga bubble SRF Floating tetap aktif");
            NotificationManager manager = getSystemService(NotificationManager.class);
            manager.createNotificationChannel(channel);
        }
    }

    private Notification buildNotification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            return new Notification.Builder(this, CHANNEL_ID)
                    .setContentTitle("SRF Floating aktif")
                    .setContentText("Bubble mengambang siap digunakan")
                    .setSmallIcon(android.R.drawable.ic_menu_view)
                    .setOngoing(true)
                    .build();
        }
        return new Notification.Builder(this)
                .setContentTitle("SRF Floating aktif")
                .setContentText("Bubble mengambang siap digunakan")
                .setSmallIcon(android.R.drawable.ic_menu_view)
                .setOngoing(true)
                .build();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        hidePanel();
        if (bubble != null) {
            try { windowManager.removeView(bubble); } catch (Exception ignored) {}
            bubble = null;
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
