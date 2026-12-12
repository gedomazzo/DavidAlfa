package com.example.davidalfa.ML;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;

import com.example.davidalfa.BaseActivity;
import com.example.davidalfa.R;
import com.example.davidalfa.VideoGetter;

import java.util.ArrayList;

public class MLactivity extends BaseActivity {

    private ListView leaf;
    private VideoGetter videoGetter;
    private ArrayList<String> coordinatesList = new ArrayList<>();
    private ArrayAdapter<String> adapter;
    private googleKitHelper kit = new googleKitHelper();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mlactivity);

        leaf = findViewById(R.id.leaf);
        Button btn = findViewById(R.id.btn);

        videoGetter = new VideoGetter(this);

        adapter = new ArrayAdapter<String>(
                this,
                android.R.layout.simple_list_item_1,
                coordinatesList
        );
        leaf.setAdapter(adapter);

        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                kit.resetTracking(); // Reset object lock and position history for new video
                videoGetter.launch(new Runnable() {
                    @Override
                    public void run() {
                        videoGetter.getFramesAsync(MLactivity.this, 2, new VideoGetter.FramesCallback() {
                            @Override
                            public void onFramesReady(ArrayList<Bitmap> frames) {
                                runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        coordinatesList.clear();
                                        adapter.notifyDataSetChanged();
                                    }
                                });

                                if (frames != null && !frames.isEmpty()) {
                                    Log.d("MLactivity", "Processing " + frames.size() + " frames...");

                                    for (int i = 0; i < frames.size(); i++) {
                                        final int frameNum = i + 1;
                                        kit.processFrame(frames.get(i), frameNum, new googleKitHelper.PositionCallback() {
                                            @Override
                                            public void onPositionFound(final int frameNumber, final float posX, final float posY) {
                                                // Ensure UI updates happen on the Main UI Thread
                                                runOnUiThread(new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        String text = "Frame " + frameNumber + ": X = " + posX + " | Y = " + posY;
                                                        coordinatesList.add(text);
                                                        adapter.notifyDataSetChanged();
                                                        Log.d("test", text);
                                                    }
                                                });
                                            }
                                        });
                                    }
                                } else {
                                    runOnUiThread(new Runnable() {
                                        @Override
                                        public void run() {
                                            coordinatesList.add("No frames extracted.");
                                            adapter.notifyDataSetChanged();
                                        }
                                    });
                                }
                            }

                            @Override
                            public void onError(Exception e) {
                                Log.e("MLactivity", "Error extracting frames", e);
                            }
                        });
                    }
                });
            }
        });
    }
}
