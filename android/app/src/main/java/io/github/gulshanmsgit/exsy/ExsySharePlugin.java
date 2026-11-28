package io.github.gulshanmsgit.exsy;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.util.Base64;

import androidx.core.content.FileProvider;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

import java.io.File;
import java.io.FileOutputStream;

/**
 * Sharing for the Android app. The app's web view has no "share" or "download" of its own, so:
 *  - shareFile: writes the file (PDF, backup, CSV) into the app's private cache and opens the phone's share
 *    sheet with it (WhatsApp, Gmail, Drive, "Save to Files"…), optionally with a message.
 *  - openUrl: opens WhatsApp (wa.me), phone calls (tel:), email (mailto:) and web pages in the right app.
 * Files stay in the app's cache folder; only the app the person picks gets read access to that one file.
 */
@CapacitorPlugin(name = "ExsyShare")
public class ExsySharePlugin extends Plugin {

    @PluginMethod
    public void shareFile(PluginCall call) {
        String data = call.getString("base64");
        String name = call.getString("fileName", "exsy-file");
        String mime = call.getString("mimeType", "application/octet-stream");
        String text = call.getString("text", "");
        String title = call.getString("title", "Share");
        if (data == null) { call.reject("No file"); return; }
        try {
            File dir = new File(getContext().getCacheDir(), "shared");
            if (!dir.exists() && !dir.mkdirs()) { call.reject("Could not prepare the file"); return; }
            // keep the file name simple and safe
            String safe = name.replaceAll("[^A-Za-z0-9._-]", "_");
            File file = new File(dir, safe);
            try (FileOutputStream out = new FileOutputStream(file)) { out.write(Base64.decode(data, Base64.DEFAULT)); }
            Uri uri = FileProvider.getUriForFile(getContext(), getContext().getPackageName() + ".fileprovider", file);

            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType(mime);
            send.putExtra(Intent.EXTRA_STREAM, uri);
            if (text != null && !text.isEmpty()) send.putExtra(Intent.EXTRA_TEXT, text);
            send.putExtra(Intent.EXTRA_SUBJECT, title);
            send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            Intent chooser = Intent.createChooser(send, title);
            chooser.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            getActivity().startActivity(chooser);
            call.resolve();
        } catch (Exception e) {
            call.reject("Could not share: " + e.getMessage());
        }
    }

    // Text another app shared into Exsy (e.g. a bank SMS from Messages); MainActivity puts it here
    static String pendingShared = null;

    /** Returns (once) the text shared into Exsy, or "" when there is none. */
    @PluginMethod
    public void takeSharedText(PluginCall call) {
        JSObject r = new JSObject();
        r.put("text", pendingShared == null ? "" : pendingShared);
        pendingShared = null;
        call.resolve(r);
    }

    /** Reads the text on the clipboard (the web view is not allowed to). Only when the person taps the button. */
    @PluginMethod
    public void readClipboard(PluginCall call) {
        getActivity().runOnUiThread(() -> {
            JSObject r = new JSObject();
            try {
                android.content.ClipboardManager cm = (android.content.ClipboardManager) getContext().getSystemService(android.content.Context.CLIPBOARD_SERVICE);
                String text = "";
                if (cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip() != null && cm.getPrimaryClip().getItemCount() > 0) {
                    CharSequence t = cm.getPrimaryClip().getItemAt(0).coerceToText(getContext());
                    text = t == null ? "" : t.toString();
                }
                r.put("text", text);
                call.resolve(r);
            } catch (Exception e) {
                call.reject("Could not read the clipboard");
            }
        });
    }

    @PluginMethod
    public void openUrl(PluginCall call) {
        String url = call.getString("url");
        if (url == null || !(url.startsWith("https://") || url.startsWith("http://") || url.startsWith("tel:") || url.startsWith("mailto:"))) {
            call.reject("Not allowed");
            return;
        }
        try {
            Intent view = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            view.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            getActivity().startActivity(view);
            JSObject r = new JSObject(); r.put("opened", true);
            call.resolve(r);
        } catch (ActivityNotFoundException e) {
            call.reject(url.startsWith("https://wa.me") ? "WhatsApp is not installed" : "No app can open this");
        }
    }
}
