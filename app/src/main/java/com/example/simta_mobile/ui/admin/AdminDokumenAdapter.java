package com.example.simta_mobile.ui.admin;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.simta_mobile.data.model.Document;
import com.example.simta_mobile.databinding.ItemAdminDokumenBinding;

import java.util.ArrayList;
import java.util.List;

public class AdminDokumenAdapter extends RecyclerView.Adapter<AdminDokumenAdapter.ViewHolder> {
    private List<Document> documentList = new ArrayList<>();
    private DocumentActionCallback listener;

    public interface DocumentActionCallback {
        void onApprove(Document document);
        void onReject(Document document);
    }

    public void setActionCallback(DocumentActionCallback listener) {
        this.listener = listener;
    }

    public void setDocuments(List<Document> documents) {
        this.documentList = documents;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemAdminDokumenBinding binding = ItemAdminDokumenBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Document document = documentList.get(position);
        holder.bind(document);
    }

    @Override
    public int getItemCount() {
        return documentList.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemAdminDokumenBinding binding;

        ViewHolder(ItemAdminDokumenBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Document document) {
            binding.tvJudulDokumen.setText(document.getJudul() != null ? document.getJudul() : "Tanpa Judul");
            binding.tvMahasiswa.setText(document.getMahasiswa() != null ? document.getMahasiswa() : "-");
            
            String status = document.getStatus() != null ? document.getStatus() : "pending";
            
            if ("verified".equals(status) || "ACC".equalsIgnoreCase(status) || "terverifikasi".equals(status)) {
                binding.tvStatus.setText("ACC");
                binding.tvStatus.setBackgroundResource(com.example.simta_mobile.R.drawable.badge_success);
                binding.tvStatus.setTextColor(binding.getRoot().getContext().getResources().getColor(com.example.simta_mobile.R.color.emerald_700));
                binding.btnSetuju.setVisibility(android.view.View.GONE);
                binding.btnTolak.setVisibility(android.view.View.GONE);
            } else if ("rejected".equals(status) || "ditolak".equals(status) || "revisi".equals(status)) {
                binding.tvStatus.setText("TOLAK");
                binding.tvStatus.setBackgroundResource(com.example.simta_mobile.R.drawable.badge_danger);
                binding.tvStatus.setTextColor(binding.getRoot().getContext().getResources().getColor(com.example.simta_mobile.R.color.danger));
                binding.btnSetuju.setVisibility(android.view.View.GONE);
                binding.btnTolak.setVisibility(android.view.View.GONE);
            } else {
                binding.tvStatus.setText("MENUNGGU");
                binding.tvStatus.setBackgroundResource(com.example.simta_mobile.R.drawable.badge_warning);
                binding.tvStatus.setTextColor(android.graphics.Color.parseColor("#B45309")); // dark orange
                binding.btnSetuju.setVisibility(android.view.View.VISIBLE);
                binding.btnTolak.setVisibility(android.view.View.VISIBLE);
            }

            binding.btnTolak.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onReject(document);
                }
            });

            binding.btnSetuju.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onApprove(document);
                }
            });
            
            android.view.View.OnClickListener downloadListener = v -> {
                if (document.getFilePath() != null && !document.getFilePath().isEmpty()) {
                    String url = document.getFilePath();
                    
                    com.example.simta_mobile.utils.SharedPrefsManager prefs = new com.example.simta_mobile.utils.SharedPrefsManager(v.getContext());
                    android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url));
                    android.os.Bundle bundle = new android.os.Bundle();
                    bundle.putString("Authorization", "Bearer " + prefs.getToken());
                    intent.putExtra(android.provider.Browser.EXTRA_HEADERS, bundle);
                    v.getContext().startActivity(intent);
                } else {
                    android.widget.Toast.makeText(v.getContext(), "File tidak tersedia", android.widget.Toast.LENGTH_SHORT).show();
                }
            };
            
            binding.btnPreview.setOnClickListener(downloadListener);

            // The root card doesn't need to do anything anymore since buttons are explicit
        }
    }
}
