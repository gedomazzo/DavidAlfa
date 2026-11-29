package com.example.davidalfa;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.View;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;

public class JSONactivity extends AppCompatActivity {

    EditText a, b, c;
    double num_a, num_b, num_c;
    FirestoreHelper FireHelp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_jsonactivity);

        FireHelp = new FirestoreHelper();

        a = findViewById(R.id.a);
        b = findViewById(R.id.b);
        c = findViewById(R.id.c);
    }

    public void Upload(View view) {
        try {
            // Use Double.parseDouble to support decimals as required
            num_a = Double.parseDouble(a.getText().toString());
            num_b = Double.parseDouble(b.getText().toString());
            num_c = Double.parseDouble(c.getText().toString());

            // 1. Create JSON object and put coefficients a, b, c
            JSONObject json = new JSONObject();
            json.put("a", num_a);
            json.put("b", num_b);
            json.put("c", num_c);

            // 2. Put the JSON string into a HashMap to send to Firebase (FBST)
            HashMap<String, Object> map = new HashMap<>();
            map.put("json", json.toString());

            // 3. Upload to Firestore
            FireHelp.saveMap("coefficients", "savedValues", map);
            Log.d("JSON", "Uploaded: " + json.toString());

        } catch (Exception e) {
            Log.e("JSON", "Failed to upload JSON", e);
        }
    }

    public void Clear(View view) {
        a.getText().clear();
        b.getText().clear();
        c.getText().clear();
    }

    public void Download(View view) {
        FireHelp.loadMap("coefficients", "savedValues", data -> {
            if (data != null && data.containsKey("json")) {
                try {
                    String jsonString = (String) data.get("json");
                    JSONObject json = new JSONObject(jsonString);

                    num_a = json.getDouble("a");
                    num_b = json.getDouble("b");
                    num_c = json.getDouble("c");

                    a.setText(String.valueOf(num_a));
                    b.setText(String.valueOf(num_b));
                    c.setText(String.valueOf(num_c));

                    Log.d("JSON", "Downloaded and parsed successfully");

                } catch (JSONException e) {
                    Log.e("JSON", "Error parsing downloaded JSON", e);
                }
            } else {
                Log.d("JSON", "No data found in Firestore");
            }
        });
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
