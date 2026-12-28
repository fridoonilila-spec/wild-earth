package ir.frd.wildearth;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.webkit.*;
import java.io.ByteArrayInputStream;
import java.io.IOException;

/** نسخه‌ی فروشگاه: همه‌ی فایل‌های بازی داخل خود برنامه است و بدون اینترنت اجرا می‌شود. */
public class MainActivity extends Activity {
    // نشانی ساختگی؛ .invalid هرگز به اینترنت وصل نمی‌شود
    private static final String HOST = "wildearth.invalid";
    private static final String GAME = "https://" + HOST + "/";
    private WebView web;

    private WebResourceResponse local(WebResourceRequest r) {
        if (!HOST.equals(r.getUrl().getHost())) return null;
        String path = r.getUrl().getPath();
        if (path == null || path.equals("/")) path = "/index.html";
        if (!path.contains("..")) {
            try {
                String mime = path.endsWith(".html") ? "text/html" : path.endsWith(".js") ? "text/javascript"
                    : path.endsWith(".json") || path.endsWith(".webmanifest") ? "application/json"
                    : path.endsWith(".png") ? "image/png" : path.endsWith(".mp3") ? "audio/mpeg" : "application/octet-stream";
                return new WebResourceResponse(mime, "utf-8", getAssets().open("game" + path));
            } catch (IOException e) { /* پایین 404 برمی‌گردد */ }
        }
        return new WebResourceResponse("text/plain", "utf-8", 404, "Not Found", null, new ByteArrayInputStream(new byte[0]));
    }

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        ServiceWorkerController.getInstance().setServiceWorkerClient(new ServiceWorkerClient() {
            @Override public WebResourceResponse shouldInterceptRequest(WebResourceRequest r) { return local(r); }
        });
        web = new WebView(this);
        web.setBackgroundColor(0xFF0A0E16);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setTextZoom(100);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient() {
            @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) { return local(r); }
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                return !HOST.equals(r.getUrl().getHost());
            }
            @Override public void onPageFinished(WebView v, String url) {
                v.evaluateJavascript("var b=document.getElementById('install');if(b)b.remove();", null);
            }
        });
        setContentView(web);
        web.loadUrl(GAME);
    }

    @Override public void onWindowFocusChanged(boolean focus) {
        super.onWindowFocusChanged(focus);
        if (focus) getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
    }
    @Override protected void onPause() { super.onPause(); web.onPause(); web.pauseTimers(); }
    @Override protected void onResume() { super.onResume(); web.onResume(); web.resumeTimers(); }
    @Override public void onBackPressed() {
        new AlertDialog.Builder(this).setMessage("از بازی خارج می‌شوی؟")
            .setPositiveButton("خروج", (d, w) -> finish()).setNegativeButton("ادامه", null).show();
    }
}
