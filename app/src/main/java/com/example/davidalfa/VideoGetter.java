package com.example.davidalfa;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.provider.MediaStore;
import android.util.Log;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContract;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public class VideoGetter {

    private static final String TAG = "VideoGetter";

    private final AppCompatActivity activity;
    private final ActivityResultLauncher<Void> videoLauncher;

    private Uri videoUri;
    private byte[] videoBytes;
    private String mimeType;
    private Runnable onReadyCallback;

    public static class CaptureContract extends ActivityResultContract<Void, Uri> {
        @NonNull
        @Override
        public Intent createIntent(@NonNull Context context, Void input) {
            return new Intent(MediaStore.ACTION_VIDEO_CAPTURE);
        }

        @Override
        public Uri parseResult(int resultCode, @Nullable Intent intent) {
            if (resultCode == Activity.RESULT_OK && intent != null) {
                return intent.getData();
            }
            return null;
        }
    }

    public VideoGetter(AppCompatActivity activity) {
        this.activity = activity;

        this.videoLauncher = activity.registerForActivityResult(new CaptureContract(), new ActivityResultCallback<Uri>() {
            @Override
            public void onActivityResult(Uri uri) {
                if (uri != null) {
                    videoUri = uri;
                    loadVideoBytes(uri);
                } else {
                    Log.d(TAG, "Video capture cancelled.");
                }
            }
        });
    }

    public void launch(Runnable onReady) {
        this.onReadyCallback = onReady;
        Log.d(TAG, "Launching camera...");
        videoLauncher.launch(null);
    }

    public void launch() {
        launch(null);
    }

    private void loadVideoBytes(final Uri uri) {
        Log.d(TAG, "Loading video bytes from URI: " + uri);

        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                InputStream inputStream = null;
                try {
                    inputStream = activity.getContentResolver().openInputStream(uri);
                    ByteArrayOutputStream byteBuffer = new ByteArrayOutputStream();

                    byte[] buffer = new byte[8192];
                    int len;
                    while ((len = inputStream.read(buffer)) != -1) {
                        byteBuffer.write(buffer, 0, len);
                    }
                    if (inputStream != null) {
                        inputStream.close();
                    }

                    videoBytes = byteBuffer.toByteArray();
                    mimeType = activity.getContentResolver().getType(uri);
                    if (mimeType == null) {
                        mimeType = "video/mp4";
                    }

                    Log.d(TAG, "Successfully loaded video (" + (videoBytes.length / (1024 * 1024)) + " MB)");

                    if (onReadyCallback != null) {
                        activity.runOnUiThread(onReadyCallback);
                    }

                } catch (final Exception e) {
                    if (inputStream != null) {
                        try {
                            inputStream.close();
                        } catch (Exception ignored) {}
                    }
                    Log.e(TAG, "Error loading video bytes", e);
                }
            }
        });
        thread.start();
    }

    // --- Getters ---

    public Uri getVideoUri() {
        return videoUri;
    }

    public byte[] getVideoBytes() {
        return videoBytes;
    }

    public String getMimeType() {
        return mimeType;
    }
}
