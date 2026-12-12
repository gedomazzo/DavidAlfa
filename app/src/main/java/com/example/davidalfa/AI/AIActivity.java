package com.example.davidalfa.AI;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import com.example.davidalfa.BaseActivity;
import com.example.davidalfa.R;
import com.example.davidalfa.VideoGetter;

public class AIActivity extends BaseActivity {

    private TextView TV;
    private static final String TAG = "AI REPORT";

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

                    GeminiCallback callback = new GeminiCallback(){
                        @Override
                        public void onSuccess(final String result) {
                            Log.d(TAG, "Gemini Success: " + result);
                            if (TV != null) {
                                TV.post(new Runnable() {
                                    @Override
                                    public void run() {
                                        TV.setText(result);
                                    }
                                });
                            }
                        }

                        @Override
                        public void onFailure(final Throwable error) {
                            Log.e(TAG, "Gemini Failure: " + error.getMessage(), error);
                            if (TV != null) {
                                TV.post(new Runnable() {
                                    @Override
                                    public void run() {
                                        TV.setText(error.getMessage());
                                    }
                                });
                            }
                        }
                    };
                    GeminiManager.getInstance().analyzePhysicsVideo(bytes, mimeType, callback);
                } else {
                    TV.setText("Failed to load video bytes.");
                }
            }
        });
    }
}
