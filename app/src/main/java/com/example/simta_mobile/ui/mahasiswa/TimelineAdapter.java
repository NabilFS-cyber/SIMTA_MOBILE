package com.example.simta_mobile.ui.mahasiswa;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.simta_mobile.R;

import java.util.ArrayList;
import java.util.List;

public class TimelineAdapter extends RecyclerView.Adapter<TimelineAdapter.ViewHolder> {
    private List<TimelineItem> items = new ArrayList<>();

    public void setItems(List<TimelineItem> items) {
        this.items = items;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_timeline, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TimelineItem item = items.get(position);
        holder.tvTitle.setText(item.title);
        holder.tvDescription.setText(item.description);

        if (position == 0) {
            holder.vTopLine.setVisibility(View.INVISIBLE);
        } else {
            holder.vTopLine.setVisibility(View.VISIBLE);
        }

        if (position == items.size() - 1) {
            holder.vBottomLine.setVisibility(View.INVISIBLE);
        } else {
            holder.vBottomLine.setVisibility(View.VISIBLE);
        }

        switch (item.status) {
            case "completed":
                holder.ivNode.setColorFilter(ContextCompat.getColor(holder.itemView.getContext(), R.color.emerald_600));
                holder.vTopLine.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.emerald_600));
                holder.vBottomLine.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.emerald_600));
                holder.tvBadge.setText("Selesai");
                holder.tvBadge.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.emerald_700));
                holder.tvBadge.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(holder.itemView.getContext(), R.color.emerald_100)));
                break;
            case "active":
                holder.ivNode.setColorFilter(ContextCompat.getColor(holder.itemView.getContext(), R.color.warning));
                holder.vTopLine.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.emerald_600));
                holder.vBottomLine.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.gray_200));
                holder.tvBadge.setText("Dalam Proses");
                holder.tvBadge.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.warning));
                holder.tvBadge.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FEF3C7"))); // amber 100
                break;
            case "pending":
                holder.ivNode.setColorFilter(ContextCompat.getColor(holder.itemView.getContext(), R.color.gray_500));
                holder.vTopLine.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.gray_200));
                holder.vBottomLine.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.gray_200));
                holder.tvBadge.setText("Belum Mulai");
                holder.tvBadge.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.gray_500));
                holder.tvBadge.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(holder.itemView.getContext(), R.color.gray_200)));
                break;
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        View vTopLine, vBottomLine;
        ImageView ivNode;
        TextView tvTitle, tvDescription, tvBadge;

        ViewHolder(View itemView) {
            super(itemView);
            vTopLine = itemView.findViewById(R.id.vTopLine);
            vBottomLine = itemView.findViewById(R.id.vBottomLine);
            ivNode = itemView.findViewById(R.id.ivNode);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvBadge = itemView.findViewById(R.id.tvBadge);
        }
    }
}

