package com.codehunter.bluecarbon;

import android.Manifest;
import android.content.Intent;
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
import com.google.android.material.appbar.MaterialToolbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;

public class UpdateProfileActivity extends AppCompatActivity {

    private CircleImageView ivUpdateProfilePicture;
    private TextView tvChangePhoto;
    private EditText etName, etNgoName, etRole, etPhoneNumber;
    private Button btnSaveChanges;

    private FirebaseAuth mAuth;
    private DatabaseReference userDbRef;
    private StorageReference userStorageRef;

    private Uri newProfileImageUri;
    private ActivityResultLauncher<Intent> imagePickerLauncher;

    // Cloudinary setup (using your credentials)
    private Cloudinary cloudinary;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_profile);

        // Initialize UI
        MaterialToolbar topAppBar = findViewById(R.id.topAppBar);
        ivUpdateProfilePicture = findViewById(R.id.ivUpdateProfilePicture);
        tvChangePhoto = findViewById(R.id.tvChangePhoto);
        etName = findViewById(R.id.etName);
        etNgoName = findViewById(R.id.etNgoName);
        etRole = findViewById(R.id.etRole);
        etPhoneNumber = findViewById(R.id.etPhoneNumber);
        btnSaveChanges = findViewById(R.id.btnSaveChanges);

        // Back arrow
        topAppBar.setNavigationOnClickListener(v -> finish());

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            finish(); // End the activity if no user is logged in
            return;
        }

        userDbRef = FirebaseDatabase.getInstance().getReference("users").child(currentUser.getUid());

        // Initialize Cloudinary
        cloudinary = new Cloudinary(ObjectUtils.asMap(
                "cloud_name", "dexkyogfa",
                "api_key", "317244622787793",
                "api_secret", "E6Sgw26_tCj4vCkKkCmYN_FrQio"));

        // Set up the image picker launcher
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        newProfileImageUri = result.getData().getData();
                        if (newProfileImageUri != null) {
                            Glide.with(this).load(newProfileImageUri).into(ivUpdateProfilePicture);
                        }
                    }
                });

        // Load existing profile data
        loadExistingProfileData();

        // Click listeners
        tvChangePhoto.setOnClickListener(v -> openGalleryForImage());
        btnSaveChanges.setOnClickListener(v -> saveProfileChanges());
    }

    private void loadExistingProfileData() {
        userDbRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String name = snapshot.child("name").getValue(String.class);
                    String ngoName = snapshot.child("ngoName").getValue(String.class);
                    String role = snapshot.child("role").getValue(String.class);
                    String phoneNumber = snapshot.child("phoneNumber").getValue(String.class);
                    String profileImageUrl = snapshot.child("profileImageUrl").getValue(String.class);

                    etName.setText(name);
                    etNgoName.setText(ngoName);
                    etRole.setText(role);
                    etPhoneNumber.setText(phoneNumber);

                    if (profileImageUrl != null && !profileImageUrl.isEmpty()) {
                        Glide.with(UpdateProfileActivity.this).load(profileImageUrl).into(ivUpdateProfilePicture);
                    }
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(UpdateProfileActivity.this, "Failed to load profile data.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void openGalleryForImage() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        imagePickerLauncher.launch(intent);
    }

    private void saveProfileChanges() {
        String name = etName.getText().toString().trim();
        String ngoName = etNgoName.getText().toString().trim();
        String role = etRole.getText().toString().trim();
        String phoneNumber = etPhoneNumber.getText().toString().trim();

        if (name.isEmpty() || ngoName.isEmpty() || role.isEmpty() || phoneNumber.isEmpty()) {
            Toast.makeText(this, "All fields must be filled.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Check if a new image was selected
        if (newProfileImageUri != null) {
            uploadImageAndSaveData(name, ngoName, role, phoneNumber);
        } else {
            saveDataToFirebase(null, name, ngoName, role, phoneNumber);
        }
    }

    private void uploadImageAndSaveData(String name, String ngoName, String role, String phoneNumber) {
        Toast.makeText(this, "Uploading image...", Toast.LENGTH_SHORT).show();
        File tempFile = FileUtils.getTempFileFromUri(this, newProfileImageUri);
        if (tempFile == null) {
            Toast.makeText(this, "Failed to get image file.", Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(() -> {
            try {
                HashMap uploadResult = (HashMap) cloudinary.uploader().upload(tempFile, ObjectUtils.emptyMap());
                String imageUrl = (String) uploadResult.get("secure_url");
                tempFile.delete(); // Clean up temp file
                runOnUiThread(() -> saveDataToFirebase(imageUrl, name, ngoName, role, phoneNumber));
            } catch (Exception e) {
                e.printStackTrace();
                tempFile.delete(); // Clean up on error
                runOnUiThread(() -> Toast.makeText(UpdateProfileActivity.this, "Image upload failed.", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void saveDataToFirebase(String imageUrl, String name, String ngoName, String role, String phoneNumber) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("name", name);
        updates.put("ngoName", ngoName);
        updates.put("role", role);
        updates.put("phoneNumber", phoneNumber);

        if (imageUrl != null) {
            updates.put("profileImageUrl", imageUrl);
        }

        userDbRef.updateChildren(updates)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(UpdateProfileActivity.this, "Profile updated successfully!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(UpdateProfileActivity.this, "Failed to update profile.", Toast.LENGTH_SHORT).show();
                });
    }
}