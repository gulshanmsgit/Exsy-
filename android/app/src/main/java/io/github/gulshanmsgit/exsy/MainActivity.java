package io.github.gulshanmsgit.exsy;

import android.os.Bundle;

import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        // Exsy's own plugin: real share sheet for PDFs / backups and opening WhatsApp, calls and email
        registerPlugin(ExsySharePlugin.class);
        super.onCreate(savedInstanceState);
    }
}
