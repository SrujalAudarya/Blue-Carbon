package com.codehunter.bluecarbon;

import android.content.Context;
import android.graphics.Bitmap;
import android.media.ThumbnailUtils;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;
import android.util.Size;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.io.IOException;
import java.util.ArrayList;

public class MediaAdapter extends RecyclerView.Adapter<MediaAdapter.ViewHolder> {

    private final ArrayList<Uri> mediaList;
    private final ArrayList<Boolean> isVideoList;
    private final Context context;

    public MediaAdapter(ArrayList<Uri> mediaList, ArrayList<Boolean> isVideoList, Context context) {
        this.mediaList = mediaList;
        this.isVideoList = isVideoList;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ImageView imageView = new ImageView(context);
        int size = 200; // Adjust thumbnail size
        imageView.setLayoutParams(new ViewGroup.LayoutParams(size, size));
        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        imageView.setPadding(8, 8, 8, 8);
        return new ViewHolder(imageView);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Uri uri = mediaList.get(position);
        boolean isVideo = isVideoList.get(position);

        if (isVideo) {
            Bitmap thumb = null;

            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    // Modern method for Android 10+
                    thumb = context.getContentResolver().loadThumbnail(uri, new Size(200, 200), null);
                } else {
                    // Older method for pre-Android 10
                    thumb = ThumbnailUtils.createVideoThumbnail(
                            uri.getPath(), MediaStore.Images.Thumbnails.MINI_KIND);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }

            if (thumb != null) {
                holder.imageView.setImageBitmap(thumb);
            } else {
                holder.imageView.setImageResource(R.drawable.ic_gallary); // fallback
            }

        } else {
            // For images
            holder.imageView.setImageURI(uri);
        }
    }

    @Override
    public int getItemCount() {
        return mediaList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = (ImageView) itemView;
        }
    }
}
