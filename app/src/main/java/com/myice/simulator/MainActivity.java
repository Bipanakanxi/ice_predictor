package com.myice.simulator;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.webkit.JsPromptResult;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

public class MainActivity extends Activity {

    private WebView mainWeb;
    private WebView floatWeb;
    private WebView laserWeb;
    private WindowManager windowManager;
    private WindowManager.LayoutParams floatParams;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private Runnable removeLaserRunnable;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);

        mainWeb = new WebView(this);
        setupWebView(mainWeb, false);
        setContentView(mainWeb);
        mainWeb.loadUrl("file:///android_asset/index.html");
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void setupWebView(WebView wv, boolean transparent) {
        WebSettings s = wv.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(false);
        s.setSupportZoom(false);
        if (transparent) {
            wv.setBackgroundColor(Color.TRANSPARENT);
            wv.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        } else {
            wv.setBackgroundColor(Color.parseColor("#040D1A"));
        }
        wv.setWebViewClient(new WebViewClient());
        wv.setWebChromeClient(new BridgeChromeClient());
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private int overlayType() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            return WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
        }
        return WindowManager.LayoutParams.TYPE_PHONE;
    }

    private boolean hasOverlayPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            return Settings.canDrawOverlays(this);
        }
        return true;
    }

    private void requestOverlayPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Toast.makeText(this, "Please allow 'Display over other apps' for Ice Predictor UI", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName())
            );
            startActivity(intent);
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private void showFloatingWindow(String encodedLevel) {
        removeFloatingWindow();

        floatWeb = new WebView(getApplicationContext());
        setupWebView(floatWeb, true);

        floatParams = new WindowManager.LayoutParams(
                dp(248),
                dp(292),
                overlayType(),
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT
        );
        floatParams.gravity = Gravity.TOP | Gravity.START;
        floatParams.x = dp(40);
        floatParams.y = dp(120);

        floatWeb.setOnTouchListener(new View.OnTouchListener() {
            private int initialX, initialY;
            private float initialTouchX, initialTouchY;
            private boolean isDragging = false;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        initialX = floatParams.x;
                        initialY = floatParams.y;
                        initialTouchX = event.getRawX();
                        initialTouchY = event.getRawY();
                        isDragging = false;
                        return false;
                    case MotionEvent.ACTION_MOVE:
                        int dx = Math.round(event.getRawX() - initialTouchX);
                        int dy = Math.round(event.getRawY() - initialTouchY);
                        if (Math.abs(dx) > 10 || Math.abs(dy) > 10) {
                            isDragging = true;
                            floatParams.x = initialX + dx;
                            floatParams.y = initialY + dy;
                            if (floatWeb != null) {
                                try {
                                    windowManager.updateViewLayout(floatWeb, floatParams);
                                } catch (Exception ignored) {}
                            }
                            return true;
                        }
                        return false;
                    case MotionEvent.ACTION_UP:
                        return isDragging;
                }
                return false;
            }
        });

        windowManager.addView(floatWeb, floatParams);
        floatWeb.loadUrl("file:///android_asset/index.html?mode=float&level=" + encodedLevel);
        moveTaskToBack(true);
    }

    private void setBubbleMode(boolean toBubble) {
        if (floatWeb == null || floatParams == null) return;
        if (toBubble) {
            floatParams.width = dp(72);
            floatParams.height = dp(72);
        } else {
            floatParams.width = dp(248);
            floatParams.height = dp(292);
        }
        try {
            windowManager.updateViewLayout(floatWeb, floatParams);
        } catch (Exception ignored) {}
    }

    private void showLaserOverlay() {
        removeLaserOverlay();
        laserWeb = new WebView(getApplicationContext());
        setupWebView(laserWeb, true);

        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                overlayType(),
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
        );
        lp.gravity = Gravity.TOP | Gravity.START;

        try {
            windowManager.addView(laserWeb, lp);
            laserWeb.loadUrl("file:///android_asset/index.html?mode=scanner");
        } catch (Exception ignored) {}

        removeLaserRunnable = this::removeLaserOverlay;
        mainHandler.postDelayed(removeLaserRunnable, 2200);
    }

    private void removeLaserOverlay() {
        if (removeLaserRunnable != null) {
            mainHandler.removeCallbacks(removeLaserRunnable);
            removeLaserRunnable = null;
        }
        if (laserWeb != null) {
            try {
                windowManager.removeView(laserWeb);
                laserWeb.destroy();
            } catch (Exception ignored) {}
            laserWeb = null;
        }
    }

    private void removeFloatingWindow() {
        if (floatWeb != null) {
            try {
                windowManager.removeView(floatWeb);
                floatWeb.destroy();
            } catch (Exception ignored) {}
            floatWeb = null;
        }
    }

    private class BridgeChromeClient extends WebChromeClient {
        @Override
        public boolean onJsPrompt(WebView view, String url, String message, String defaultValue, JsPromptResult result) {
            if (message == null || !message.startsWith("CMD:")) {
                return super.onJsPrompt(view, url, message, defaultValue, result);
            }

            if (message.equals("CMD:HAS_PERM")) {
                if (hasOverlayPermission()) {
                    result.confirm("YES");
                } else {
                    result.confirm("NO");
                    mainHandler.post(MainActivity.this::requestOverlayPermission);
                }
                return true;
            }

            if (message.startsWith("CMD:FLOAT:")) {
                final String level = message.substring("CMD:FLOAT:".length());
                result.confirm("OK");
                mainHandler.post(() -> showFloatingWindow(level));
                return true;
            }

            if (message.equals("CMD:BUBBLE:1")) {
                result.confirm("OK");
                mainHandler.post(() -> setBubbleMode(true));
                return true;
            }

            if (message.equals("CMD:BUBBLE:0")) {
                result.confirm("OK");
                mainHandler.post(() -> setBubbleMode(false));
                return true;
            }

            if (message.equals("CMD:LASER")) {
                result.confirm("OK");
                mainHandler.post(MainActivity.this::showLaserOverlay);
                return true;
            }

            if (message.equals("CMD:EXIT")) {
                result.confirm("OK");
                mainHandler.post(() -> {
                    removeLaserOverlay();
                    removeFloatingWindow();
                    finishAffinity();
                });
                return true;
            }

            result.confirm("");
            return true;
        }
    }

    @Override
    protected void onDestroy() {
        removeLaserOverlay();
        removeFloatingWindow();
        super.onDestroy();
    }
}
