package com.bitoffline.companion;

import android.app.Activity;
import android.os.Bundle;
import android.os.BatteryManager;
import android.os.Handler;
import android.os.Looper;
import android.content.Intent;
import android.content.IntentFilter;
import android.view.View;
import android.view.WindowManager;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

public final class MainActivity extends Activity {
    private WebView web;
    private boolean ready;
    private final Handler batteryHandler = new Handler(Looper.getMainLooper());
    private final Runnable batteryPoll = new Runnable() {
        @Override public void run() {
            if (ready && web != null) {
                Intent i = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
                if (i != null) {
                    int level = i.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
                    int scale = i.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
                    int plugged = i.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0);
                    int percent = level < 0 || scale <= 0 ? -1 : (100 * level / scale);
                    web.evaluateJavascript("window.bitBattery(" + percent + "," + (plugged != 0) + ")", null);
                }
            }
            batteryHandler.postDelayed(this, 30000);
        }
    };
    private static final String PAGE = "https://bit.local/index.html";
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        web = new WebView(this);
        web.setBackgroundColor(0xff080a0e);
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setJavaScriptCanOpenWindowsAutomatically(false);
        settings.setSupportMultipleWindows(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        settings.setBlockNetworkLoads(true);
        web.setWebChromeClient(new WebChromeClient());
        // Every external request is rejected; the main document is loaded from the bundled asset.
        // The app also lacks Android's INTERNET permission.
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) { return !PAGE.equals(request.getUrl().toString()); }
            @Override public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                return new WebResourceResponse("text/plain", "UTF-8", 403, "Forbidden", java.util.Collections.emptyMap(), new ByteArrayInputStream(new byte[0]));
            }
            @Override public void onPageFinished(WebView view, String url) { ready = PAGE.equals(url); }
        });
        setContentView(web);
        immersive();
        // Load bundled HTML directly with a stable, synthetic local origin for localStorage.
        try (InputStream input = getAssets().open("index.html"); ByteArrayOutputStream buffer = new ByteArrayOutputStream()) {
            byte[] chunk = new byte[8192]; int n;
            while ((n = input.read(chunk)) != -1) buffer.write(chunk, 0, n);
            web.loadDataWithBaseURL(PAGE, new String(buffer.toByteArray(), StandardCharsets.UTF_8), "text/html", "UTF-8", null);
        } catch (IOException e) { web.loadData("Bit could not load its bundled interface.", "text/plain", "UTF-8"); }
    }
    private void immersive() {
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
    }
    @Override public void onWindowFocusChanged(boolean focus) { super.onWindowFocusChanged(focus); if (focus) immersive(); }
    @Override protected void onPause() { batteryHandler.removeCallbacks(batteryPoll); if (ready) web.evaluateJavascript("window.bitVisibility(false)",null); web.onPause(); super.onPause(); }
    @Override protected void onResume() { super.onResume(); batteryHandler.removeCallbacks(batteryPoll); batteryHandler.post(batteryPoll); if(web!=null){web.onResume(); if(ready)web.evaluateJavascript("window.bitVisibility(true)",null);} immersive(); }
    @Override public void onBackPressed(){ if(ready)web.evaluateJavascript("window.bitBack()",null); }
    @Override protected void onDestroy(){ batteryHandler.removeCallbacks(batteryPoll); if(web!=null){web.destroy();web=null;}super.onDestroy(); }
}
