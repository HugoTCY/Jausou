package io.github.hugotcy.jausou;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/** 以 WebView 顯示 app。所有檔案都在 assets 內，不會從網站載入；只有更新匯率時需要網絡。 */
public class MainActivity extends Activity {
  // 和網站使用相同網址，但由 assets 提供檔案
  private static final String HOST = "hugotcy.github.io", ROOT = "/Jausou/";
  private static final int OPEN = 1, SAVE = 2;

  private WebView web;
  private ValueCallback<Uri[]> picking;
  private byte[] saving;

  @Override protected void onCreate(Bundle state) {
    super.onCreate(state);
    if ((getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0) WebView.setWebContentsDebuggingEnabled(true);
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
      saving = null;
      saved(ok);
    } else super.onActivityResult(code, result, data);
  }

  private void saved(boolean ok) { web.evaluateJavascript("window.jausouSaved&&jausouSaved(" + ok + ")", null); }

  /** 網頁可以使用的原生功能 */
  private class Bridge {
    @JavascriptInterface public void save(String name, String type, String text) {
      runOnUiThread(() -> {
        saving = text.getBytes(StandardCharsets.UTF_8);
        Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType(type).putExtra(Intent.EXTRA_TITLE, name);
        try { startActivityForResult(i, SAVE); } catch (ActivityNotFoundException e) { saving = null; saved(false); }
      });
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
      catch (ActivityNotFoundException e) { picking = null; done.onReceiveValue(null); }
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
