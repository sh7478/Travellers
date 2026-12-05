package com.example.travellers;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class TraceLocation extends AppCompatActivity {

    private static final int PERMISSION_REQUEST_CODE = 100;
    private int traceId;
    private ArrayAdapter<String> adapter;
    private final BroadcastReceiver locationReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            adapter.notifyDataSetChanged();
        }
    };
    boolean started = false;
    ListView locationLv;
    Button traceBtn;
    ArrayList<String> locations;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trace_location);
        locations = new ArrayList<>();
        locationLv = findViewById(R.id.locationLv);
        traceBtn = findViewById(R.id.traceBtn);
        adapter = new ArrayAdapter<>(this,
                androidx.appcompat.R.layout.support_simple_spinner_dropdown_item, locations);
        locationLv.setAdapter(adapter);
        traceId = 0;
    }

    @Override
    protected void onStart() {
        super.onStart();
        ContextCompat.registerReceiver(this, locationReceiver,
                new IntentFilter(LocationService.ACTION_LOCATION_UPDATE),
                ContextCompat.RECEIVER_NOT_EXPORTED);
        adapter.notifyDataSetChanged();
    }

    @Override
    protected void onStop() {
        super.onStop();
        unregisterReceiver(locationReceiver);
    }

    private void startLocationService() {
        ContextCompat.startForegroundService(this, new Intent(this, LocationService.class));
    }

    private boolean hasLocationPermission() {
        return ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
                || ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (hasLocationPermission()) {
                startLocationService();
            } else {
                Toast.makeText(this, "Location permission is required", Toast.LENGTH_SHORT).show();
            }
        }
    }

    public void onTrace(View view) {
        if(started)
        {
            traceBtn.setText("Start");
            stopService(new Intent(this, LocationService.class));
            started = false;
        }
        else
        {
            traceBtn.setText("Stop");
            LocationService.locations.clear();
            locations.clear();
            adapter.notifyDataSetChanged();
            if (hasLocationPermission()) {
                startLocationService();
            } else {
                ActivityCompat.requestPermissions(this, new String[]{
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                }, PERMISSION_REQUEST_CODE);
            }
            started = true;
        }
    }

    public void onUpload(View view) {
        traceId++;
        int i = 1;
        DatabaseReference session = FBref.refLocations.child(String.valueOf(traceId));
        for (String s : LocationService.locations) {
            session.child("locations").child(i + "").setValue(s);
            i++;
        }
        FBref.refLocations.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                locations.clear();
                DataSnapshot ds = null;
                for(DataSnapshot data : snapshot.getChildren())
                {
                    String key = (String) data.getKey();
                    if(key.equals(traceId + ""))
                    {
                        ds = data;
                    }
                }
                for(DataSnapshot point : ds.child("locations").getChildren())
                {
                    locations.add(point.getValue(String.class));
                }
                adapter.notifyDataSetChanged();
            }


            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });

    }
}