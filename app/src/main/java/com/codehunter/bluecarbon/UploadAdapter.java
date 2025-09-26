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

public class UploadAdapter extends RecyclerView.Adapter<UploadAdapter.VH> {

    private final List<UploadItem> list;
    private final Context ctx;

    public UploadAdapter(List<UploadItem> list, Context ctx) {
        this.list = list;
        this.ctx = ctx;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_upload, parent, false);
        return new VH(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        UploadItem it = list.get(position);

        // ✅ use getters
        holder.tvMeta.setText(
                String.format("Lat: %.5f, Lng: %.5f",
                        it.getLatitude(), it.getLongitude())
        );
        holder.tvTime.setText(it.getTime());

        // ✅ load thumbnail
        Glide.with(ctx)
                .load(it.getUrl())
                .centerCrop()
                .into(holder.ivThumb);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView ivThumb;
        TextView tvMeta, tvTime;

        VH(View v) {
            super(v);
            ivThumb = v.findViewById(R.id.ivThumb);
            tvMeta = v.findViewById(R.id.tvMeta);
            tvTime = v.findViewById(R.id.tvTime);
        }
    }
}
