package com.example.simta_mobile.ui.dosen;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.simta_mobile.data.model.GuidanceLog;
import com.example.simta_mobile.databinding.ItemGuidanceDosenBinding;

import java.util.ArrayList;
import java.util.List;

public class DosenGuidanceAdapter extends RecyclerView.Adapter<DosenGuidanceAdapter.ViewHolder> {
    private List<GuidanceLog> logs = new ArrayList<>();
    private OnGuidanceAction listener;

    public interface OnGuidanceAction {
        void onAction(int logId, String status);
    }

    public DosenGuidanceAdapter(OnGuidanceAction listener) {
        this.listener = listener;
    }

    public void setLogs(List<GuidanceLog> logs) {
        this.logs = logs != null ? logs : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemGuidanceDosenBinding binding = ItemGuidanceDosenBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(logs.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return logs.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemGuidanceDosenBinding binding;

        public ViewHolder(ItemGuidanceDosenBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(GuidanceLog log, OnGuidanceAction listener) {
            binding.tvTanggal.setText(log.getTanggal() != null ? log.getTanggal().substring(0, 10) : "");
            binding.tvCatatan.setText(log.getCatatan());
            
            String status = log.getStatusValidasi();
            String revisi = log.getStatusRevisi();
            
            if (status != null) {
                if (status.equalsIgnoreCase("divalidasi") && revisi != null) {
                    binding.tvStatus.setText(revisi.toUpperCase());
                    binding.btnValidasi.setVisibility(View.GONE);
                    if (revisi.equalsIgnoreCase("acc")) {
                        binding.tvStatus.setBackgroundResource(com.example.simta_mobile.R.drawable.badge_success);
                        binding.tvStatus.setTextColor(binding.getRoot().getContext().getResources().getColor(com.example.simta_mobile.R.color.emerald_700));
                    } else {
                        binding.tvStatus.setBackgroundResource(com.example.simta_mobile.R.drawable.badge_danger);
                        binding.tvStatus.setTextColor(binding.getRoot().getContext().getResources().getColor(android.R.color.holo_red_dark));
                    }
                } else {
                    binding.tvStatus.setText("Menunggu");
                    binding.tvStatus.setBackgroundResource(com.example.simta_mobile.R.drawable.badge_warning);
                    binding.tvStatus.setTextColor(binding.getRoot().getContext().getResources().getColor(android.R.color.holo_orange_dark));
                    binding.btnValidasi.setVisibility(View.VISIBLE);
                    binding.btnValidasi.setOnClickListener(v -> listener.onAction(log.getId(), "validasi"));
                }
            } else {
                binding.tvStatus.setText("-");
                binding.btnValidasi.setVisibility(View.GONE);
            }

            if (log.getFileLampiran() != null && !log.getFileLampiran().isEmpty()) {
                binding.btnLihatFile.setVisibility(android.view.View.VISIBLE);
                binding.btnLihatFile.setOnClickListener(v -> {
                    String url = log.getFileLampiran();
                    if (!url.startsWith("http")) {
                        url = com.example.simta_mobile.network.RetrofitClient.SUPABASE_URL + "storage/v1/object/public/dokumen_simta/" + url;
                    }
                    android.content.Context context = v.getContext();
                    android.widget.Toast.makeText(context, "Membuka lampiran...", android.widget.Toast.LENGTH_SHORT).show();
                    
                    String finalUrl = url;
                    java.util.concurrent.Executors.newSingleThreadExecutor().execute(() -> {
                        try {
                            java.net.URL fileUrl = new java.net.URL(finalUrl);
                            java.net.HttpURLConnection connection = (java.net.HttpURLConnection) fileUrl.openConnection();
                            connection.connect();
                            
                            if (connection.getResponseCode() != java.net.HttpURLConnection.HTTP_OK) {
                                throw new Exception("HTTP error code: " + connection.getResponseCode());
                            }
                            
                            java.io.File file = new java.io.File(context.getCacheDir(), "Lampiran_" + log.getId() + ".pdf");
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
                });
            } else {
                binding.btnLihatFile.setVisibility(android.view.View.GONE);
            }
        }
    }
}

