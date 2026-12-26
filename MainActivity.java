package com.parley.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.webkit.*;
import android.widget.EditText;

public class MainActivity extends Activity {
    private WebView web;
    private SharedPreferences prefs;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("parley", MODE_PRIVATE);
        web = new WebView(this);
        web.setFitsSystemWindows(true);
        web.getSettings().setJavaScriptEnabled(true);
        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient() {
            @Override public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
                if (r.isForMainFrame()) askServer();
            }
        });
        setContentView(web);
        String url = prefs.getString("url", null);
        if (url == null) askServer(); else web.loadUrl(url);
    }

    private void askServer() {
        EditText input = new EditText(this);
        input.setHint("http://192.168.1.5:3000");
        input.setText(prefs.getString("url", ""));
        new AlertDialog.Builder(this).setTitle("Server address").setView(input).setCancelable(false)
            .setPositiveButton("Connect", (d, w) -> {
                String url = input.getText().toString().trim();
                if (!url.startsWith("http")) url = "http://" + url;
                prefs.edit().putString("url", url).apply();
                web.loadUrl(url);
            }).show();
    }
}
