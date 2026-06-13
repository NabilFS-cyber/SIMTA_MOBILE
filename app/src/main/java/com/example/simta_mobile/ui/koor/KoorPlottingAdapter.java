package com.example.simta_mobile.ui.koor;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.simta_mobile.data.model.Dosen;
import com.example.simta_mobile.data.model.Proposal;
import com.example.simta_mobile.databinding.ItemPlottingKoorBinding;

import java.util.ArrayList;
import java.util.List;

public class KoorPlottingAdapter extends RecyclerView.Adapter<KoorPlottingAdapter.ViewHolder> {
    private List<Proposal> proposals = new ArrayList<>();
    private List<Dosen> dosenList = new ArrayList<>();
    private OnPlottingListener listener;

    public interface OnPlottingListener {
        void onSimpanClick(Proposal proposal, Dosen selectedDosen);
    }

    public void setOnPlottingListener(OnPlottingListener listener) {
        this.listener = listener;
    }

    public void setData(List<Proposal> proposals, List<Dosen> dosenList) {
        this.proposals = proposals != null ? proposals : new ArrayList<>();
        this.dosenList = dosenList != null ? dosenList : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPlottingKoorBinding binding = ItemPlottingKoorBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(proposals.get(position), dosenList, listener);
    }

    @Override
    public int getItemCount() {
        return proposals.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemPlottingKoorBinding binding;

        public ViewHolder(ItemPlottingKoorBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Proposal proposal, List<Dosen> dosenList, OnPlottingListener listener) {
            binding.tvJudul.setText(proposal.getJudul());
            String nama = proposal.getNamaMhs() != null ? proposal.getNamaMhs() : "Unknown";
            String nim = proposal.getNimNip() != null ? proposal.getNimNip() : "-";
            binding.tvNamaMhs.setText(nama);
            if (binding.tvNim != null) binding.tvNim.setText("NIM: " + nim);

            // Move isLocked calculation here
            boolean hasDosen = proposal.getNamaDosen() != null && !proposal.getNamaDosen().trim().isEmpty() && !proposal.getNamaDosen().equals("Belum ditentukan");
            com.example.simta_mobile.utils.SharedPrefsManager prefsManager = new com.example.simta_mobile.utils.SharedPrefsManager(binding.getRoot().getContext());
            boolean isLocked = hasDosen && (
                (proposal.getStatus() != null && !proposal.getStatus().equals("verified_koordinator") && !proposal.getStatus().equals("rejected")) ||
                (prefsManager.isProposalPlotted(proposal.getId()) && proposal.getStatus() != null && !proposal.getStatus().equals("rejected"))
            );

            if (binding.tvUsulan != null) {
                if (!isLocked && proposal.getDeskripsi() != null && proposal.getDeskripsi().startsWith("📌 Usulan Dosen Pembimbing: ")) {
                    int endIdx = proposal.getDeskripsi().indexOf("\n\n");
                    if (endIdx != -1) {
                        String usulan = proposal.getDeskripsi().substring(0, endIdx);
                        binding.tvUsulan.setText(usulan);
                        binding.tvUsulan.setVisibility(android.view.View.VISIBLE);
                    } else {
                        binding.tvUsulan.setVisibility(android.view.View.GONE);
                    }
                } else {
                    binding.tvUsulan.setVisibility(android.view.View.GONE);
                }
            }

            // Inisialisasi Spinner
            if (binding.spinnerDosen != null && dosenList != null && !dosenList.isEmpty()) {
                ArrayAdapter<Dosen> adapter = new ArrayAdapter<>(
                        binding.getRoot().getContext(),
                        android.R.layout.simple_spinner_item,
                        dosenList
                );
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                binding.spinnerDosen.setAdapter(adapter);
                
                // Pilih Dosen yang ditugaskan jika ada
                if (proposal.getNamaDosen() != null) {
                    for (int i = 0; i < dosenList.size(); i++) {
                        if (dosenList.get(i).getName() != null && dosenList.get(i).getName().equals(proposal.getNamaDosen())) {
                            binding.spinnerDosen.setSelection(i);
                            break;
                        }
                    }
                }
            }

            if (binding.btnSimpan != null) {
                
                if (isLocked) {
                    binding.btnSimpan.setText("Dosen Diplot");
                    binding.btnSimpan.setEnabled(false);
                    binding.btnSimpan.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#D1FAE5")));
                    binding.btnSimpan.setTextColor(android.graphics.Color.parseColor("#059669"));
                    binding.btnSimpan.setIconTint(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#059669")));
                    if (binding.spinnerDosen != null) {
                        binding.spinnerDosen.setEnabled(false);
                    }
                } else {
                    binding.btnSimpan.setText("Simpan");
                    binding.btnSimpan.setEnabled(true);
                    binding.btnSimpan.setBackgroundTintList(android.content.res.ColorStateList.valueOf(binding.getRoot().getContext().getResources().getColor(com.example.simta_mobile.R.color.emerald_600)));
                    binding.btnSimpan.setTextColor(android.graphics.Color.WHITE);
                    binding.btnSimpan.setIconTint(android.content.res.ColorStateList.valueOf(android.graphics.Color.WHITE));
                    if (binding.spinnerDosen != null) {
                        binding.spinnerDosen.setEnabled(true);
                    }
                }

                binding.btnSimpan.setOnClickListener(v -> {
                    if (listener != null) {
                        Dosen selected = (Dosen) binding.spinnerDosen.getSelectedItem();
                        if (selected != null) {
                            binding.btnSimpan.setText("Menyimpan...");
                            binding.btnSimpan.setEnabled(false);
                            listener.onSimpanClick(proposal, selected);
                        } else {
                            Toast.makeText(v.getContext(), "Pilih dosen terlebih dahulu", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
            }
        }
    }
}


