package ir.arsh.wildearth;

import android.app.Activity;
import android.app.AlertDialog;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.webkit.*;

/** پوسته‌ی برنامه: بازی را تمام‌صفحه اجرا می‌کند؛ نسخه‌ی تازه خودکار می‌رسد. */
public class MainActivity extends Activity {
    private static final String GAME = "https://fridoonilila-spec.github.io/wild-earth/";
    private WebView web;

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        web = new WebView(this);
        web.setBackgroundColor(0xFF0A0E16);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setTextZoom(100);
        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                String host = r.getUrl().getHost();
                return !Uri.parse(GAME).getHost().equals(host);
            }
            @Override public void onPageFinished(WebView v, String url) {
                v.evaluateJavascript("var b=document.getElementById('install');if(b)b.remove();", null);
            }
            @Override public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
                if (!r.isForMainFrame()) return;
                String page = "<html dir=rtl><body style='background:#0a0e16;color:#f4deb0;font-family:sans-serif;text-align:center;padding-top:18vh'>"
                    + "<h2>به اینترنت وصل نیستی</h2><p>بار اول برای دریافت بازی اینترنت لازم است.</p>"
                    + "<a href='" + GAME + "' style='display:inline-block;padding:12px 30px;border-radius:12px;background:#d9ad55;color:#161006;text-decoration:none'>دوباره</a></body></html>";
                v.loadDataWithBaseURL(GAME, page, "text/html", "utf-8", null);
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
