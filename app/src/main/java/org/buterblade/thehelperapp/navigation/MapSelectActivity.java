package org.buterblade.thehelperapp.navigation;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GoogleApiAvailability;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;

import org.buterblade.thehelperapp.R;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class MapSelectActivity extends AppCompatActivity implements OnMapReadyCallback {

    private static final String TAG = "MapSelectActivity";
    private GoogleMap mMap;
    private TextView tvAddress;
    private LatLng selectedLatLng;
    private String selectedAddress = "";
    private FusedLocationProviderClient fusedLocationClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!isGooglePlayServicesAvailable()) {
            Toast.makeText(this, "Google Play Services недоступны", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        setContentView(R.layout.activity_map_select);

        tvAddress = findViewById(R.id.tv_selected_address);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        findViewById(R.id.btn_confirm_location).setOnClickListener(v -> confirmLocation());

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    private boolean isGooglePlayServicesAvailable() {
        GoogleApiAvailability googleApiAvailability = GoogleApiAvailability.getInstance();
        int resultCode = googleApiAvailability.isGooglePlayServicesAvailable(this);
        return resultCode == ConnectionResult.SUCCESS;
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.getUiSettings().setMyLocationButtonEnabled(true);
        mMap.getUiSettings().setCompassEnabled(true);

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            mMap.setMyLocationEnabled(true);
            moveToCurrentLocation();
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 101);
            LatLng defaultLoc = new LatLng(51.1694, 71.4491); // Астана
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLoc, 11f));
        }

        mMap.setOnCameraIdleListener(() -> {
            selectedLatLng = mMap.getCameraPosition().target;
            updateAddress(selectedLatLng);
        });
    }

    private void moveToCurrentLocation() {
        try {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) return;
            
            fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
                if (location != null) {
                    LatLng current = new LatLng(location.getLatitude(), location.getLongitude());
                    mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(current, 15f));
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "Error getting location", e);
        }
    }

    private void updateAddress(LatLng latLng) {
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1);
            if (addresses != null && !addresses.isEmpty()) {
                Address address = addresses.get(0);
                selectedAddress = address.getAddressLine(0);
                tvAddress.setText(selectedAddress);
            } else {
                selectedAddress = String.format(Locale.getDefault(), "%.5f, %.5f", latLng.latitude, latLng.longitude);
                tvAddress.setText(selectedAddress);
            }
        } catch (IOException e) {
            selectedAddress = "Координаты: " + String.format(Locale.getDefault(), "%.5f, %.5f", latLng.latitude, latLng.longitude);
            tvAddress.setText(selectedAddress);
        }
    }

    private void confirmLocation() {
        if (selectedLatLng == null) {
            Toast.makeText(this, "Пожалуйста, выберите место", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent resultIntent = new Intent();
        resultIntent.putExtra("address", selectedAddress);
        resultIntent.putExtra("latitude", (float) selectedLatLng.latitude);
        resultIntent.putExtra("longitude", (float) selectedLatLng.longitude);
        setResult(RESULT_OK, resultIntent);
        finish();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 101 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                mMap.setMyLocationEnabled(true);
                moveToCurrentLocation();
            }
        }
    }
}
