package com.codehunter.bluecarbon;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;

public class ProfileSetupActivity extends AppCompatActivity {

    private CircleImageView ivProfilePicture;
    private EditText etName, etPhoneNumber, etNgoName, etRole;
    private Button btnSaveProfile;
    private TextView tvChangePhoto, tvSkipSetup;

    private Uri selectedImageUri;
    private FirebaseAuth mAuth;
    private DatabaseReference userDbRef;
    private Cloudinary cloudinary;

    private ActivityResultLauncher<Intent> imagePickerLauncher;

    private static final String PREFS_NAME = "MyAppPrefs";
    private static final String PREF_PROFILE_SETUP_COMPLETED = "profile_setup_completed";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile_setup);

        // UI Initialization
        ivProfilePicture = findViewById(R.id.ivProfilePicture);
        etName = findViewById(R.id.etName);
        etPhoneNumber = findViewById(R.id.etPhoneNumber);
        etNgoName = findViewById(R.id.etNgoName);
        etRole = findViewById(R.id.etRole);
        btnSaveProfile = findViewById(R.id.btnSaveProfile);
        tvChangePhoto = findViewById(R.id.tvChangePhoto);
        tvSkipSetup = findViewById(R.id.tvSkipSetup);

        // Firebase & Cloudinary setup
        mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        userDbRef = FirebaseDatabase.getInstance().getReference("users").child(currentUser.getUid());
        cloudinary = new Cloudinary(ObjectUtils.asMap(
                "cloud_name", "YOUR_CLOUD_NAME", // Replace
                "api_key", "YOUR_API_KEY",       // Replace
                "api_secret", "YOUR_API_SECRET"));// Replace

        // Image picker setup
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        selectedImageUri = result.getData().getData();
                        if (selectedImageUri != null) {
                            Glide.with(this).load(selectedImageUri).into(ivProfilePicture);
                            tvChangePhoto.setText("Change Photo");
                        }
                    }
                });

        // Click listeners
        ivProfilePicture.setOnClickListener(v -> openGalleryForImage());
        tvChangePhoto.setOnClickListener(v -> openGalleryForImage());
        btnSaveProfile.setOnClickListener(v -> saveProfileData());
        tvSkipSetup.setOnClickListener(v -> finishSetup());
    }

    private void openGalleryForImage() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        imagePickerLauncher.launch(intent);
    }

    private void saveProfileData() {
        String name = etName.getText().toString().trim();
        String phoneNumber = etPhoneNumber.getText().toString().trim();
        String ngoName = etNgoName.getText().toString().trim();
        String role = etRole.getText().toString().trim();

        if (name.isEmpty() || phoneNumber.isEmpty() || ngoName.isEmpty() || role.isEmpty()) {
            Toast.makeText(this, "Please fill all fields.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedImageUri != null) {
            uploadImageAndSaveDetails(name, phoneNumber, ngoName, role);
        } else {
            saveDetailsToFirebase(null, name, phoneNumber, ngoName, role);
        }
    }

    private void uploadImageAndSaveDetails(String name, String phoneNumber, String ngoName, String role) {
        Toast.makeText(this, "Uploading image...", Toast.LENGTH_SHORT).show();
        File tempFile = FileUtils.getTempFileFromUri(this, selectedImageUri); // Assumes FileUtils is available
        if (tempFile == null) {
            Toast.makeText(this, "Failed to get image file.", Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(() -> {
            try {
                HashMap uploadResult = (HashMap) cloudinary.uploader().upload(tempFile, ObjectUtils.emptyMap());
                String imageUrl = (String) uploadResult.get("secure_url");
                tempFile.delete(); // Clean up temp file
                runOnUiThread(() -> saveDetailsToFirebase(imageUrl, name, phoneNumber, ngoName, role));
            } catch (Exception e) {
                e.printStackTrace();
                tempFile.delete();
                runOnUiThread(() -> Toast.makeText(ProfileSetupActivity.this, "Image upload failed.", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void saveDetailsToFirebase(String imageUrl, String name, String phoneNumber, String ngoName, String role) {
        Map<String, Object> profileData = new HashMap<>();
        profileData.put("name", name);
        profileData.put("phoneNumber", phoneNumber);
        profileData.put("ngoName", ngoName);
        profileData.put("role", role);
        if (imageUrl != null) {
            profileData.put("profileImageUrl", imageUrl);
        } else {
            profileData.put("profileImageUrl", ""); // No image selected
        }
        profileData.put("isSetupComplete", true); // Flag to prevent showing this screen again

        userDbRef.updateChildren(profileData)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(ProfileSetupActivity.this, "Profile saved!", Toast.LENGTH_SHORT).show();
                    finishSetup();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(ProfileSetupActivity.this, "Failed to save profile.", Toast.LENGTH_SHORT).show();
                });
    }

    private void finishSetup() {
        // Save flag in shared preferences as a backup
        SharedPreferences.Editor editor = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putBoolean(PREF_PROFILE_SETUP_COMPLETED, true);
        editor.apply();

        startActivity(new Intent(this, HomeActivity.class));
        finish();
    }
}