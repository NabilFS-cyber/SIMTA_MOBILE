package com.example.simta_mobile.ui.document;

import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.simta_mobile.R;
import com.example.simta_mobile.data.model.Document;
import java.util.List;

public class DocumentHistoryAdapter extends RecyclerView.Adapter<DocumentHistoryAdapter.ViewHolder> {
    private List<Document> documents;

    public DocumentHistoryAdapter(List<Document> documents) {
        this.documents = documents;
    }

    public void updateData(List<Document> documents) {
        this.documents = documents;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_document_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Document doc = documents.get(position);
        
        String rawDate = doc.getTanggalUpload();
        String formattedDate = rawDate;
        if (rawDate != null && rawDate.contains("T")) {
            try {
                java.text.SimpleDateFormat inFormat = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
                java.text.SimpleDateFormat outFormat = new java.text.SimpleDateFormat("dd MMM yyyy, HH:mm");
                java.util.Date date = inFormat.parse(rawDate.substring(0, 19));
                formattedDate = outFormat.format(date);
            } catch (Exception e) {}
        }
        holder.tvDate.setText(formattedDate != null ? formattedDate : "-");
        
        String type = doc.getJenisDokumen() != null ? doc.getJenisDokumen() : "skripsi_final";
        int versi = doc.getVersi() > 0 ? doc.getVersi() : 1;
        holder.tvType.setText(type + " (Versi " + versi + ")");

        String status = doc.getStatus();
        if (status == null) status = "pending";

        switch (status) {
            case "verified":
            case "disetujui":
            case "acc":
                holder.tvStatus.setText("Disetujui");
                holder.tvStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.emerald_700));
                holder.tvStatus.setBackgroundResource(R.drawable.badge_success);
                break;
            case "rejected":
            case "ditolak":
            case "revisi":
                holder.tvStatus.setText("Ditolak/Revisi");
                holder.tvStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.danger));
                holder.tvStatus.setBackgroundResource(R.drawable.badge_danger);
                break;
            default:
                holder.tvStatus.setText("Menunggu");
                holder.tvStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.warning));
                holder.tvStatus.setBackgroundResource(R.drawable.badge_warning);
                break;
        }

        if (("rejected".equals(status) || "ditolak".equals(status) || "revisi".equals(status)) && doc.getCatatanDosen() != null && !doc.getCatatanDosen().isEmpty()) {
            holder.tvCatatan.setVisibility(View.VISIBLE);
            holder.tvCatatan.setText("Alasan: " + doc.getCatatanDosen());
        } else {
            holder.tvCatatan.setVisibility(View.GONE);
        }

        holder.ivDownload.setOnClickListener(v -> {
            if (doc.getFilePath() != null && !doc.getFilePath().isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setData(Uri.parse(doc.getFilePath()));
                holder.itemView.getContext().startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return documents != null ? documents.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvType, tvStatus, tvCatatan;
        ImageView ivDownload;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvType = itemView.findViewById(R.id.tvType);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvCatatan = itemView.findViewById(R.id.tvCatatan);
            ivDownload = itemView.findViewById(R.id.ivDownload);
        }
    }
}
