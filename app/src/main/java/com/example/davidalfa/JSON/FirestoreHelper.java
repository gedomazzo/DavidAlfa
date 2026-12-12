package com.example.davidalfa.JSON;

import android.util.Log;

import com.google.firebase.firestore.FirebaseFirestore;
import java.util.Map;

public class FirestoreHelper {
    private static String TAG = "FireStore";

    private final FirebaseFirestore db;

    public FirestoreHelper() {
        db = FirebaseFirestore.getInstance();
    }

    // Simple callback to get the Map back when loading finishes
    public interface DataCallback {
        void onDataLoaded(Map<String, Object> data);
    }
    public void saveMap(String collectionName, String documentName, Map<String, Object> data) {
        db.collection(collectionName)
                .document(documentName)
                .set(data)
                .addOnSuccessListener(aVoid -> Log.d(TAG, "Success saving map!"))
                .addOnFailureListener(e -> Log.d(TAG, "Failure: " + e.getMessage()));
    }

    public void loadMap(String collectionName, String documentName, DataCallback callback) {
        db.collection(collectionName)
                .document(documentName)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Map<String, Object> data = documentSnapshot.getData();
                        callback.onDataLoaded(data);
                    } else {
                        callback.onDataLoaded(null);
                    }
                })
                .addOnFailureListener(e -> {
                    Log.d(TAG, "Error loading map: " + e.getMessage());
                    callback.onDataLoaded(null);
                });
    }
}
