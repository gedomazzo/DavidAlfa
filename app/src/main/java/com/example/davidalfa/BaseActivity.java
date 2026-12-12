package com.example.davidalfa;

import android.content.Intent;
import android.view.Menu;
import android.view.MenuItem;

import androidx.appcompat.app.AppCompatActivity;

import com.example.davidalfa.AI.AIActivity;
import com.example.davidalfa.Chart.ChartActivity;
import com.example.davidalfa.JSON.JSONactivity;
import com.example.davidalfa.ML.MLactivity;
import com.example.davidalfa.Sensor.SensorActivity;
import com.example.davidalfa.Broadcast.BrodcasterActivity;

public class BaseActivity extends AppCompatActivity {

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(1, 1, 100, "Chart");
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
        Class<?> targetClass = null;

        if (title.equalsIgnoreCase("Chart")) {
            targetClass = ChartActivity.class;
        } else if (title.equalsIgnoreCase("AI")) {
            targetClass = AIActivity.class;
        } else if (title.equalsIgnoreCase("IM")) {
            targetClass = MLactivity.class;
        } else if (title.equalsIgnoreCase("JSON")) {
            targetClass = JSONactivity.class;
        } else if (title.equalsIgnoreCase("Sensor")) {
            targetClass = SensorActivity.class;
        } else if (title.equalsIgnoreCase("Broadcast")) {
            targetClass = BrodcasterActivity.class;
        }

        // Check if the target activity is different from the current active activity
        if (targetClass != null && !this.getClass().equals(targetClass)) {
            Intent intent = new Intent(this, targetClass);
            startActivity(intent);
        }

        return super.onOptionsItemSelected(item);
    }
}
