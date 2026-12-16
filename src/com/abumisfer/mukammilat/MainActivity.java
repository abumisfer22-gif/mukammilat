package com.abumisfer.mukammilat;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
public class MainActivity extends Activity {
  private WebView w;
  private ValueCallback<Uri[]> fileCb;
  public class Bridge {
    @JavascriptInterface public void schedule2(String json) {
      getSharedPreferences(Alarms.PREFS, MODE_PRIVATE).edit().putString("plan", json).apply();
      Alarms.schedule(MainActivity.this);
      Widget.update(MainActivity.this);
    }
    @JavascriptInterface public void setStates(String date, String json) {
      try {
        org.json.JSONObject o = new org.json.JSONObject(json);
        android.app.NotificationManager nm = (android.app.NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        for (String p : Alarms.PERIODS) {
          boolean v = o.optBoolean(p, false);
          Alarms.setDone(MainActivity.this, p, date, v);
          if (v) nm.cancel(Alarms.base(p));
        }
      } catch (Exception e) {}
      Widget.update(MainActivity.this);
    }
    @JavascriptInterface public String getState(String date) {
      android.content.SharedPreferences p = Alarms.prefs(MainActivity.this);
      org.json.JSONObject o = new org.json.JSONObject();
      try { for (String k : Alarms.PERIODS) o.put(k, p.getBoolean("done_" + k + "_" + date, false)); } catch (Exception e) {}
      return o.toString();
    }
    @JavascriptInterface public void setLoud(boolean v) { Alarms.prefs(MainActivity.this).edit().putBoolean("loud", v).apply(); }
    @JavascriptInterface public boolean isLoud() { return Reminder.loud(MainActivity.this); }
    @JavascriptInterface public void testNotify() {
      Reminder.show(MainActivity.this, "test", "تجربة التنبيه", "هذا صوت تنبيه مكملاتي. اضغط «أخذتها» للتجربة.");
    }
    @JavascriptInterface public void share(String text) {
      Intent i = new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text).putExtra(Intent.EXTRA_SUBJECT, "نسخة احتياطية - مكملاتي");
      startActivity(Intent.createChooser(i, "حفظ النسخة الاحتياطية"));
    }
    @JavascriptInterface public void askPermission() { runOnUiThread(() -> requestNotif()); }
    @JavascriptInterface public boolean canNotify() {
      return Build.VERSION.SDK_INT < 33 || checkSelfPermission("android.permission.POST_NOTIFICATIONS") == 0;
    }
  }
  private void requestNotif() {
    if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != 0)
      requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
  }
  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    w = new WebView(this);
    WebSettings s = w.getSettings();
    s.setJavaScriptEnabled(true);
    s.setDomStorageEnabled(true);
    s.setTextZoom(100);
    w.setOverScrollMode(WebView.OVER_SCROLL_NEVER);
    w.setBackgroundColor(0);
    w.addJavascriptInterface(new Bridge(), "Android");
    w.setWebViewClient(new WebViewClient() {
      @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
        Uri u = r.getUrl();
        if ("file".equals(u.getScheme())) return false;
        try { startActivity(new Intent(Intent.ACTION_VIEW, u)); } catch (Exception e) {}
        return true;
      }
    });
    w.setWebChromeClient(new WebChromeClient() {
      @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams fp) {
        if (fileCb != null) fileCb.onReceiveValue(null);
        fileCb = cb;
        try { startActivityForResult(fp.createIntent(), 7); } catch (Exception e) { fileCb = null; return false; }
        return true;
      }
    });
    setContentView(w);
    requestNotif();
    Alarms.schedule(this);
    if (b != null) w.restoreState(b); else w.loadUrl("file:///android_asset/index.html");
  }
  @Override protected void onActivityResult(int rq, int rc, Intent data) {
    super.onActivityResult(rq, rc, data);
    if (rq == 7 && fileCb != null) { fileCb.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(rc, data)); fileCb = null; }
  }
  @Override protected void onResume() { super.onResume(); if (w != null) w.evaluateJavascript("window.pullAndroid&&pullAndroid()", null); }
  @Override public void onBackPressed() { if (w.canGoBack()) w.goBack(); else super.onBackPressed(); }
  @Override protected void onSaveInstanceState(Bundle o) { super.onSaveInstanceState(o); w.saveState(o); }
}
