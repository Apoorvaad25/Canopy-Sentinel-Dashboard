package com.erc.canopysentinalg;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;
import android.widget.Toast;
import android.os.SystemClock;
import android.graphics.Color;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.erc.canopysentinalg.adapter.AlertsAdapter;
import com.erc.canopysentinalg.data.MockSatelliteDataProvider;
import com.erc.canopysentinalg.model.DeforestationAlert;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.TileOverlay;
import com.google.android.gms.maps.model.TileOverlayOptions;
import com.google.android.gms.maps.model.TileProvider;
import com.google.android.gms.maps.model.UrlTileProvider;
import com.google.android.material.card.MaterialCardView;
import android.location.Geocoder;
import android.location.Address;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.List;
import java.util.Locale;
import com.google.android.material.appbar.MaterialToolbar;

public class MainActivity extends AppCompatActivity implements OnMapReadyCallback, AlertsAdapter.OnAlertClickListener {
    private static final String TAG = "MainActivity";
    private GoogleMap mMap;
    private AlertsAdapter alertsAdapter;
    private TextView totalAreaText;
    private TextView deforestedAreaText;
    private TextView forestHealthText;
    private Handler handler;
    private static final int UPDATE_INTERVAL = 30000; // 30 seconds
    private SearchView searchView;
    private Geocoder geocoder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        try {
            Log.d(TAG, "onCreate: Starting activity creation");
            super.onCreate(savedInstanceState);
            
            // Set window flags
            getWindow().addFlags(
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON |
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
            );
            
            Log.d(TAG, "onCreate: Setting content view");
            setContentView(R.layout.activity_main);

            // Set up toolbar
            Log.d(TAG, "onCreate: Setting up toolbar");
            MaterialToolbar toolbar = findViewById(R.id.toolbar);
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayShowTitleEnabled(false);
            }

            // Set up status bar
            Log.d(TAG, "onCreate: Configuring status bar");
            getWindow().setStatusBarColor(Color.TRANSPARENT);
            getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE | 
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN |
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
            );

            // Configure system bars
            Log.d(TAG, "onCreate: Configuring system bars");
            WindowInsetsControllerCompat windowInsetsController = ViewCompat.getWindowInsetsController(getWindow().getDecorView());
            if (windowInsetsController != null) {
                windowInsetsController.setSystemBarsBehavior(
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                );
                windowInsetsController.show(WindowInsetsCompat.Type.systemBars());
            }

            // Initialize views
            Log.d(TAG, "onCreate: Initializing views");
            initializeViews();

            // Setup Map
            Log.d(TAG, "onCreate: Setting up map");
            SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                    .findFragmentById(R.id.map);
            if (mapFragment != null) {
                mapFragment.getMapAsync(this);
            } else {
                Log.e(TAG, "onCreate: Map fragment is null");
                Toast.makeText(this, "Error: Could not initialize map", Toast.LENGTH_LONG).show();
            }

            // Initialize handler for periodic updates
            Log.d(TAG, "onCreate: Setting up periodic updates");
            handler = new Handler(Looper.getMainLooper());
            startPeriodicUpdates();
            
            Log.d(TAG, "onCreate: Activity creation completed");
        } catch (Exception e) {
            Log.e(TAG, "onCreate: Error during activity creation", e);
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void initializeViews() {
        try {
            totalAreaText = findViewById(R.id.totalAreaValue);
            deforestedAreaText = findViewById(R.id.deforestedAreaValue);
            forestHealthText = findViewById(R.id.forestHealthValue);

            // Setup RecyclerView
            RecyclerView alertsRecyclerView = findViewById(R.id.alertsRecyclerView);
            alertsAdapter = new AlertsAdapter(this);
            alertsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
            alertsRecyclerView.setAdapter(alertsAdapter);

            // Initialize Geocoder
            geocoder = new Geocoder(this, Locale.getDefault());

            // Initialize SearchView
            searchView = findViewById(R.id.searchView);
            setupSearchView();
        } catch (Exception e) {
            Log.e(TAG, "initializeViews: Error initializing views", e);
            throw e;
        }
    }

    private void setupSearchView() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                searchLocation(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                return false;
            }
        });
    }

    private void searchLocation(String query) {
        try {
            List<Address> addresses = geocoder.getFromLocationName(query, 1);
            if (addresses != null && !addresses.isEmpty()) {
                Address address = addresses.get(0);
                LatLng location = new LatLng(address.getLatitude(), address.getLongitude());
                
                if (mMap != null) {
                    mMap.clear(); // Clear existing markers
                    mMap.addMarker(new MarkerOptions()
                            .position(location)
                            .title(address.getAddressLine(0)));
                    mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(location, 12f));
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            // Handle error - you might want to show a toast or snackbar here
        }
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        try {
            Log.d(TAG, "onMapReady: Initializing map");
            mMap = googleMap;
            mMap.setMapType(GoogleMap.MAP_TYPE_SATELLITE);

            // Add custom styling to the map
            mMap.getUiSettings().setZoomControlsEnabled(true);
            mMap.getUiSettings().setCompassEnabled(true);
            mMap.getUiSettings().setMapToolbarEnabled(false);

            // Center map on Amazon rainforest with smooth animation
            LatLng amazon = new LatLng(-3.4653, -62.2159);
            mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(amazon, 5), 2000, null);

            updateMapMarkers();
            Log.d(TAG, "onMapReady: Map initialization completed");
        } catch (Exception e) {
            Log.e(TAG, "onMapReady: Error initializing map", e);
            Toast.makeText(this, "Error initializing map: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void startPeriodicUpdates() {
        updateData(); // Initial update
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                updateData();
                handler.postDelayed(this, UPDATE_INTERVAL);
            }
        }, UPDATE_INTERVAL);
    }

    private void updateData() {
        // Update statistics
        double[] stats = MockSatelliteDataProvider.getForestHealthStats();
        updateStatistics(stats[0], stats[1], stats[2]);

        // Update alerts
        List<DeforestationAlert> alerts = MockSatelliteDataProvider.generateMockAlerts();
        alertsAdapter.setAlerts(alerts);

        // Update map markers if map is ready
        if (mMap != null) {
            updateMapMarkers();
        }
    }

    private void updateStatistics(double totalArea, double deforestedArea, double healthPercentage) {
        // Animate the statistics updates
        animateTextChange(totalAreaText, String.format(Locale.getDefault(), "%.1f", totalArea));
        animateTextChange(deforestedAreaText, String.format(Locale.getDefault(), "%.1f", deforestedArea));
        animateTextChange(forestHealthText, String.format(Locale.getDefault(), "%.1f%%", healthPercentage));
    }

    private void animateTextChange(final TextView textView, final String newValue) {
        textView.animate()
                .alpha(0f)
                .setDuration(150)
                .withEndAction(() -> {
                    textView.setText(newValue);
                    textView.animate()
                            .alpha(1f)
                            .setDuration(150)
                            .start();
                }).start();
    }

    private void updateMapMarkers() {
        try {
            if (mMap == null) {
                Log.e(TAG, "updateMapMarkers: Map is null");
                return;
            }

            // Clear existing markers with fade-out animation
            mMap.clear();

            // Add new markers with animation
            List<DeforestationAlert> alerts = MockSatelliteDataProvider.generateMockAlerts();
            for (DeforestationAlert alert : alerts) {
                LatLng position = new LatLng(alert.getLatitude(), alert.getLongitude());
                MarkerOptions markerOptions = new MarkerOptions()
                        .position(position)
                        .title(alert.getRegion())
                        .snippet(String.format(Locale.getDefault(), 
                            "Deforested Area: %.1f ha\nNDVI: %.2f", 
                            alert.getArea(), 
                            alert.getNdviValue()))
                        .alpha(0f);  // Start invisible

                Marker marker = mMap.addMarker(markerOptions);
                if (marker != null) {
                    // Animate marker appearance
                    animateMarker(marker);
                }
            }
            Log.d(TAG, "updateMapMarkers: Successfully updated map markers");
        } catch (Exception e) {
            Log.e(TAG, "updateMapMarkers: Error updating map markers", e);
        }
    }

    private void animateMarker(final Marker marker) {
        final Handler handler = new Handler();
        final long start = SystemClock.uptimeMillis();
        final long duration = 500;

        handler.post(new Runnable() {
            @Override
            public void run() {
                long elapsed = SystemClock.uptimeMillis() - start;
                float t = Math.min(1f, (float) elapsed / duration);
                
                // Apply an ease-out interpolation
                t = (float) (1 - Math.pow(1 - t, 2));
                
                marker.setAlpha(t);

                if (t < 1.0) {
                    handler.postDelayed(this, 16);  // 60 FPS
                }
            }
        });
    }

    @Override
    public void onAlertClick(DeforestationAlert alert) {
        // Center map on the clicked alert
        LatLng alertLocation = new LatLng(alert.getLatitude(), alert.getLongitude());
        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(alertLocation, 10));
        
        // Show alert details
        Toast.makeText(this, alert.getNotificationMessage(), Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }

    private void updateDeforestationData() {
        // Get the TextView for deforested area
        TextView deforestedAreaValue = findViewById(R.id.deforestedAreaValue);
        
        // Format the deforested area with 2 decimal places
        String formattedArea = String.format(Locale.US, "%.2f", calculateDeforestedArea());
        deforestedAreaValue.setText(formattedArea);
    }

    private double calculateDeforestedArea() {
        // Your existing calculation logic here
        // For now, returning a sample value
        return 156.75; // Sample value in hectares
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateDeforestationData();
        // ... existing code ...
    }
}