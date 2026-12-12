package com.example.davidalfa.Broadcast;

import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.example.davidalfa.BaseActivity;
import com.example.davidalfa.R;

public class BrodcasterActivity extends BaseActivity {
    private TextView conn;

    NetworkReciever receiver;
    IntentFilter filter = new IntentFilter();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_brodcaster);

        conn = findViewById(R.id.conn);
        receiver = new NetworkReciever(conn);

        filter.addAction(WifiManager.NETWORK_STATE_CHANGED_ACTION);
        filter.addAction(ConnectivityManager.CONNECTIVITY_ACTION);
    }

    @Override
    protected void onDestroy() {
        unregisterReceiver(receiver);
        super.onDestroy();
    }

    public void Start(View view) {
        registerReceiver(receiver, filter);
        receiver.setLisening(true);
    }

    public void Finish(View view) {
        unregisterReceiver(receiver);
        receiver.setLisening(false);
        conn.setText("press start to check the connection");
    }
}
