package io.github.hugotcy.jausou;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.provider.DocumentsContract;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/** 以 WebView 顯示 app。所有檔案都在 assets 內，不會從網站載入；只有更新匯率、登入和同步時需要網絡。 */
public class MainActivity extends Activity {
  // 和網站使用相同網址，但由 assets 提供檔案
  private static final String HOST = "hugotcy.github.io", ROOT = "/Jausou/";
  private static final int OPEN = 1, SAVE = 2;

  private WebView web;
  private ValueCallback<Uri[]> picking;
  private byte[] saving;
  private long gone;
  private String login = ""; // 瀏覽器交回的登入結果（已加密），等待網頁取用

  @Override protected void onCreate(Bundle state) {
    super.onCreate(state);
    if ((getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0) WebView.setWebContentsDebuggingEnabled(true);
    if (state == null) keepLogin(getIntent());
    open(state);
  }

  @Override protected void onNewIntent(Intent i) {
    super.onNewIntent(i);
    if (keepLogin(i)) web.evaluateJavascript("window.jausouLogin&&jausouLogin()", null);
  }

  private boolean keepLogin(Intent i) {
    Uri u = i == null ? null : i.getData();
    if (u == null || !"jausou".equals(u.getScheme()) || !u.isHierarchical() || (i.getFlags() & Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY) != 0) return false;
    String d = u.getQueryParameter("d");
    if (d == null || d.length() > 20000) return false;
    synchronized (this) { login = d; }
    return true;
  }

  private void open(Bundle state) {
    web = new WebView(this);
    web.setBackgroundColor(getColor(R.color.navy));
    WebSettings s = web.getSettings();
    s.setJavaScriptEnabled(true);
    s.setDomStorageEnabled(true);
    s.setAllowFileAccess(false);
    s.setAllowContentAccess(false);
    s.setTextZoom(100);
    web.addJavascriptInterface(new Bridge(), "JausouApp");
    web.setWebViewClient(new Client());
    web.setWebChromeClient(new Chrome());
    setContentView(web);
    if (Build.VERSION.SDK_INT >= 27) bottom(false);
    if (state == null || web.restoreState(state) == null) web.loadUrl("https://" + HOST + ROOT);
  }

  @Override protected void onSaveInstanceState(Bundle out) { super.onSaveInstanceState(out); web.saveState(out); }

  @Override protected void onResume() { super.onResume(); web.onResume(); }

  @Override protected void onPause() { web.onPause(); super.onPause(); }

  @Override protected void onDestroy() { web.destroy(); super.onDestroy(); }

  @Override public void onBackPressed() {
    if (web.canGoBack()) web.goBack(); else moveTaskToBack(true);
  }

  @Override protected void onActivityResult(int code, int result, Intent data) {
    Uri uri = result == RESULT_OK && data != null ? data.getData() : null;
    if (code == OPEN && picking != null) {
      picking.onReceiveValue(uri == null ? null : new Uri[] { uri });
      picking = null;
    } else if (code == SAVE) {
      boolean ok = false;
      if (uri != null && saving != null) {
        try (OutputStream out = getContentResolver().openOutputStream(uri, "wt")) { out.write(saving); ok = true; }
        catch (IOException | RuntimeException e) { ok = false; }
      }
      if (uri != null && !ok) {
        // 不留下空白或不完整的備份檔
        try { DocumentsContract.deleteDocument(getContentResolver(), uri); } catch (IOException | RuntimeException e) { /* 該位置不支援刪除 */ }
        Toast.makeText(this, "未能儲存檔案，請再匯出一次", Toast.LENGTH_LONG).show();
      }
      saving = null;
      saved(ok);
    } else super.onActivityResult(code, result, data);
  }

  private void bottom(boolean dark) {
    View v = getWindow().getDecorView(); int light = View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR, now = v.getSystemUiVisibility();
    v.setSystemUiVisibility(dark ? now & ~light : now | light);
    getWindow().setNavigationBarColor(getColor(dark ? R.color.shade : R.color.paper));
  }

  private void noFiles() { Toast.makeText(this, "找不到「檔案」程式，未能選擇檔案", Toast.LENGTH_LONG).show(); }

  private void saved(boolean ok) { web.evaluateJavascript("window.jausouSaved&&jausouSaved(" + ok + ")", null); }

  /** 網頁可以使用的原生功能 */
  private class Bridge {
    @JavascriptInterface public void save(String name, String type, String text) {
      runOnUiThread(() -> {
        saving = text.getBytes(StandardCharsets.UTF_8);
        Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType(type).putExtra(Intent.EXTRA_TITLE, name);
        try { startActivityForResult(i, SAVE); } catch (ActivityNotFoundException e) { saving = null; saved(false); noFiles(); }
      });
    }

    /** 打開轉盤時，手機底部的導覽列跟隨畫面變深 */
    @JavascriptInterface public void bar(boolean dark) { if (Build.VERSION.SDK_INT >= 27) runOnUiThread(() -> bottom(dark)); }

    /** 輕震一下。系統的觸感回饋在部分手機上弱得感覺不到，所以直接使用震動馬達 */
    @JavascriptInterface public void buzz(boolean strong) {
      Vibrator v = getSystemService(Vibrator.class);
      if (v == null || !v.hasVibrator()) return;
      v.vibrate(Build.VERSION.SDK_INT >= 29 ? VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK)
          : VibrationEffect.createOneShot(strong ? 22 : 18, VibrationEffect.DEFAULT_AMPLITUDE));
    }

    /** 用瀏覽器開啟登入頁 */
    @JavascriptInterface public void browse(String url) {
      if (!url.startsWith("https://" + HOST + ROOT)) return;
      runOnUiThread(() -> {
        try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)).addCategory(Intent.CATEGORY_BROWSABLE)); }
        catch (ActivityNotFoundException e) { Toast.makeText(MainActivity.this, "找不到瀏覽器，未能登入", Toast.LENGTH_LONG).show(); }
      });
    }

    /** 取走登入結果；每個結果只可取一次 */
    @JavascriptInterface public String takeLogin() {
      synchronized (MainActivity.this) { String d = login; login = ""; return d; }
    }

    @JavascriptInterface public void copy(String text) {
      runOnUiThread(() -> getSystemService(ClipboardManager.class).setPrimaryClip(ClipData.newPlainText("找數", text)));
    }
  }

  private class Chrome extends WebChromeClient {
    @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> done, FileChooserParams params) {
      if (picking != null) picking.onReceiveValue(null);
      picking = done;
      try { startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"), OPEN); }
      catch (ActivityNotFoundException e) { picking = null; done.onReceiveValue(null); noFiles(); }
      return true;
    }
  }

  private class Client extends WebViewClient {
    @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest q) {
      Uri u = q.getUrl();
      if (!HOST.equals(u.getHost())) return null;
      String path = u.getPath() == null ? "" : u.getPath();
      if (path.startsWith(ROOT)) {
        String name = path.length() == ROOT.length() ? "index.html" : path.substring(ROOT.length());
        try {
          InputStream in = getAssets().open("www/" + name);
          return new WebResourceResponse(mime(name), text(name) ? "utf-8" : null, in);
        } catch (IOException e) { /* 沒有這個檔案 */ }
      }
      return new WebResourceResponse("text/plain", "utf-8", 404, "Not Found", null, new ByteArrayInputStream(new byte[0]));
    }

    /** 系統可能因記憶體不足而結束繪圖程序。資料已儲存，重新載入即可；短時間內再次發生便關閉 app */
    @Override public boolean onRenderProcessGone(WebView v, RenderProcessGoneDetail detail) {
      long now = SystemClock.elapsedRealtime();
      boolean again = gone > 0 && now - gone < 10000;
      gone = now;
      picking = null;
      setContentView(new View(MainActivity.this));
      v.destroy();
      open(null);
      if (again) finish();
      return true;
    }

    /** 其他網址交由瀏覽器開啟，不會在 app 內載入 */
    @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest q) {
      Uri u = q.getUrl();
      if (HOST.equals(u.getHost()) && u.getPath() != null && u.getPath().startsWith(ROOT)) return false;
      if ("https".equals(u.getScheme())) try { startActivity(new Intent(Intent.ACTION_VIEW, u)); } catch (ActivityNotFoundException e) { /* 沒有瀏覽器 */ }
      return true;
    }

    private boolean text(String n) { return n.endsWith(".html") || n.endsWith(".js") || n.endsWith(".css") || n.endsWith(".json"); }

    private String mime(String n) {
      if (n.endsWith(".html")) return "text/html";
      if (n.endsWith(".js")) return "text/javascript";
      if (n.endsWith(".css")) return "text/css";
      if (n.endsWith(".json")) return "application/json";
      if (n.endsWith(".png")) return "image/png";
      if (n.endsWith(".woff2")) return "font/woff2";
      return "application/octet-stream";
    }
  }
}
