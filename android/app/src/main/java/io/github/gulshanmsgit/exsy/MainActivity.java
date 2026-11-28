package io.github.gulshanmsgit.exsy;

import android.content.Intent;
import android.os.Bundle;
import android.webkit.WebView;

import androidx.activity.OnBackPressedCallback;

import com.getcapacitor.BridgeActivity;

import org.json.JSONObject;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        // Exsy's own plugin: real share sheet for PDFs / backups, WhatsApp / calls / email, clipboard, shared SMS
        registerPlugin(ExsySharePlugin.class);
        super.onCreate(savedInstanceState);
        keepSharedText(getIntent());   // opened by "Share → Exsy" from another app: the page picks it up at start

        // Phone's Back button = Back inside Exsy (close the open form, go to the previous screen).
        // Only when there is nothing left to go back to does Back leave the app.
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                WebView web = getBridge() != null ? getBridge().getWebView() : null;
                if (web == null) { leave(); return; }
                // Exsy decides (window.exsyBack in app.js): close the open form or go to the previous screen.
                // It answers "n" on Home - then Back leaves the app as usual.
                web.evaluateJavascript("(window.exsyBack && window.exsyBack()) ? 'y' : 'n'", answer -> {
                    if (answer == null || !answer.contains("y")) leave();
                });
            }
            private void leave() {
                setEnabled(false);
                getOnBackPressedDispatcher().onBackPressed();
                setEnabled(true);
            }
        });
    }

    // Exsy already open and something is shared to it again: hand the text straight to the page
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (keepSharedText(intent) && getBridge() != null && getBridge().getWebView() != null) {
            getBridge().getWebView().evaluateJavascript("window.exsyShared && window.exsyShared()", null);
        }
    }

    private boolean keepSharedText(Intent intent) {
        if (intent == null || !Intent.ACTION_SEND.equals(intent.getAction())) return false;
        CharSequence text = intent.getCharSequenceExtra(Intent.EXTRA_TEXT);
        if (text == null || text.length() == 0) return false;
        ExsySharePlugin.pendingShared = text.toString();
        intent.setAction(Intent.ACTION_MAIN);   // handle it only once
        return true;
    }
}
