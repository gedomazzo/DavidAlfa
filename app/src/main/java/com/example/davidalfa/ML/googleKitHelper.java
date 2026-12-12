package com.example.davidalfa.ML;

import android.graphics.Bitmap;
import android.graphics.Rect;
import android.util.Log;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.objects.DetectedObject;
import com.google.mlkit.vision.objects.ObjectDetection;
import com.google.mlkit.vision.objects.ObjectDetector;
import com.google.mlkit.vision.objects.defaults.ObjectDetectorOptions;

import java.util.ArrayList;
import java.util.List;

public class googleKitHelper {

    private ObjectDetectorOptions options =
            new ObjectDetectorOptions.Builder()
                    .setDetectorMode(ObjectDetectorOptions.SINGLE_IMAGE_MODE)
                    .enableMultipleObjects()
                    .build();

    private ObjectDetector detector = ObjectDetection.getClient(options);

    // Stores the last known target position (X, Y)
    private float lastPosX = -1;
    private float lastPosY = -1;

    // Stores the tracked [X, Y] positions for every frame
    private ArrayList<float[]> trackedPositions = new ArrayList<>();

    public interface PositionCallback {
        void onPositionFound(int frameNumber, float posX, float posY);
    }

    // Resets target tracking and position history for a new video stream
    public void resetTracking() {
        this.lastPosX = -1;
        this.lastPosY = -1;
        this.trackedPositions.clear();
    }

    public void processFrame(final Bitmap bitmap, final int frameNumber, final PositionCallback callback) {
        if (bitmap == null) return;

        try {
            InputImage image = InputImage.fromBitmap(bitmap, 0);

            // Process image with standard anonymous inner class (no lambdas ->)
            detector.process(image)
                    .addOnSuccessListener(new OnSuccessListener<List<DetectedObject>>() {
                        @Override
                        public void onSuccess(List<DetectedObject> objects) {
                            if (objects == null || objects.isEmpty()) {
                                Log.d("ObjectTracker", "No objects detected in frame " + frameNumber);
                                return;
                            }

                            DetectedObject targetObject = null;

                            if (lastPosX < 0 || lastPosY < 0) {
                                // First frame: Find object closest to frame center
                                double centerX = bitmap.getWidth() / 2.0;
                                double centerY = bitmap.getHeight() / 2.0;
                                double minDis = Double.MAX_VALUE;

                                for (int i = 0; i < objects.size(); i++) {
                                    DetectedObject obj = objects.get(i);
                                    Rect box = obj.getBoundingBox();
                                    double dx = box.exactCenterX() - centerX;
                                    double dy = box.exactCenterY() - centerY;
                                    double dis = dx * dx + dy * dy;

                                    if (dis < minDis) {
                                        minDis = dis;
                                        targetObject = obj;
                                    }
                                }
                            } else {
                                // Subsequent frames: Find object closest to previous frame's target position
                                double minDis = Double.MAX_VALUE;

                                for (int i = 0; i < objects.size(); i++) {
                                    DetectedObject obj = objects.get(i);
                                    Rect box = obj.getBoundingBox();
                                    double dx = box.exactCenterX() - lastPosX;
                                    double dy = box.exactCenterY() - lastPosY;
                                    double dis = dx * dx + dy * dy;

                                    if (dis < minDis) {
                                        minDis = dis;
                                        targetObject = obj;
                                    }
                                }
                            }

                            // Save position [X, Y] and notify callback
                            if (targetObject != null) {
                                Rect box = targetObject.getBoundingBox();
                                float posX = box.exactCenterX();
                                float posY = box.exactCenterY();

                                lastPosX = posX;
                                lastPosY = posY;

                                float[] point = new float[]{ posX, posY };
                                trackedPositions.add(point);

                                Log.d("ObjectTracker", "Frame " + frameNumber + " -> Position X: " + posX + ", Y: " + posY);

                                if (callback != null) {
                                    callback.onPositionFound(frameNumber, posX, posY);
                                }
                            }
                        }
                    })
                    .addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            Log.e("ObjectTracker", "Detection failed for frame " + frameNumber, e);
                        }
                    });
        } catch (Exception e) {
            Log.e("ObjectTracker", "Detection error", e);
        }
    }

    public float[] getCor(Bitmap bitmap) {
        processFrame(bitmap, 1, null);
        return new float[0];
    }

    public ArrayList<float[]> getTrackedPositions() {
        return trackedPositions;
    }
}
