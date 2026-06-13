package com.example.simta_mobile.ui.schedule;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.simta_mobile.data.model.Schedule;
import com.example.simta_mobile.databinding.ItemScheduleBinding;

import java.util.ArrayList;
import java.util.List;

public class ScheduleAdapter extends RecyclerView.Adapter<ScheduleAdapter.ScheduleViewHolder> {

    private List<Schedule> schedules = new ArrayList<>();
    private java.util.Map<String, com.example.simta_mobile.data.model.Grade> gradeMap = new java.util.HashMap<>();

    public void setSchedules(List<Schedule> schedules, java.util.Map<String, com.example.simta_mobile.data.model.Grade> grades) {
        this.schedules = schedules != null ? schedules : new ArrayList<>();
        this.gradeMap = grades != null ? grades : new java.util.HashMap<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ScheduleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemScheduleBinding binding = ItemScheduleBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ScheduleViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ScheduleViewHolder holder, int position) {
        Schedule schedule = schedules.get(position);
        holder.bind(schedule, gradeMap);
    }

    @Override
    public int getItemCount() {
        return schedules.size();
    }

    static class ScheduleViewHolder extends RecyclerView.ViewHolder {
        private final ItemScheduleBinding binding;

        public ScheduleViewHolder(ItemScheduleBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Schedule schedule, java.util.Map<String, com.example.simta_mobile.data.model.Grade> gradeMap) {
            String jenis = schedule.getJenisSidang();
            if (jenis != null) {
                jenis = jenis.replace("_", " ").toUpperCase();
            }
            if (schedule.getProposal() != null) {
                jenis = schedule.getProposal().getNamaMhs() + " - " + jenis;
            }
            binding.tvJenisSidang.setText(jenis);
            
            String wkt = schedule.getWaktu();
            if(wkt != null && wkt.length() >= 5) {
                wkt = wkt.substring(0, 5);
            }
            binding.tvTanggalWaktu.setText("Waktu: " + schedule.getTanggal() + " " + wkt);
            binding.tvRuang.setText("Ruang/Link: " + schedule.getRuang());

        }
    }
}

