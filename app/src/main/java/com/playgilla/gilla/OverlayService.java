package com.playgilla.gilla;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.WindowManager;

public class OverlayService extends Service {

    private static final String CHANNEL_ID = "jetts_menu_channel";
    private WindowManager windowManager;
    private MenuOverlayView menuView;
    private FloatingButtonView floatingButton;

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();

        Notification notification = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            notification = new Notification.Builder(this, CHANNEL_ID)
                    .setContentTitle("Jett's Movement Menu")
                    .setContentText("Menu overlay active")
                    .setSmallIcon(android.R.drawable.ic_menu_compass)
                    .build();
            startForeground(1, notification);
        }

        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);

        // floating toggle button
        floatingButton = new FloatingButtonView(this);
        WindowManager.LayoutParams btnParams = new WindowManager.LayoutParams(
                dpToPx(48), dpToPx(48),
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                        ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                        : WindowManager.LayoutParams.TYPE_PHONE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
        );
        btnParams.gravity = Gravity.TOP | Gravity.START;
        btnParams.x = dpToPx(8);
        btnParams.y = dpToPx(100);
        windowManager.addView(floatingButton, btnParams);

        // menu overlay
        menuView = new MenuOverlayView(this);
        WindowManager.LayoutParams menuParams = new WindowManager.LayoutParams(
                dpToPx(340), dpToPx(480),
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                        ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                        : WindowManager.LayoutParams.TYPE_PHONE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
        );
        menuParams.gravity = Gravity.TOP | Gravity.START;
        menuParams.x = dpToPx(40);
        menuParams.y = dpToPx(60);
        windowManager.addView(menuView, menuParams);
        menuView.setVisibility(android.view.View.GONE);

        floatingButton.setOnClickListener(v -> {
            if (menuView.getVisibility() == android.view.View.VISIBLE) {
                menuView.setVisibility(android.view.View.GONE);
            } else {
                menuView.setVisibility(android.view.View.VISIBLE);
            }
        });
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (menuView != null) windowManager.removeView(menuView);
        if (floatingButton != null) windowManager.removeView(floatingButton);
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "Jett's Menu", NotificationManager.IMPORTANCE_LOW);
            NotificationManager mgr = getSystemService(NotificationManager.class);
            if (mgr != null) mgr.createNotificationChannel(channel);
        }
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }
}
