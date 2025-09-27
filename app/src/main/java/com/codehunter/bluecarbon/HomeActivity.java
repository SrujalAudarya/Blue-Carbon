package com.codehunter.bluecarbon;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

public class HomeActivity extends AppCompatActivity {
    RecyclerView rvUploads;
    View overlayDim;
    TextView tvEmpty;
    LinearLayout actionSheet;
    UploadAdapter adapter;
    List<UploadItem> uploadList = new ArrayList<>();
    FloatingActionButton fabUpload, btnCaptureImage, btnCaptureVideo, btnPickGallery;
    FusedLocationProviderClient fusedLocationClient;
    double currentLat = 0, currentLng = 0;
    DatabaseReference dbRef;
    Cloudinary cloudinary;
    FirebaseAuth mAuth;
    GoogleSignInClient googleSignInClient;

    // ActivityResult Launchers
    ActivityResultLauncher<Intent> pickLauncher;
    ActivityResultLauncher<Intent> cameraLauncher;
    ActivityResultLauncher<Intent> addPlantLauncher;
    Uri selectedUri;
    boolean selectedIsVideo;

    // Permission launcher for Camera + Audio
    ActivityResultLauncher<String[]> permissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home_motion);

        boolean firstTime = getSharedPreferences("MyAppPrefs", MODE_PRIVATE)
                .getBoolean("firstTimeHome", true);
        if (firstTime) {
            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Welcome!")
                    .setMessage("Thanks for installing BlueCarbon.\nEnjoy the app!")
                    .setPositiveButton("OK", (dialog, which) -> dialog.dismiss())
                    .show();

            getSharedPreferences("MyAppPrefs", MODE_PRIVATE)
                    .edit()
                    .putBoolean("firstTimeHome", false)
                    .apply();
        }

        overlayDim = findViewById(R.id.overlayDim);
        actionSheet = findViewById(R.id.actionSheet);
        tvEmpty = findViewById(R.id.tvEmpty);

        overlayDim.setOnClickListener(v -> hideActionSheet());

        mAuth = FirebaseAuth.getInstance();

        // Google Sign-in Client (for logout)
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .build();
        googleSignInClient = GoogleSignIn.getClient(this, gso);

        // Toolbar
        MaterialToolbar toolbar = findViewById(R.id.topAppBar);
        toolbar.setOnMenuItemClickListener(this::onMenuItemClick);

        // RecyclerView
        rvUploads = findViewById(R.id.rvUploads);
        rvUploads.setLayoutManager(new LinearLayoutManager(this));
        adapter = new UploadAdapter(uploadList, this);
        rvUploads.setAdapter(adapter);

        // FAB + ActionSheet buttons
        fabUpload = findViewById(R.id.fabUpload);
        btnCaptureImage = findViewById(R.id.btnCaptureImage);
        btnCaptureVideo = findViewById(R.id.btnCaptureVideo);
        btnPickGallery = findViewById(R.id.btnPickGallery);

        fabUpload.setOnClickListener(v -> toggleActionSheet());
        btnCaptureImage.setOnClickListener(v -> openCameraImage());
        btnCaptureVideo.setOnClickListener(v -> openCameraVideo());
        btnPickGallery.setOnClickListener(v -> openGallery());

        // Location + Firebase
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        dbRef = FirebaseDatabase.getInstance().getReference("uploads");

        // Cloudinary
        cloudinary = new Cloudinary(ObjectUtils.asMap(
                "cloud_name", "dexkyogfa",
                "api_key", "317244622787793",
                "api_secret", "E6Sgw26_tCj4vCkKkCmYN_FrQio"));

        // Permission launcher
        permissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestMultiplePermissions(),
                result -> {
                    Boolean cameraGranted = result.getOrDefault(Manifest.permission.CAMERA, false);
                    Boolean audioGranted = result.getOrDefault(Manifest.permission.RECORD_AUDIO, false);

                    if (cameraGranted && audioGranted) {
                        openCameraVideoInternal();
                    } else {
                        Toast.makeText(this, "Camera & Audio permissions are required", Toast.LENGTH_SHORT).show();
                    }
                });

        // ActivityResult Launchers
        pickLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri uri = result.getData().getData();
                        if (uri != null) {
                            openAddPlantActivity(uri, false);
                        }
                    }
                });

        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri uri = result.getData().getData();
                        if (uri != null) {
                            // For both image and video camera results
                            openAddPlantActivity(uri, selectedIsVideo);
                        }
                    }
                });


        addPlantLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri mediaUri = result.getData().getParcelableExtra("mediaUri");
                        boolean isVideo = result.getData().getBooleanExtra("isVideo", false);
                        String address = result.getData().getStringExtra("address");
                        String description = result.getData().getStringExtra("description");

                        // Upload now with details
                        uploadToCloudinary(mediaUri, isVideo, address, description);
                    }
                });

        getLastLocation();

        // 🔹 Load uploads automatically from Firebase
        listenToUploads();

        // Initial empty state
        updateEmptyState();
    }

    private void openAddPlantActivity(Uri uri, boolean isVideo) {
        Intent intent = new Intent(this, AddPlantActivity.class);
        intent.putExtra("mediaUri", uri);
        intent.putExtra("isVideo", isVideo);
        addPlantLauncher.launch(intent);
    }


    // 🔹 Show action sheet
    private void showActionSheet() {
        overlayDim.setVisibility(View.VISIBLE);
        Animation fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);
        overlayDim.startAnimation(fadeIn);

        actionSheet.setVisibility(View.VISIBLE);
        Animation slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_up);
        actionSheet.startAnimation(slideUp);
    }

    // 🔹 Hide action sheet
    private void hideActionSheet() {
        Animation fadeOut = AnimationUtils.loadAnimation(this, R.anim.fade_out);
        overlayDim.startAnimation(fadeOut);
        overlayDim.setVisibility(View.GONE);

        Animation slideDown = AnimationUtils.loadAnimation(this, R.anim.slide_down);
        slideDown.setAnimationListener(new Animation.AnimationListener() {
            @Override public void onAnimationStart(Animation animation) { }
            @Override public void onAnimationEnd(Animation animation) {
                actionSheet.setVisibility(View.GONE);
            }
            @Override public void onAnimationRepeat(Animation animation) { }
        });
        actionSheet.startAnimation(slideDown);
    }

    // 🔹 Update empty state UI
    private void updateEmptyState() {
        if (uploadList.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            rvUploads.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            rvUploads.setVisibility(View.VISIBLE);
        }
    }

    // 🔹 Toggle action sheet
    private void toggleActionSheet() {
        if (actionSheet.getVisibility() == View.VISIBLE) hideActionSheet();
        else showActionSheet();
    }

    // 🔹 Toolbar menu clicks
    private boolean onMenuItemClick(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_profile) {
            Toast.makeText(this, "Profile clicked", Toast.LENGTH_SHORT).show();
            return true;
        } else if (item.getItemId() == R.id.action_logout) {
            logoutUser();
            return true;
        }
        return false;
    }

    private void logoutUser() {
        // Create a custom title
        TextView customTitle = new TextView(this);
        customTitle.setText("Logout");
        customTitle.setPadding(50, 40, 50, 40);
        customTitle.setTextSize(20);
        customTitle.setTextColor(getResources().getColor(R.color.blue_primary));
        customTitle.setTypeface(null, Typeface.BOLD);

        androidx.appcompat.app.AlertDialog dialog = new androidx.appcompat.app.AlertDialog.Builder(this)
                .setCustomTitle(customTitle) // use custom title
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Yes", (d, which) -> {
                    mAuth.signOut();
                    googleSignInClient.signOut().addOnCompleteListener(task -> {
                        getSharedPreferences("MyAppPrefs", MODE_PRIVATE)
                                .edit()
                                .putBoolean("isLoggedIn", false)
                                .apply();
                        startActivity(new Intent(HomeActivity.this, LoginActivity.class));
                        finish();
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();

        // Background color
        dialog.getWindow().setBackgroundDrawableResource(R.color.blue_light);

        // Buttons text color
        dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE)
                .setTextColor(getResources().getColor(R.color.blue_dark));
        dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_NEGATIVE)
                .setTextColor(getResources().getColor(R.color.blue_dark));

        // Message text color
        TextView message = dialog.findViewById(android.R.id.message);
        if (message != null) {
            message.setTextColor(getResources().getColor(R.color.blue_primary));
        }
    }


    // 🔹 Get last location
    private void getLastLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 101);
            return;
        }
        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                currentLat = location.getLatitude();
                currentLng = location.getLongitude();
            }
        });
    }

    // 🔹 Open Gallery
    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"image/*", "video/*"});
        pickLauncher.launch(intent);
    }

    // 🔹 Open Camera Image
    private void openCameraImage() {
        selectedIsVideo = false;
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, 102);
        } else {
            Intent intent = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
            cameraLauncher.launch(intent);
        }
    }

    // 🔹 Open Camera Video
    private void openCameraVideo() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED
                || ActivityCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            permissionLauncher.launch(new String[]{Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO});
        } else {
            openCameraVideoInternal();
        }
    }

    private void openCameraVideoInternal() {
        selectedIsVideo = true;
        Intent intent = new Intent(android.provider.MediaStore.ACTION_VIDEO_CAPTURE);
        cameraLauncher.launch(intent);
    }

    // 🔹 Upload to Cloudinary
    private void uploadToCloudinary(Uri uri, boolean isVideo, String address, String description) {
        String filePath = FileUtils.getPath(this, uri);
        if (filePath == null) {
            Toast.makeText(this, "File path error", Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(() -> {
            try {
                HashMap uploadResult = (HashMap) cloudinary.uploader().upload(new File(filePath),
                        ObjectUtils.emptyMap());
                String url = (String) uploadResult.get("secure_url");
                runOnUiThread(() -> saveToFirebase(url, isVideo, address, description));
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(HomeActivity.this, "Upload failed", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }


    // 🔹 Save upload to Firebase
    private void saveToFirebase(String url, boolean isVideo, String address, String description) {
        String time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        UploadItem item = new UploadItem(url, isVideo, currentLat, currentLng, time, address, description);
        String key = dbRef.push().getKey();
        dbRef.child(key).setValue(item);

        uploadList.add(0, item);
        adapter.notifyItemInserted(0);
        rvUploads.scrollToPosition(0);
        updateEmptyState();
    }


    // 🔹 Listen to uploads from Firebase
    private void listenToUploads() {
        dbRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                uploadList.clear();
                for (DataSnapshot snap : snapshot.getChildren()) {
                    UploadItem item = snap.getValue(UploadItem.class);
                    if (item != null) uploadList.add(0, item);
                }
                adapter.notifyDataSetChanged();
                updateEmptyState();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        });
    }

    // 🔹 Permissions
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 101 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            getLastLocation();
        } else if (requestCode == 102 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            openCameraImage();
        }
    }
}
