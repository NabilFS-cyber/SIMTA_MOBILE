package com.example.simta_mobile.ui.dosen;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.simta_mobile.data.model.Proposal;
import com.example.simta_mobile.databinding.ItemProposalDosenBinding;

import java.util.ArrayList;
import java.util.List;

public class DosenProposalAdapter extends RecyclerView.Adapter<DosenProposalAdapter.ViewHolder> {
    private List<Proposal> proposals = new ArrayList<>();
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Proposal proposal, String action);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    private boolean showLihatButton = true;

    public void setShowLihatButton(boolean show) {
        this.showLihatButton = show;
        notifyDataSetChanged();
    }

    public void setProposals(List<Proposal> proposals) {
        this.proposals = proposals != null ? proposals : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemProposalDosenBinding binding = ItemProposalDosenBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Proposal proposal = proposals.get(position);
        holder.bind(proposal, listener, showLihatButton);
    }

    @Override
    public int getItemCount() {
        return proposals.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemProposalDosenBinding binding;

        public ViewHolder(ItemProposalDosenBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Proposal proposal, OnItemClickListener listener, boolean showLihatButton) {
            binding.tvJudul.setText(proposal.getJudul());
            String nama = proposal.getNamaMhs() != null ? proposal.getNamaMhs() : "Unknown";
            String nim = proposal.getNimNip() != null ? proposal.getNimNip() : "-";
            binding.tvNamaMhs.setText(nama);
            if (binding.tvNim != null) binding.tvNim.setText("NIM: " + nim);
            String status = proposal.getStatus();
            
            if (binding.llAksiMenunggu != null && binding.llAksiReviewed != null) {
                if ("verified_koordinator".equalsIgnoreCase(status) || "pending".equalsIgnoreCase(status)) {
                    binding.tvStatus.setText("Menunggu Keputusan Anda");
                    binding.tvStatus.setTextColor(binding.getRoot().getContext().getResources().getColor(android.R.color.holo_orange_dark));
                    binding.tvStatus.setBackgroundResource(com.example.simta_mobile.R.drawable.badge_warning);
                    
                    binding.llAksiMenunggu.setVisibility(android.view.View.VISIBLE);
                    binding.llAksiReviewed.setVisibility(android.view.View.GONE);
                    
                    binding.btnSetujui.setOnClickListener(v -> {
                        if (listener != null) listener.onItemClick(proposal, "approve");
                    });
                    binding.btnTolak.setOnClickListener(v -> {
                        if (listener != null) listener.onItemClick(proposal, "reject");
                    });
                } else if ("rejected".equalsIgnoreCase(status)) {
                    binding.tvStatus.setText("Ditolak / Revisi");
                    binding.tvStatus.setTextColor(binding.getRoot().getContext().getResources().getColor(android.R.color.holo_red_dark));
                    binding.tvStatus.setBackgroundResource(com.example.simta_mobile.R.drawable.badge_danger);
                    
                    binding.llAksiMenunggu.setVisibility(android.view.View.GONE);
                    binding.llAksiReviewed.setVisibility(android.view.View.VISIBLE);
                    android.widget.TextView tvReviewed = binding.getRoot().findViewById(com.example.simta_mobile.R.id.tvReviewedText);
                    if (tvReviewed != null) tvReviewed.setText("Ditolak");
                } else {
                    binding.tvStatus.setText("Telah Direview");
                    binding.tvStatus.setTextColor(binding.getRoot().getContext().getResources().getColor(com.example.simta_mobile.R.color.emerald_700));
                    binding.tvStatus.setBackgroundResource(com.example.simta_mobile.R.drawable.badge_success);
                    
                    binding.llAksiMenunggu.setVisibility(android.view.View.GONE);
                    binding.llAksiReviewed.setVisibility(android.view.View.VISIBLE);
                    android.widget.TextView tvReviewed = binding.getRoot().findViewById(com.example.simta_mobile.R.id.tvReviewedText);
                    if (tvReviewed != null) tvReviewed.setText("Telah Direview");
                }
            }

            android.view.View.OnClickListener downloadListener = v -> {
                String filePath = proposal.getFilePath();
                if (filePath != null && !filePath.isEmpty()) {
                    String baseUrl = com.example.simta_mobile.network.RetrofitClient.BASE_URL.replace("api/", "");
                    String cleanPath = filePath.startsWith("/") ? filePath.substring(1) : filePath;
                    cleanPath = cleanPath.replace("\\", "/");
                    String fullUrl = filePath.startsWith("http") ? filePath : baseUrl + cleanPath;
                    android.content.Context context = v.getContext();
                    android.widget.Toast.makeText(context, "Membuka berkas...", android.widget.Toast.LENGTH_SHORT).show();
                    
                    java.util.concurrent.Executors.newSingleThreadExecutor().execute(() -> {
                        try {
                            java.net.URL url = new java.net.URL(fullUrl);
                            java.net.HttpURLConnection connection = (java.net.HttpURLConnection) url.openConnection();
                            connection.connect();
                            
                            if (connection.getResponseCode() != java.net.HttpURLConnection.HTTP_OK) {
                                throw new Exception("HTTP error code: " + connection.getResponseCode());
                            }
                            
                            java.io.File file = new java.io.File(context.getCacheDir(), "Proposal_" + proposal.getId() + ".pdf");
                            java.io.InputStream input = new java.io.BufferedInputStream(connection.getInputStream());
                            java.io.OutputStream output = new java.io.FileOutputStream(file);
                            
                            byte data[] = new byte[1024];
                            int count;
                            while ((count = input.read(data)) != -1) {
                                output.write(data, 0, count);
                            }
                            output.flush();
                            output.close();
                            input.close();
                            
                            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                                try {
                                    android.net.Uri uri = androidx.core.content.FileProvider.getUriForFile(context, context.getPackageName() + ".fileprovider", file);
                                    android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_VIEW);
                                    intent.setDataAndType(uri, "application/pdf");
                                    intent.addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION);
                                    context.startActivity(intent);
                                } catch (Exception e) {
                                    android.widget.Toast.makeText(context, "Gagal membuka PDF", android.widget.Toast.LENGTH_SHORT).show();
                                }
                            });
                        } catch (Exception e) {
                            String errMsg = e.getMessage();
                            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                                android.widget.Toast.makeText(context, "Gagal mengunduh: " + errMsg, android.widget.Toast.LENGTH_LONG).show();
                            });
                        }
                    });
                } else {
                    android.widget.Toast.makeText(v.getContext(), "Berkas proposal tidak tersedia", android.widget.Toast.LENGTH_SHORT).show();
                }
            };

            if (showLihatButton) {
                if (binding.btnLihatDoc != null) {
                    binding.btnLihatDoc.setVisibility(android.view.View.VISIBLE);
                    binding.btnLihatDoc.setOnClickListener(downloadListener);
                }
            } else {
                if (binding.btnLihatDoc != null) {
                    binding.btnLihatDoc.setVisibility(android.view.View.GONE);
                }
            }

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(proposal, "default");
                }
            });
        }
    }
}

