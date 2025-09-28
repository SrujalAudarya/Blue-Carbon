// File: com/codehunter/bluecarbon/UploadsFragment.java
package com.codehunter.bluecarbon;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class UploadsFragment extends Fragment {

    private RecyclerView rvUploads;
    private TextView tvEmpty;
    private MaterialButton btnAddNewPlantation; // Renamed to clearly reflect its purpose
    private UploadAdapter adapter;
    private List<UploadItem> uploadList = new ArrayList<>();
    private DatabaseReference dbRef;

    public UploadsFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_uploads, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // UI elements
        rvUploads = view.findViewById(R.id.rvUploads);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        btnAddNewPlantation = view.findViewById(R.id.btnAddNewPlantation);

        // RecyclerView setup
        rvUploads.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new UploadAdapter(uploadList, getContext());
        rvUploads.setAdapter(adapter);

        // Firebase setup
        dbRef = FirebaseDatabase.getInstance().getReference("uploads");

        // Button click listener to open AddPlantActivity
        btnAddNewPlantation.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), AddPlantActivity.class);
            startActivity(intent); // No mediaUri passed directly here, it's chosen in AddPlantActivity
        });

        // Load data from Firebase
        listenToUploads();
    }

    private void listenToUploads() {
        dbRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                uploadList.clear();
                for (DataSnapshot snap : snapshot.getChildren()) {
                    UploadItem item = snap.getValue(UploadItem.class);
                    if (item != null) uploadList.add(0, item); // Add to top for most recent
                }
                adapter.notifyDataSetChanged();
                updateEmptyState();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle error
            }
        });
    }

    private void updateEmptyState() {
        if (uploadList.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            rvUploads.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            rvUploads.setVisibility(View.VISIBLE);
        }
    }
}