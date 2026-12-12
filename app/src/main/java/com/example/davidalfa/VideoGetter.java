package com.example.davidalfa;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.media.MediaMetadataRetriever;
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
import java.util.ArrayList;

public class VideoGetter {

    private static final String TAG = "VideoGetter";

    private final AppCompatActivity activity;
    private final ActivityResultLauncher<Void> videoLauncher;

    private Uri videoUri;
    private byte[] videoBytes;
    private String mimeType;
    private Runnable onReadyCallback;

    public interface FramesCallback {
        void onFramesReady(ArrayList<Bitmap> frames);
        void onError(Exception e);
    }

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
                    mimeType = activity.getContentResolver().getType(uri);
                    if (mimeType == null) {
                        mimeType = "video/mp4";
                    }
                    loadVideoBytes(uri);
                } else {
                    Log.d(TAG, "Video capture cancelled.");
                }
            }
        });
    }

    // Launch camera and execute onReady Runnable when video bytes are loaded
    public void launch(Runnable onReady) {
        this.onReadyCallback = onReady;
        Log.d(TAG, "Launching camera with callback");
        videoLauncher.launch(null);
    }

    // Launch camera without any callback
    public void launch() {
        videoLauncher.launch(null);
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

    // Extracts video frames synchronously using fast keyframe sync and optional scaling
    public ArrayList<Bitmap> getFrames(Context context, int fps) {
        ArrayList<Bitmap> frames = new ArrayList<>();
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();

        try {
            retriever.setDataSource(context, this.videoUri);

            String durationStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
            if (durationStr == null) return frames;

            long durationMs = Long.parseLong(durationStr);
            long intervalUs = 1000000L / Math.max(1, fps);

            for (long timeUs = 0; timeUs < durationMs * 1000; timeUs += intervalUs) {
                Bitmap frame = null;
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O_MR1) {
                    // Fast scaled decoding to prevent OutOfMemory and speed up frame extraction
                    frame = retriever.getScaledFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC, 640, 480);
                } else {
                    frame = retriever.getFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC);
                }

                if (frame != null) {
                    frames.add(frame);
                }
            }

            Log.d(TAG, "Extracted " + frames.size() + " frames at " + fps + " FPS.");

        } catch (Exception e) {
            Log.e(TAG, "Error extracting frames", e);
        } finally {
            try {
                retriever.release();
            } catch (Exception ignored) {}
        }

        return frames;
    }

    // Extracts video frames in background thread and passes result to UI thread safely
    public void getFramesAsync(final Context context, final int fps, final FramesCallback callback) {
        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    final ArrayList<Bitmap> frames = getFrames(context, fps);
                    activity.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (callback != null) {
                                callback.onFramesReady(frames);
                            }
                        }
                    });
                } catch (final Exception e) {
                    Log.e(TAG, "Error extracting frames", e);
                    activity.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (callback != null) {
                                callback.onError(e);
                            }
                        }
                    });
                }
            }
        });
        thread.start();
    }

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
