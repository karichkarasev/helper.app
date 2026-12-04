package org.buterblade.thehelperapp.navigation;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import org.buterblade.thehelperapp.R;
import org.osmdroid.config.Configuration;
import org.osmdroid.events.MapListener;
import org.osmdroid.events.ScrollEvent;
import org.osmdroid.events.ZoomEvent;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class MapSelectActivity extends AppCompatActivity {

    private static final String TAG = "MapSelectActivity";
    private MapView map;
    private TextView tvAddress;
    private GeoPoint selectedGeoPoint;
    private String selectedAddress = "";
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable updateAddressRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Configuration.getInstance().load(getApplicationContext(),
                getSharedPreferences("osmdroid", MODE_PRIVATE));

        setContentView(R.layout.activity_map_select);

        tvAddress = findViewById(R.id.tv_selected_address);
        findViewById(R.id.btn_confirm_location).setOnClickListener(v -> confirmLocation());

        map = findViewById(R.id.map);
        map.setTileSource(TileSourceFactory.MAPNIK);
        map.setMultiTouchControls(true);

        GeoPoint defaultLocation = new GeoPoint(51.1694, 71.4491);
        map.getController().setZoom(15.0);
        map.getController().setCenter(defaultLocation);

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            enableUserLocation();
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, 101);
        }

        map.addMapListener(new MapListener() {
            @Override
            public boolean onScroll(ScrollEvent event) {
                scheduleAddressUpdate();
                return true;
            }

            @Override
            public boolean onZoom(ZoomEvent event) {
                scheduleAddressUpdate();
                return true;
            }
        });
    }

    private void scheduleAddressUpdate() {
        if (updateAddressRunnable != null) {
            handler.removeCallbacks(updateAddressRunnable);
        }
        updateAddressRunnable = () -> {
            if (map != null) {
                org.osmdroid.api.IGeoPoint center = map.getMapCenter();
                selectedGeoPoint = new GeoPoint(center.getLatitude(), center.getLongitude());
                updateAddress(selectedGeoPoint);
            }
        };
        handler.postDelayed(updateAddressRunnable, 300);
    }

    private void enableUserLocation() {
        try {
            org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay mLocationOverlay =
                    new org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay(
                            new org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider(this), map);
            mLocationOverlay.enableMyLocation();
            mLocationOverlay.enableFollowLocation();
            map.getOverlays().add(mLocationOverlay);
        } catch (Exception e) {
            Log.e(TAG, "Error enabling location overlay", e);
        }
    }

    private void updateAddress(GeoPoint geoPoint) {
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocation(geoPoint.getLatitude(), geoPoint.getLongitude(), 1);
            if (addresses != null && !addresses.isEmpty()) {
                Address address = addresses.get(0);
                selectedAddress = address.getAddressLine(0);
                tvAddress.setText(selectedAddress);
            } else {
                selectedAddress = String.format(Locale.getDefault(), "%.5f, %.5f", geoPoint.getLatitude(), geoPoint.getLongitude());
                tvAddress.setText(selectedAddress);
            }
        } catch (IOException e) {
            selectedAddress = "Координаты: " + String.format(Locale.getDefault(), "%.5f, %.5f", geoPoint.getLatitude(), geoPoint.getLongitude());
            tvAddress.setText(selectedAddress);
        }
    }

    private void confirmLocation() {
        if (selectedGeoPoint == null && map != null) {
            org.osmdroid.api.IGeoPoint center = map.getMapCenter();
            selectedGeoPoint = new GeoPoint(center.getLatitude(), center.getLongitude());
        }

        if (selectedGeoPoint == null) {
            Toast.makeText(this, "Пожалуйста, выберите место", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent resultIntent = new Intent();
        resultIntent.putExtra("address", selectedAddress);
        resultIntent.putExtra("latitude", (float) selectedGeoPoint.getLatitude());
        resultIntent.putExtra("longitude", (float) selectedGeoPoint.getLongitude());
        setResult(RESULT_OK, resultIntent);
        finish();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 101 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                enableUserLocation();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (map != null) map.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (map != null) map.onPause();
    }
}
