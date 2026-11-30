package com.example.davidalfa;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AIActivity extends AppCompatActivity {

    private TextView TV;
    private VideoGetter videoGetter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_aiactivity);
        TV = findViewById(R.id.TV);

        // VideoGetter handles video picking and byte extraction for any activity
        videoGetter = new VideoGetter(this);
    }

    public void lanch(View view) {
        TV.setText("Opening camera...");

        // Launch camera picker; once ready, retrieve video data via getters
        videoGetter.launch(new Runnable() {
            @Override
            public void run() {
                byte[] bytes = videoGetter.getVideoBytes();
                String mimeType = videoGetter.getMimeType();

                if (bytes != null) {
                    TV.setText("Uploading video to Gemini (" + (bytes.length / (1024 * 1024)) + " MB)...");

                    GeminiCallbackInstace callback = new GeminiCallbackInstace(TV);
                    GeminiManager.getInstance().analyzePhysicsVideo(bytes, mimeType, callback);
                } else {
                    TV.setText("Failed to load video bytes.");
                }
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(1, 1, 200, "AI");
        menu.add(1, 1, 300, "IM");
        menu.add(1, 1, 400, "JSON");
        menu.add(1, 1, 500, "Sensor");
        menu.add(1, 1, 600, "Broadcast");
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        String tit = item.getTitle().toString();
        Intent intent;

        if (tit.equalsIgnoreCase("AI") || tit.equalsIgnoreCase("IM")) {
            intent = new Intent(this, AIActivity.class);
        } else if (tit.equalsIgnoreCase("JSON")) {
            intent = new Intent(this, JSONactivity.class);
        } else if (tit.equalsIgnoreCase("Sensor")) {
            intent = new Intent(this, SensorActivity.class);
        } else if (tit.equalsIgnoreCase("Broadcast")) {
            intent = new Intent(this, BrodcasterActivity.class);
        } else {
            intent = new Intent(this, MainActivity.class);
        }
        startActivity(intent);

        return super.onOptionsItemSelected(item);
    }
}
