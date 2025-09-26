package com.codehunter.bluecarbon;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.List;

public class UploadAdapter extends RecyclerView.Adapter<UploadAdapter.VH> {
    List<UploadItem> list;
    Context ctx;
    public UploadAdapter(List<UploadItem> list, Context ctx) { this.list = list; this.ctx = ctx; }
    @Override public VH onCreateViewHolder(ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_upload, parent, false));
    }
    @Override public void onBindViewHolder(VH holder, int position) {
        UploadItem it = list.get(position);
        holder.tvMeta.setText(String.format("Lat: %.5f, Lng: %.5f", it.lat, it.lng));
        holder.tvTime.setText(it.time);
        Glide.with(ctx).load(it.url).centerCrop().into(holder.ivThumb);
    }
    @Override public int getItemCount() { return list.size(); }
    static class VH extends RecyclerView.ViewHolder {
        ImageView ivThumb; TextView tvMeta, tvTime;
        VH(View v) { super(v); ivThumb = v.findViewById(R.id.ivThumb); tvMeta = v.findViewById(R.id.tvMeta); tvTime = v.findViewById(R.id.tvTime); }
    }
}

