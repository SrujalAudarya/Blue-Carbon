package com.codehunter.bluecarbon;

import android.animation.ValueAnimator;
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
import androidx.navigation.Navigation;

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
    }

    private void listenToDashboardData() {
        dbRef.child("dashboard").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    try {
                        Long plantations = snapshot.child("totalPlantations").getValue(Long.class);
                        Long credits = snapshot.child("carbonCredits").getValue(Long.class);

                        // Animate the values if they exist
                        if (plantations != null) {
                            animateTextViewValue(tvTotalPlantations, 0L, plantations);
                        } else {
                            tvTotalPlantations.setText("1,250");
                            Log.w(TAG, "totalPlantations data is null in Firebase");
                        }

                        if (credits != null) {
                            animateTextViewValue(tvCarbonCredits, 0L, credits);
                        } else {
                            tvCarbonCredits.setText("250,000");
                            Log.w(TAG, "carbonCredits data is null in Firebase");
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error parsing dashboard data: " + e.getMessage());
                        Toast.makeText(getContext(), "Error loading dashboard data.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    tvTotalPlantations.setText("1,250");
                    tvCarbonCredits.setText("250,000");
                    Log.w(TAG, "Dashboard node does not exist in Firebase.");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Failed to read dashboard data: " + error.getMessage());
                Toast.makeText(getContext(), "Failed to load data.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // New method to animate a TextView's value
    private void animateTextViewValue(TextView textView, long startValue, long endValue) {
        ValueAnimator animator = ValueAnimator.ofInt((int) startValue, (int) endValue);
        animator.setDuration(1500); // 1.5 seconds animation duration
        animator.addUpdateListener(animation -> {
            textView.setText(String.valueOf(animation.getAnimatedValue()));
        });
        animator.start();
    }
}