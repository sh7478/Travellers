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

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.List;

public class MapAndDistance extends AppCompatActivity implements OnMapReadyCallback {

    LocationManager locationManager;
    MapView mapView;
    GoogleMap googleMap;
    private static final String MAPVIEW_BUNDLE_KEY = "MapViewBundleKey";
    TextView distanceTv;
    Location target = new Location("targetLocation");
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map_and_distance);
        Bundle mapViewBundle;
        if(savedInstanceState != null)
        {
            mapViewBundle = savedInstanceState.getBundle(MAPVIEW_BUNDLE_KEY);
        }
        else
        {
            mapViewBundle = null;
        }
        mapView = findViewById(R.id.mapView);
        distanceTv = findViewById(R.id.distanceTv);
        mapView.onCreate(mapViewBundle);
        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        target.setLatitude(31.274535840331993);
        target.setLongitude(34.80450356671221);
    }

    private final LocationListener locationListener = new LocationListener() {
        @Override
        public void onLocationChanged(Location location) {
            distanceTv.setText("the distance from here to mercaz gal is: " + (location.distanceTo(target)/1000f) + " km");
        }
        @Override
        public void onStatusChanged(String provider, int status, Bundle extras) {}

        @Override
        public void onProviderEnabled(String provider) {}

        @Override
        public void onProviderDisabled(String provider) {}
    };

    public void showLocation(View view) {
        mapView.getMapAsync(this);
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
            distanceTv.setText("the distance from here to mercaz gal is: " + (best.distanceTo(target)/1000f) + " km");
        } else {
            distanceTv.setText("Waiting for location...");
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap map) {
        googleMap = map;
        LatLng currentLocation = new LatLng(31.2736608, 34.8132554);
        googleMap.addMarker(new MarkerOptions().position(currentLocation).title("Current Location"));
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 12f));
        googleMap.getUiSettings().setZoomControlsEnabled(true);
    }

    @Override protected void onStart()   { super.onStart();   mapView.onStart(); }
    @Override protected void onResume()  { super.onResume();  mapView.onResume(); }
    @Override protected void onPause()   { mapView.onPause();   super.onPause(); }
    @Override protected void onStop()    { mapView.onStop();    super.onStop(); }
    @Override protected void onDestroy() {
        super.onDestroy();
        mapView.onDestroy();
        if (locationManager != null) {
            locationManager.removeUpdates(locationListener);
        }
    }
    @Override public void onLowMemory()  { super.onLowMemory(); mapView.onLowMemory(); }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        Bundle b = outState.getBundle(MAPVIEW_BUNDLE_KEY);
        if (b == null) {
            b = new Bundle();
            outState.putBundle(MAPVIEW_BUNDLE_KEY, b);
        }
        mapView.onSaveInstanceState(b);
    }
}