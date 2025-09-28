package com.codehunter.bluecarbon;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class HomeFragment extends Fragment {

    private static final String TAG = "HomeFragment";

    private TextView tvTotalPlantations;
    private TextView tvCarbonCredits;
    private MaterialButton btnAddNewPlantation, btnViewHistory;
    private DatabaseReference dbRef;

    public HomeFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize TextViews based on the provided XML
        tvTotalPlantations = view.findViewById(R.id.tvTotalPlantations);
        tvCarbonCredits = view.findViewById(R.id.tvCarbonCredits);
        btnAddNewPlantation = view.findViewById(R.id.btnQuickUpload);
        btnViewHistory = view.findViewById(R.id.btnViewHistory);

        // Initialize Firebase Database reference
        dbRef = FirebaseDatabase.getInstance().getReference();

        // Listen for data changes
        listenToDashboardData();
        // The listenToAlerts method is no longer needed as tvAlerts is not in the XML
        // listenToAlerts();

        btnAddNewPlantation.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), AddPlantActivity.class);
            startActivity(intent); // No mediaUri passed directly here, it's chosen in AddPlantActivity
        });

        btnViewHistory.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), UploadsFragment.class);
            startActivity(intent); // No mediaUri passed directly here, it's chosen in AddPlantActivity
        });
    }

    private void listenToDashboardData() {
        dbRef.child("dashboard").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    try {
                        // Use a long to handle large numbers for credits and plantations
                        Long plantations = snapshot.child("totalPlantations").getValue(Long.class);
                        Long credits = snapshot.child("carbonCredits").getValue(Long.class);

                        if (plantations != null) {
                            tvTotalPlantations.setText(String.valueOf(plantations));
                        } else {
                            tvTotalPlantations.setText("1,250"); // Default value if data is null
                            Log.w(TAG, "totalPlantations data is null in Firebase");
                        }

                        if (credits != null) {
                            tvCarbonCredits.setText(String.valueOf(credits));
                        } else {
                            tvCarbonCredits.setText("250,000"); // Default value if data is null
                            Log.w(TAG, "carbonCredits data is null in Firebase");
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error parsing dashboard data: " + e.getMessage());
                        Toast.makeText(getContext(), "Error loading dashboard data.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    // Handle the case where the "dashboard" node doesn't exist
                    tvTotalPlantations.setText("1,250");
                    tvCarbonCredits.setText("250,000");
                    Log.w(TAG, "Dashboard node does not exist in Firebase.");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Log the error and show a user-friendly message
                Log.e(TAG, "Failed to read dashboard data: " + error.getMessage());
                Toast.makeText(getContext(), "Failed to load data.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // This method is now commented out as there is no tvAlerts in the provided XML
    /*
    private void listenToAlerts() {
        dbRef.child("alerts").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                StringBuilder alerts = new StringBuilder();
                if (snapshot.exists()) {
                    for (DataSnapshot alertSnap : snapshot.getChildren()) {
                        String alert = alertSnap.getValue(String.class);
                        if (alert != null) {
                            alerts.append("• ").append(alert).append("\n");
                        }
                    }
                    tvAlerts.setText(alerts.toString());
                } else {
                    tvAlerts.setText("No new notifications.");
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Failed to read alerts: " + error.getMessage());
                // No Toast here to avoid being too intrusive for a non-critical error
            }
        });
    }
    */
}