package com.codehunter.bluecarbon;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.MediaController;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class AddPlantActivity extends AppCompatActivity implements MediaPreviewAdapter.OnMediaInteractionListener {
    private static final String TAG = "AddPlantActivity";
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 101;

    private LinearLayout layoutAddPhotosVideos;
    private TextView tvMediaStatus;
    private EditText etProjectTitle, etLocation, etSpeciesQuantity, etDate;
    private Button btnSubmitData;
    private RecyclerView rvMediaPreviews;

    private List<Uri> selectedMediaUris = new ArrayList<>();
    private MediaPreviewAdapter mediaAdapter;

    private FusedLocationProviderClient fusedLocationClient;
    private double currentLat = 0, currentLng = 0;

    private DatabaseReference dbRef;
    private Cloudinary cloudinary;

    private ActivityResultLauncher<Intent> pickMediaLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_plant);

        MaterialToolbar topAppBar = findViewById(R.id.topAppBar);
        layoutAddPhotosVideos = findViewById(R.id.layoutAddPhotosVideos);
        tvMediaStatus = findViewById(R.id.tvMediaStatus);
        etProjectTitle = findViewById(R.id.etProjectTitle);
        etLocation = findViewById(R.id.etLocation);
        etSpeciesQuantity = findViewById(R.id.etSpeciesQuantity);
        etDate = findViewById(R.id.etDate);
        btnSubmitData = findViewById(R.id.btnSubmitData);
        rvMediaPreviews = findViewById(R.id.rvMediaPreviews);

        topAppBar.setNavigationOnClickListener(v -> finish());

        dbRef = FirebaseDatabase.getInstance().getReference("uploads");
        cloudinary = new Cloudinary(ObjectUtils.asMap(
                "cloud_name", "dexkyogfa",
                "api_key", "317244622787793",
                "api_secret", "E6Sgw26_tCj4vCkKkCmYN_FrQio"));

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        String currentDate = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
        etDate.setText(currentDate);

        rvMediaPreviews.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        mediaAdapter = new MediaPreviewAdapter(selectedMediaUris, this, this);
        rvMediaPreviews.setAdapter(mediaAdapter);

        layoutAddPhotosVideos.setOnClickListener(v -> openGalleryForMedia());
        btnSubmitData.setOnClickListener(v -> submitPlantationData());

        pickMediaLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        if (result.getData().getClipData() != null) {
                            int count = result.getData().getClipData().getItemCount();
                            for (int i = 0; i < count; i++) {
                                Uri uri = result.getData().getClipData().getItemAt(i).getUri();
                                if (uri != null) {
                                    selectedMediaUris.add(uri);
                                }
                            }
                        } else if (result.getData().getData() != null) {
                            Uri uri = result.getData().getData();
                            if (uri != null) {
                                selectedMediaUris.add(uri);
                            }
                        }
                        mediaAdapter.notifyDataSetChanged();
                        updateMediaStatusText();
                    }
                });

        requestLocationAndGetLastLocation();
        updateMediaStatusText();
    }

    private void updateMediaStatusText() {
        if (selectedMediaUris.isEmpty()) {
            tvMediaStatus.setText("No media selected");
            tvMediaStatus.setVisibility(View.GONE);
        } else {
            tvMediaStatus.setText(selectedMediaUris.size() + " media items selected");
            tvMediaStatus.setVisibility(View.VISIBLE);
        }
    }

    private void requestLocationAndGetLastLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
        } else {
            getLastLocation();
        }
    }

    private void getLastLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
                if (location != null) {
                    currentLat = location.getLatitude();
                    currentLng = location.getLongitude();
                    etLocation.setText(String.format(Locale.getDefault(), "%.4f, %.4f", currentLat, currentLng));
                } else {
                    etLocation.setText("Location not found (GPS Auto-Fill)");
                    Toast.makeText(this, "Could not get current location.", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getLastLocation();
            } else {
                Toast.makeText(this, "Location permission denied. Cannot auto-fill location.", Toast.LENGTH_SHORT).show();
                etLocation.setText("Location not available");
            }
        }
    }

    private void openGalleryForMedia() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"image/*", "video/*"});
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        pickMediaLauncher.launch(intent);
    }

    private void submitPlantationData() {
        String projectTitle = etProjectTitle.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String speciesQuantity = etSpeciesQuantity.getText().toString().trim();
        String date = etDate.getText().toString().trim();

        if (projectTitle.isEmpty() || location.isEmpty() || speciesQuantity.isEmpty() || date.isEmpty() || selectedMediaUris.isEmpty()) {
            Toast.makeText(this, "Please fill all fields and select at least one photo/video.", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this, "Uploading data...", Toast.LENGTH_LONG).show();
        uploadAllMediaToCloudinary(projectTitle, location, speciesQuantity, date);
    }

    private void uploadAllMediaToCloudinary(String projectTitle, String location, String speciesQuantity, String date) {
        List<String> mediaUrls = new ArrayList<>();
        AtomicInteger uploadsCompleted = new AtomicInteger(0);
        int totalUploads = selectedMediaUris.size();

        if (totalUploads == 0) {
            saveToFirebase(mediaUrls, projectTitle, location, speciesQuantity, date);
            return;
        }

        for (Uri uri : selectedMediaUris) {
            new Thread(() -> {
                File tempFile = null;
                try {
                    tempFile = FileUtils.getTempFileFromUri(this, uri);
                    if (tempFile == null) {
                        Log.e(TAG, "Failed to create temp file for URI: " + uri.toString());
                        runOnUiThread(() -> Toast.makeText(AddPlantActivity.this, "Error processing a file. Please try again.", Toast.LENGTH_SHORT).show());
                        return; // Exit thread early
                    }

                    Map uploadResult = cloudinary.uploader().upload(tempFile, ObjectUtils.emptyMap());
                    String mediaUrl = (String) uploadResult.get("secure_url");
                    if (mediaUrl != null) {
                        synchronized (mediaUrls) {
                            mediaUrls.add(mediaUrl);
                        }
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Upload to Cloudinary failed for file: " + uri.toString(), e);
                    runOnUiThread(() -> Toast.makeText(AddPlantActivity.this, "Upload failed for a file. Check logs.", Toast.LENGTH_SHORT).show());
                } finally {
                    if (tempFile != null && tempFile.exists()) {
                        tempFile.delete();
                    }
                    if (uploadsCompleted.incrementAndGet() == totalUploads) {
                        runOnUiThread(() -> saveToFirebase(mediaUrls, projectTitle, location, speciesQuantity, date));
                    }
                }
            }).start();
        }
    }

    private void saveToFirebase(List<String> mediaUrls, String projectTitle, String location, String speciesQuantity, String date) {
        UploadItem item = new UploadItem(mediaUrls, currentLat, currentLng, date, projectTitle, location, speciesQuantity);
        String key = dbRef.push().getKey();
        if (key != null) {
            dbRef.child(key).setValue(item)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(AddPlantActivity.this, "Data submitted successfully!", Toast.LENGTH_LONG).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(AddPlantActivity.this, "Failed to save to Firebase: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        }
    }

    @Override
    public void onMediaClick(Uri uri, boolean isVideo) {
        if (isVideo) {
            playVideoInDialog(uri);
        } else {
            Toast.makeText(this, "Image clicked: " + uri.getLastPathSegment(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRemoveClick(int position) {
        selectedMediaUris.remove(position);
        mediaAdapter.notifyItemRemoved(position);
        mediaAdapter.notifyItemRangeChanged(position, selectedMediaUris.size());
        updateMediaStatusText();
        Toast.makeText(this, "Media removed.", Toast.LENGTH_SHORT).show();
    }

    private void playVideoInDialog(Uri videoUri) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_video_player, null);
        builder.setView(dialogView);

        VideoView dialogVideoView = dialogView.findViewById(R.id.dialogVideoView);
        MediaController mediaController = new MediaController(this);
        mediaController.setAnchorView(dialogVideoView);
        dialogVideoView.setMediaController(mediaController);
        dialogVideoView.setVideoURI(videoUri);
        dialogVideoView.start();

        AlertDialog dialog = builder.create();
        dialog.show();
    }
}