package com.example.davidalfa.Chart;

import android.os.Bundle;

import com.example.davidalfa.BaseActivity;
import com.example.davidalfa.R;
import com.jjoe64.graphview.GraphView;
import com.jjoe64.graphview.series.DataPoint;
import com.jjoe64.graphview.series.LineGraphSeries;

public class ChartActivity extends BaseActivity {

    private GraphView graph;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_graph);

        graph = findViewById(R.id.graph);
        LineGraphSeries<DataPoint> series = new LineGraphSeries<>(produceChart());
        graph.addSeries(series);
        graph.getGridLabelRenderer().setHorizontalAxisTitle("Time (s)");
        graph.getGridLabelRenderer().setVerticalAxisTitle("Voltage (V)");
    }

    public static DataPoint[] produceChart() {

        int quantity = 400;
        DataPoint[] points = new DataPoint[quantity];
        for (int i = 0; i <quantity; i++) {
            points[i] = new DataPoint(i, Math.cos(i*5) / 4.0);
        }
        return points;
    }
}
