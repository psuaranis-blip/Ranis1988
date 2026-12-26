package ru.kolobok.game;
import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebView;
public class MainActivity extends Activity {
  WebView v;
  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    v = new WebView(this);
    v.getSettings().setJavaScriptEnabled(true);
    v.getSettings().setDomStorageEnabled(true);
    v.getSettings().setAllowFileAccess(true);
    v.getSettings().setMediaPlaybackRequiresUserGesture(false);
    setContentView(v);
    v.loadUrl("file:///android_asset/index.html");
  }
  @Override protected void onPause() { super.onPause(); v.onPause(); v.pauseTimers(); }
  @Override protected void onResume() { super.onResume(); v.onResume(); v.resumeTimers(); }
}
