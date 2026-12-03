package com.example.travellers;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.List;

public class CurrentLocation extends AppCompatActivity {

    LocationManager locationManager;
    TextView coordinationTv;


    private final LocationListener locationListener = new LocationListener() {
        @Override
        public void onLocationChanged(Location location) {
            coordinationTv.setText("Altitude: " + location.getAltitude() + "\nLatitude: " + location.getLatitude() + "\nLongitude: " + location.getLongitude());
        }
        @Override
        public void onStatusChanged(String provider, int status, Bundle extras) {}

        @Override
        public void onProviderEnabled(String provider) {}

        @Override
        public void onProviderDisabled(String provider) {}
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_current_location);
        coordinationTv = findViewById(R.id.coordinationTv);
        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
    }

    public void showLocation(View view) {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        if(locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER))
        {
            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 2000L, 5F, locationListener);
        }
        else if(locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER))
        {
            locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, (long) 2000L, 5F, locationListener);
        }
        List<String> providers = locationManager.getAllProviders();
        Location best = null;
        for(String s : providers)
        {
            Location location = locationManager.getLastKnownLocation(s);
                if (location != null && (best == null || location.getTime() > best.getTime()))
                {
                    best = location;
                }
        }
        if (best != null) {
            coordinationTv.setText("Altitude: " + best.getAltitude() + "\nLatitude: " + best.getLatitude() + "\nLongitude: " + best.getLongitude());
        } else {
            coordinationTv.setText("Waiting for location...");
        }

    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (locationManager != null) {
            locationManager.removeUpdates(locationListener);
        }
    }
}