package br.oca.show;

import android.app.Activity;
import android.content.ClipData;
import android.content.ContentValues;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.WindowManager;
import android.webkit.*;
import android.widget.Toast;
import java.io.OutputStream;

public class MainActivity extends Activity {
    private static final String HOME = "https://dock2a.github.io/oca-studio/show/";
    private WebView web;
    private ValueCallback<Uri[]> files;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        web = new WebView(this);
        web.setBackgroundColor(0xFF08090D);
        setContentView(web);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        web.addJavascriptInterface(this, "Android");
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                String u=r.getUrl().toString();
                return !(u.startsWith(HOME)||u.startsWith("https://accounts.google.com/"));
            }
            @Override public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
                if (r.isForMainFrame())
                    Toast.makeText(MainActivity.this, "Na primeira vez, abra com internet.", Toast.LENGTH_LONG).show();
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p) {
                if (files != null) files.onReceiveValue(null);
                files = cb;
                boolean image = String.join(",", p.getAcceptTypes()).startsWith("image");
                Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType(image ? "image/*" : "*/*");
                i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, !image);
                startActivityForResult(i, 1);
                return true;
            }
        });
        web.loadUrl(HOME);
    }

    @Override protected void onActivityResult(int code, int result, Intent data) {
        if (code != 1 || files == null) return;
        Uri[] uris = null;
        if (result == RESULT_OK && data != null) {
            ClipData c = data.getClipData();
            if (c != null) {
                uris = new Uri[c.getItemCount()];
                for (int i = 0; i < uris.length; i++) uris[i] = c.getItemAt(i).getUri();
            } else if (data.getData() != null) uris = new Uri[]{data.getData()};
        }
        files.onReceiveValue(uris);
        files = null;
    }

    @JavascriptInterface public void savePdf(String base64) {
        String message = "PDF salvo em Downloads.";
        try {
            ContentValues v = new ContentValues();
            v.put(MediaStore.Downloads.DISPLAY_NAME, "repertorio.pdf");
            v.put(MediaStore.Downloads.MIME_TYPE, "application/pdf");
            v.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
            Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
            try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                out.write(Base64.decode(base64, Base64.DEFAULT));
            }
        } catch (Exception e) {
            message = "Não consegui salvar o PDF.";
        }
        String text = message;
        runOnUiThread(() -> Toast.makeText(this, text, Toast.LENGTH_LONG).show());
    }

    /* o botão voltar só minimiza, para não fechar o show sem querer */
    @Override public void onBackPressed() { moveTaskToBack(true); }
}
