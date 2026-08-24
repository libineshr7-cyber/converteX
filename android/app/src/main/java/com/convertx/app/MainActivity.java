package com.convertx.app;

import android.content.ContentValues;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Base64;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;

import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setupNativeDownload();
    }

    @Override
    public void onStart() {
        super.onStart();
        setupNativeDownload();
    }

    @Override
    public void onResume() {
        super.onResume();
        setupNativeDownload();
    }

    private void setupNativeDownload() {
        try {
            WebView webView = getBridge().getWebView();
            if (webView != null) {
                webView.addJavascriptInterface(new DownloadInterface(), "AndroidNative");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public class DownloadInterface {
        @JavascriptInterface
        public void saveFile(final String base64, final String filename) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    try {
                        byte[] decodedBytes = Base64.decode(base64, Base64.DEFAULT);
                        boolean success = false;
                        
                        String mimeType = "application/octet-stream";
                        String lowerName = filename.toLowerCase();
                        if (lowerName.endsWith(".pdf")) mimeType = "application/pdf";
                        else if (lowerName.endsWith(".png")) mimeType = "image/png";
                        else if (lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg")) mimeType = "image/jpeg";
                        else if (lowerName.endsWith(".webp")) mimeType = "image/webp";
                        else if (lowerName.endsWith(".docx")) mimeType = "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
                        else if (lowerName.endsWith(".zip")) mimeType = "application/zip";
                        else if (lowerName.endsWith(".txt")) mimeType = "text/plain";

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            ContentValues values = new ContentValues();
                            values.put(MediaStore.Downloads.DISPLAY_NAME, filename);
                            values.put(MediaStore.Downloads.MIME_TYPE, mimeType);
                            values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);

                            Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                            if (uri != null) {
                                OutputStream outputStream = getContentResolver().openOutputStream(uri);
                                if (outputStream != null) {
                                    outputStream.write(decodedBytes);
                                    outputStream.close();
                                    success = true;
                                }
                            }
                        } else {
                            File dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                            if (!dir.exists()) dir.mkdirs();
                            File file = new File(dir, filename);
                            FileOutputStream os = new FileOutputStream(file);
                            os.write(decodedBytes);
                            os.close();
                            success = true;
                        }

                        if (success) {
                            Toast.makeText(MainActivity.this, "⬇ Saved to Downloads: " + filename, Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(MainActivity.this, "Failed to save file", Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(MainActivity.this, "Download Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                }
            });
        }
    }
}
