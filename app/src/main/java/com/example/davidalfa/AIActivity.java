package com.example.davidalfa;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.Menu;
import android.view.View;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public class AIActivity extends AppCompatActivity {

    TextView TV;
    private ActivityResultLauncher<Intent> videoCaptureLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_aiactivity);
        TV = findViewById(R.id.TV);

        videoCaptureLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri videoUri = result.getData().getData();
                        if (videoUri != null) {
                            processSelectedUri(videoUri);
                        }
                    }
                }
        );
    }

    private void processSelectedUri(Uri uri) {
        TV.setText("Reading video file...");

        new Thread(() -> {
            try (InputStream inputStream = getContentResolver().openInputStream(uri);
                 ByteArrayOutputStream byteBuffer = new ByteArrayOutputStream()) {

                byte[] buffer = new byte[8192];
                int len;
                while ((len = inputStream.read(buffer)) != -1) {
                    byteBuffer.write(buffer, 0, len);
                }

                byte[] videoBytes = byteBuffer.toByteArray();
                String mimeType = getContentResolver().getType(uri);
                if (mimeType == null) mimeType = "video/mp4";

                runOnUiThread(() -> TV.setText("Uploading video to Gemini (" + (videoBytes.length / (1024 * 1024)) + " MB)..."));

                GeminiCallbackInstace callback = new GeminiCallbackInstace(TV);
                GeminiManager.getInstance().analyzePhysicsVideo(videoBytes, mimeType, callback);

            } catch (Exception e) {
                Log.e("fds", "Error reading video file", e);
                runOnUiThread(() -> TV.setText("Error reading video: " + e.getMessage()));
            }
        }).start();
    }

    public void lanch(View view) {
        Intent takeVideoIntent = new Intent(MediaStore.ACTION_VIDEO_CAPTURE);
        videoCaptureLauncher.launch(takeVideoIntent);
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu){
        //menu.add(1 , 1, 100, "Graph");
        menu.add(1, 1, 200, "AI");
        menu.add(1, 1, 300, "IM");
        menu.add(1 , 1, 400, "JSON");
        menu.add(1, 1, 500, "Sensor");
        menu.add(1, 1, 600, "Broadcast");
        return super.onCreateOptionsMenu(menu);
    }

    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        String tit = item.getTitle().toString();

        Intent shaw;

        if (tit.equalsIgnoreCase("AI")) {
            shaw = new Intent(this, AIActivity.class);
        } else if (tit.equalsIgnoreCase("IM")) {
            shaw = new Intent(this, AIActivity.class);
        } else if (tit.equalsIgnoreCase("JSON")) {
            shaw = new Intent(this, JSONactivity.class);
        } else if (tit.equalsIgnoreCase("Sensor")) {
            shaw = new Intent(this, SensorActivity.class);
        } else if (tit.equalsIgnoreCase("Broadcast")) {
            shaw = new Intent(this, BrodcasterActivity.class);
        } else {
            shaw = new Intent(this, MainActivity.class);
        }
        startActivity(shaw);

        return super.onOptionsItemSelected(item);
    }

}
