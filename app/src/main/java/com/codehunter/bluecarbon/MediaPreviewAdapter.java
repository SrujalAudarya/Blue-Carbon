package com.codehunter.bluecarbon;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class MediaPreviewAdapter extends RecyclerView.Adapter<MediaPreviewAdapter.MediaViewHolder> {

    private List<Uri> mediaUris;
    private Context context;
    private OnMediaInteractionListener listener;

    public interface OnMediaInteractionListener {
        void onMediaClick(Uri uri, boolean isVideo);
        void onRemoveClick(int position);
    }

    public MediaPreviewAdapter(List<Uri> mediaUris, Context context, OnMediaInteractionListener listener) {
        this.mediaUris = mediaUris;
        this.context = context;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MediaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_media_preview, parent, false);
        return new MediaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MediaViewHolder holder, int position) {
        Uri mediaUri = mediaUris.get(position);
        String mimeType = context.getContentResolver().getType(mediaUri);
        boolean isVideo = mimeType != null && mimeType.startsWith("video");

        Glide.with(context)
                .load(mediaUri)
                .centerCrop()
                .placeholder(isVideo ? R.drawable.ic_play_circle_outline : R.drawable.ic_placeholder_media) // Placeholder for video/image
                .into(holder.ivMediaThumbnail);

        holder.ivPlayIcon.setVisibility(isVideo ? View.VISIBLE : View.GONE);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onMediaClick(mediaUri, isVideo);
            }
        });

        holder.ivRemoveMedia.setOnClickListener(v -> {
            if (listener != null) {
                listener.onRemoveClick(position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return mediaUris.size();
    }

    public static class MediaViewHolder extends RecyclerView.ViewHolder {
        ImageView ivMediaThumbnail, ivPlayIcon, ivRemoveMedia;

        public MediaViewHolder(@NonNull View itemView) {
            super(itemView);
            ivMediaThumbnail = itemView.findViewById(R.id.ivMediaThumbnail);
            ivPlayIcon = itemView.findViewById(R.id.ivPlayIcon);
            ivRemoveMedia = itemView.findViewById(R.id.ivRemoveMedia);
        }
    }
}