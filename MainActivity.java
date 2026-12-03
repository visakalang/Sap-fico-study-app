package com.ficoacademy.app;

import android.Manifest;
import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.provider.Settings;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import java.io.InputStream;
import java.io.OutputStream;

public class MainActivity extends Activity {
    private WebView web;

    static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("fico", Context.MODE_PRIVATE);
    }

    static boolean safeName(String n) {
        return n != null && n.matches("[a-z0-9]+\\.pdf");
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        web.setWebChromeClient(new WebChromeClient());
        web.addJavascriptInterface(new Bridge(), "Native");
        setContentView(web);
        web.loadUrl("file:///android_asset/www/index.html");
        Reminders.createChannel(this);
        Reminders.scheduleAll(this);
    }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) web.goBack(); else super.onBackPressed();
    }

    private void askPermission() {
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
    }

    class Bridge {
        @JavascriptInterface
        public String load() { return prefs(MainActivity.this).getString("state", ""); }

        @JavascriptInterface
        public void save(String json) { prefs(MainActivity.this).edit().putString("state", json).apply(); }

        @JavascriptInterface
        public void setSummary(String text) { prefs(MainActivity.this).edit().putString("summary", text).apply(); }

        @JavascriptInterface
        public void setReminders(boolean on, String morning, String night, boolean weekly) {
            prefs(MainActivity.this).edit().putBoolean("on", on).putString("m", morning)
                    .putString("n", night).putBoolean("week", weekly).apply();
            Reminders.scheduleAll(MainActivity.this);
            if (on || weekly) runOnUiThread(() -> askPermission());
        }

        @JavascriptInterface
        public void testNotification() {
            runOnUiThread(() -> askPermission());
            Reminders.notify(MainActivity.this, 9, "Test reminder", "Notifications are working.");
        }

        @JavascriptInterface
        public void soundSettings() {
            runOnUiThread(() -> startActivity(new Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName())
                    .putExtra(Settings.EXTRA_CHANNEL_ID, Reminders.CHANNEL)));
        }

        @JavascriptInterface
        public void openPdf(String name) {
            if (!safeName(name)) return;
            runOnUiThread(() -> startActivity(new Intent(MainActivity.this, PdfActivity.class).putExtra("name", name)));
        }

        @JavascriptInterface
        public boolean downloadPdf(String name) {
            if (!safeName(name)) return false;
            ContentResolver r = getContentResolver();
            ContentValues v = new ContentValues();
            v.put(MediaStore.Downloads.DISPLAY_NAME, "SAP_FICO_" + name);
            v.put(MediaStore.Downloads.MIME_TYPE, "application/pdf");
            v.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
            Uri uri = r.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
            if (uri == null) return false;
            try (InputStream in = getAssets().open("www/pdf/" + name);
                 OutputStream out = r.openOutputStream(uri)) {
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                return true;
            } catch (Exception e) {
                r.delete(uri, null, null);
                return false;
            }
        }
    }
}
