package com.abumisfer.mukammilat;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
public class MainActivity extends Activity {
  private WebView w;
  public class Bridge {
    @JavascriptInterface public void schedule(int asr, int mag, String magName) {
      getSharedPreferences(Alarms.PREFS, MODE_PRIVATE).edit()
        .putInt("asr", asr).putInt("mag", mag).putString("magName", magName).putBoolean("on", true).apply();
      Alarms.schedule(MainActivity.this);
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
    w.addJavascriptInterface(new Bridge(), "Android");
    w.setWebViewClient(new WebViewClient() {
      @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
        Uri u = r.getUrl();
        if ("file".equals(u.getScheme())) return false;
        try { startActivity(new Intent(Intent.ACTION_VIEW, u)); } catch (Exception e) {}
        return true;
      }
    });
    setContentView(w);
    requestNotif();
    Alarms.schedule(this);
    if (b != null) w.restoreState(b); else w.loadUrl("file:///android_asset/index.html");
  }
  @Override public void onBackPressed() { if (w.canGoBack()) w.goBack(); else super.onBackPressed(); }
  @Override protected void onSaveInstanceState(Bundle o) { super.onSaveInstanceState(o); w.saveState(o); }
}
