package com.example.davidalfa.Sensor;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.davidalfa.BaseActivity;
import com.example.davidalfa.R;

import java.util.ArrayList;
import java.util.Arrays;

public class SensorActivity extends BaseActivity {

    TextView gyro;
    Button start;
    Button finish;
    ListView data;
    ArrayList<float[]> Sdata;
    Gyro sensor;
    ArrayAdapter<float[]> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sensor);
        gyro = findViewById(R.id.gyro);
        start = findViewById(R.id.start);
        finish = findViewById(R.id.finish);
        data = findViewById(R.id.data);

        sensor = new Gyro(this, gyro);

        Sdata = sensor.getData();
        adapter = new ArrayAdapter<float[]>(
                this,
                android.R.layout.simple_list_item_1,
                Sdata
        ) {
            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                TextView textView = view.findViewById(android.R.id.text1);
                float[] item = getItem(position);
                if (item != null && item.length >= 3) {
                    textView.setText("X: " + item[0] + " | Y: " + item[1] + " | Z: " + item[2]);
                } else if (item != null) {
                    textView.setText(Arrays.toString(item));
                }
                return view;
            }
        };
        data.setAdapter(adapter);
    }

    boolean state = false;

    public void Start(View view) {
        if (state) return;
        state = true;
        sensor.cleanData();

        Thread thread = new Thread() {
            @Override
            public void run() {
                while (state) {
                    sensor.stamp();
                    try {
                        Thread.sleep(500);
                    } catch (InterruptedException e) {
                        break;
                    }
                }
            }
        };
        thread.start();
    }

    public void Finish(View view) {
        state = false;
        adapter.notifyDataSetChanged();
    }
}
