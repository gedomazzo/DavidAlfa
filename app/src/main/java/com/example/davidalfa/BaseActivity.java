package com.example.davidalfa;

import android.content.Intent;
import android.view.Menu;
import android.view.MenuItem;

import androidx.appcompat.app.AppCompatActivity;

import com.example.davidalfa.AI.AIActivity;
import com.example.davidalfa.ML.MLactivity;
import com.example.davidalfa.Sensor.SensorActivity;

public class BaseActivity extends AppCompatActivity {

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
        String title = item.getTitle().toString();
        Intent intent;

        if (title.equalsIgnoreCase("AI")) {
            intent = new Intent(this, AIActivity.class);
        } else if (title.equalsIgnoreCase("IM")) {
            intent = new Intent(this, MLactivity.class);
        } else if (title.equalsIgnoreCase("JSON")) {
            intent = new Intent(this, JSONactivity.class);
        } else if (title.equalsIgnoreCase("Sensor")) {
            intent = new Intent(this, SensorActivity.class);
        } else if (title.equalsIgnoreCase("Broadcast")) {
            intent = new Intent(this, BrodcasterActivity.class);
        } else {
            intent = new Intent(this, ChartActivity.class);
        }
        startActivity(intent);

        return super.onOptionsItemSelected(item);
    }
}
