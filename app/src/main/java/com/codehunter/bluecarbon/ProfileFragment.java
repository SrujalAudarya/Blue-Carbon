package com.codehunter.bluecarbon;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import de.hdodenhof.circleimageview.CircleImageView;

public class ProfileFragment extends Fragment {

    private TextView tvUserName, tvNgoName, tvUserEmail, tvUserPhone;
    private CircleImageView ivProfilePicture;
    private Button btnUpdateProfile, btnLogout;

    private FirebaseAuth mAuth;
    private GoogleSignInClient googleSignInClient;
    private DatabaseReference userDbRef;

    public ProfileFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize UI components
        tvUserName = view.findViewById(R.id.tvUserName);
        tvNgoName = view.findViewById(R.id.tvNgoName);
        tvUserEmail = view.findViewById(R.id.tvUserEmail);
        tvUserPhone = view.findViewById(R.id.tvUserPhone);
        ivProfilePicture = view.findViewById(R.id.ivProfilePicture);
        btnUpdateProfile = view.findViewById(R.id.btnUpdateProfile);
        btnLogout = view.findViewById(R.id.btnLogout);

        // Initialize Firebase Auth and Database
        mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser != null) {
            userDbRef = FirebaseDatabase.getInstance().getReference("users").child(currentUser.getUid());
            loadUserProfile(currentUser);
        } else {
            // Redirect to login if user is not logged in
            startActivity(new Intent(getContext(), LoginActivity.class));
            requireActivity().finish();
        }

        // Google Sign-in Client for logout
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN).requestEmail().build();
        googleSignInClient = GoogleSignIn.getClient(requireActivity(), gso);

        // Button click listeners
        btnUpdateProfile.setOnClickListener(v -> {
            // Start the UpdateProfileActivity to allow the user to edit their details
            Intent intent = new Intent(getContext(), UpdateProfileActivity.class);
            startActivity(intent);
        });

        btnLogout.setOnClickListener(v -> showLogoutDialog());
    }

    private void loadUserProfile(FirebaseUser user) {
        // Listen for data changes from the database
        userDbRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    // Get data from the snapshot
                    String name = snapshot.child("name").getValue(String.class);
                    String ngoName = snapshot.child("ngoName").getValue(String.class);
                    String email = snapshot.child("email").getValue(String.class);
                    String phone = snapshot.child("phoneNumber").getValue(String.class);
                    String profileImageUrl = snapshot.child("profileImageUrl").getValue(String.class);

                    // Populate UI with data, using null-safe checks
                    tvUserName.setText(name != null ? name : "User Name");
                    tvNgoName.setText(ngoName != null ? ngoName : "No NGO Found");
                    tvUserEmail.setText(email != null ? email : "No Email");
                    tvUserPhone.setText(phone != null ? phone : "No Phone Number");

                    if (profileImageUrl != null && !profileImageUrl.isEmpty()) {
                        Glide.with(requireContext()).load(profileImageUrl).into(ivProfilePicture);
                    } else {
                        // Use a default image if no profile picture is available
                        ivProfilePicture.setImageResource(R.drawable.ic_person);
                    }
                } else {
                    Toast.makeText(getContext(), "User data not found in database.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Failed to load user data: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showLogoutDialog() {
        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle("Logout")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Yes", (d, which) -> {
                    mAuth.signOut();
                    googleSignInClient.signOut().addOnCompleteListener(task -> {
                        startActivity(new Intent(getContext(), LoginActivity.class));
                        requireActivity().finish();
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}