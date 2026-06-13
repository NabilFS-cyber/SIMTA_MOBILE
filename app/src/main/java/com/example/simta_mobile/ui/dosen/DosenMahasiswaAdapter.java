package com.example.simta_mobile.ui.dosen;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.simta_mobile.data.model.Proposal;
import com.example.simta_mobile.databinding.ItemDosenMahasiswaBinding;

import java.util.ArrayList;
import java.util.List;

public class DosenMahasiswaAdapter extends RecyclerView.Adapter<DosenMahasiswaAdapter.ViewHolder> {
    private List<Proposal> proposals = new ArrayList<>();
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Proposal proposal);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setProposals(List<Proposal> proposals) {
        this.proposals = proposals != null ? proposals : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemDosenMahasiswaBinding binding = ItemDosenMahasiswaBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Proposal proposal = proposals.get(position);
        holder.bind(proposal, listener);
    }

    @Override
    public int getItemCount() {
        return proposals.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemDosenMahasiswaBinding binding;

        public ViewHolder(ItemDosenMahasiswaBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Proposal proposal, OnItemClickListener listener) {
            binding.tvJudul.setText(proposal.getJudul());
            String nama = proposal.getNamaMhs() != null ? proposal.getNamaMhs() : "Unknown";
            String nim = proposal.getNimNip() != null ? proposal.getNimNip() : "-";
            binding.tvNamaMhs.setText(nama);
            binding.tvNim.setText("NIM: " + nim);
            
            String kelayakan = "Belum Layak Ujian";
            int badgeColor = 0xFF64748B; // Slate 500

            if ("layak".equalsIgnoreCase(proposal.getStatusSidang())) {
                kelayakan = "Layak Sidang Akhir";
                badgeColor = 0xFF10B981; // Emerald 500
            } else if ("layak".equalsIgnoreCase(proposal.getStatusSemhas())) {
                kelayakan = "Layak Sem. Hasil";
                badgeColor = 0xFF3B82F6; // Blue 500
            } else if ("layak".equalsIgnoreCase(proposal.getStatusSempro())) {
                kelayakan = "Layak Sem. Proposal";
                badgeColor = 0xFF06B6D4; // Cyan 500
            }

            binding.tvStatusKelayakan.setText(kelayakan);
            binding.tvStatusKelayakan.setBackgroundTintList(android.content.res.ColorStateList.valueOf(badgeColor));

            binding.btnDetail.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(proposal);
                }
            });
            
            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(proposal);
                }
            });
        }
    }
}
