package com.codehunter.bluecarbon;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import java.util.List;

public class UploadAdapter extends RecyclerView.Adapter<UploadAdapter.UploadViewHolder> {

    private List<UploadItem> uploadList;
    private Context context;

    public UploadAdapter(List<UploadItem> uploadList, Context context) {
        this.uploadList = uploadList;
        this.context = context;
    }

    @NonNull
    @Override
    public UploadViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_upload, parent, false);
        return new UploadViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UploadViewHolder holder, int position) {
        UploadItem item = uploadList.get(position);
        String status = item.getStatus(); // Null-safe check already implemented in previous fix

        holder.tvProjectTitle.setText(item.getProjectTitle() != null ? item.getProjectTitle() : "No Title");
        holder.tvLocation.setText(item.getLocationAddress() != null ? item.getLocationAddress() : "Location Unknown");
        holder.tvSpeciesQuantity.setText(item.getSpeciesQuantity() != null ? item.getSpeciesQuantity() : "No Species/Quantity");
        holder.tvDate.setText(item.getTimestamp() != null ? item.getTimestamp() : "No Date");

        holder.tvStatus.setText(status != null ? status : "Pending");

        if ("Verified".equals(status)) {
            holder.tvStatus.setBackgroundResource(R.drawable.status_background_verified);
        } else if ("Pending".equals(status)) {
            holder.tvStatus.setBackgroundResource(R.drawable.status_background_pending);
        } else {
            holder.tvStatus.setBackgroundResource(R.drawable.status_background_pending);
        }

        // --- Handle multiple media URLs ---
        List<String> mediaUrls = item.getMediaUrls();
        if (mediaUrls != null && !mediaUrls.isEmpty()) {
            // Load the first media item as the thumbnail
            Glide.with(context)
                    .load(mediaUrls.get(0)) // Load the first URL
                    .placeholder(R.drawable.ic_placeholder_media)
                    .into(holder.ivThumbnail);
        } else {
            holder.ivThumbnail.setImageResource(R.drawable.ic_placeholder_media);
        }
    }

    @Override
    public int getItemCount() {
        return uploadList.size();
    }

    public static class UploadViewHolder extends RecyclerView.ViewHolder {
        ImageView ivThumbnail;
        TextView tvProjectTitle, tvLocation, tvSpeciesQuantity, tvDate, tvStatus;

        public UploadViewHolder(@NonNull View itemView) {
            super(itemView);
            ivThumbnail = itemView.findViewById(R.id.ivThumbnail);
            tvProjectTitle = itemView.findViewById(R.id.tvProjectTitle);
            tvLocation = itemView.findViewById(R.id.tvLocation);
            tvSpeciesQuantity = itemView.findViewById(R.id.tvSpeciesQuantity);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvStatus = itemView.findViewById(R.id.tvStatus);
        }
    }
}