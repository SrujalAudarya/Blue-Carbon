package com.codehunter.bluecarbon;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import android.widget.VideoView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import androidx.appcompat.app.AppCompatActivity;

public class AddPlantActivity extends AppCompatActivity {

    ImageView imagePreview;
    VideoView videoPreview;
    EditText etAddress, etDescription;
    Button btnSubmit;

    Uri mediaUri;
    boolean isVideo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_plant);

        imagePreview = findViewById(R.id.imgPreview);
        etAddress = findViewById(R.id.etAddress);
        videoPreview = findViewById(R.id.videoPreview);
        etDescription = findViewById(R.id.etDescription);
        btnSubmit = findViewById(R.id.btnSubmit);
        ChipGroup chipGroup = findViewById(R.id.chipGroupPlantTypes);

        String[] plantTypes = {"Mangroves", "Salt Marshes", "Seagrasses"};

        // Receive data from HomeActivity
        mediaUri = getIntent().getParcelableExtra("mediaUri");
        isVideo = getIntent().getBooleanExtra("isVideo", false);

        for (String type : plantTypes) {
            Chip chip = new Chip(this);
            chip.setText(type);
            chip.setChipBackgroundColorResource(R.color.blue_light);
            chip.setTextColor(getResources().getColor(R.color.blue_primary));
            chip.setCheckable(true); // allow selection
            chipGroup.addView(chip);
        }

        // Show preview
        if (isVideo) {
            imagePreview.setVisibility(View.GONE);
            videoPreview.setVisibility(View.VISIBLE);
            videoPreview.setVideoURI(mediaUri);
            videoPreview.start();
        } else {
            videoPreview.setVisibility(View.GONE);
            imagePreview.setVisibility(View.VISIBLE);
            imagePreview.setImageURI(mediaUri);
        }

        btnSubmit.setOnClickListener(v -> {
            String address = etAddress.getText().toString().trim();
            String desc = etDescription.getText().toString().trim();

            if (address.isEmpty() || desc.isEmpty()) {
                Toast.makeText(this, "Please fill Address & Description", Toast.LENGTH_SHORT).show();
                return;
            }

            // Pass back to HomeActivity
            Intent resultIntent = new Intent();
            resultIntent.putExtra("mediaUri", mediaUri);
            resultIntent.putExtra("isVideo", isVideo);
            resultIntent.putExtra("address", address);
            resultIntent.putExtra("description", desc);
            setResult(RESULT_OK, resultIntent);
            finish();
        });
    }
}
