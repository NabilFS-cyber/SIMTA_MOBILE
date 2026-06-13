package com.example.simta_mobile.ui.admin;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.simta_mobile.data.model.DocumentListResponse;
import com.example.simta_mobile.databinding.ActivityAdminMonitoringDokumenBinding;
import com.example.simta_mobile.network.ApiService;
import com.example.simta_mobile.network.RetrofitClient;
import com.example.simta_mobile.utils.SharedPrefsManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminMonitoringDokumenActivity extends AppCompatActivity {
    private ActivityAdminMonitoringDokumenBinding binding;
    private AdminDokumenAdapter adapter;
    private SharedPrefsManager prefsManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAdminMonitoringDokumenBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        prefsManager = new SharedPrefsManager(this);
        adapter = new AdminDokumenAdapter();
        binding.rvDokumen.setAdapter(adapter);

        adapter.setActionCallback(new AdminDokumenAdapter.DocumentActionCallback() {
            @Override
            public void onApprove(com.example.simta_mobile.data.model.Document document) {
                new androidx.appcompat.app.AlertDialog.Builder(AdminMonitoringDokumenActivity.this)
                    .setTitle("Verifikasi Dokumen")
                    .setMessage("Apakah Anda yakin ingin menyetujui dokumen ini?")
                    .setPositiveButton("Setuju", (dialog, which) -> verifyDocument(document.getId(), "acc", document.getProposalId(), null))
                    .setNegativeButton("Batal", null)
                    .show();
            }

            @Override
            public void onReject(com.example.simta_mobile.data.model.Document document) {
                android.widget.EditText input = new android.widget.EditText(AdminMonitoringDokumenActivity.this);
                input.setHint("Alasan penolakan/revisi (wajib diisi)");
                
                android.widget.LinearLayout layout = new android.widget.LinearLayout(AdminMonitoringDokumenActivity.this);
                layout.setOrientation(android.widget.LinearLayout.VERTICAL);
                layout.setPadding(60, 20, 60, 0);
                layout.addView(input);

                new androidx.appcompat.app.AlertDialog.Builder(AdminMonitoringDokumenActivity.this)
                    .setTitle("Tolak Dokumen")
                    .setMessage("Apakah Anda yakin ingin menolak dokumen ini? Berikan alasan agar mahasiswa dapat memperbaikinya:")
                    .setView(layout)
                    .setPositiveButton("Tolak", (dialog, which) -> {
                        String catatan = input.getText().toString().trim();
                        if (catatan.isEmpty()) {
                            Toast.makeText(AdminMonitoringDokumenActivity.this, "Alasan penolakan tidak boleh kosong", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        verifyDocument(document.getId(), "revisi", document.getProposalId(), catatan);
                    })
                    .setNegativeButton("Batal", null)
                    .show();
            }
        });
    }

    private void verifyDocument(int documentId, String status, int proposalId, String catatan) {
        binding.progressBar.setVisibility(View.VISIBLE);
        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);

        apiService.verifyDocument("Bearer " + prefsManager.getToken(), "eq." + documentId, new com.example.simta_mobile.data.model.VerifyDocumentRequest(status, catatan))
            .enqueue(new Callback<com.example.simta_mobile.data.model.BaseResponse>() {
                @Override
                public void onResponse(Call<com.example.simta_mobile.data.model.BaseResponse> call, Response<com.example.simta_mobile.data.model.BaseResponse> response) {
                    if (response.isSuccessful()) {
                        if ("acc".equals(status) && proposalId != -1) {
                            apiService.updateProposalStatus("Bearer " + prefsManager.getToken(), "eq." + proposalId, new com.example.simta_mobile.data.model.UpdateStatusRequest("completed"))
                                .enqueue(new Callback<com.example.simta_mobile.data.model.BaseResponse>() {
                                    @Override
                                    public void onResponse(Call<com.example.simta_mobile.data.model.BaseResponse> call, Response<com.example.simta_mobile.data.model.BaseResponse> response) {
                                        finishSuccess(status);
                                    }
                                    @Override
                                    public void onFailure(Call<com.example.simta_mobile.data.model.BaseResponse> call, Throwable t) {
                                        finishSuccess(status); 
                                    }
                                });
                        } else {
                            finishSuccess(status);
                        }
                    } else {
                        binding.progressBar.setVisibility(View.GONE);
                        String errMsg = "Gagal HTTP " + response.code();
                        try {
                            if (response.errorBody() != null) errMsg += ": " + response.errorBody().string();
                        } catch (Exception e) {}
                        Toast.makeText(AdminMonitoringDokumenActivity.this, errMsg, Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onFailure(Call<com.example.simta_mobile.data.model.BaseResponse> call, Throwable t) {
                    binding.progressBar.setVisibility(View.GONE);
                    Toast.makeText(AdminMonitoringDokumenActivity.this, "Kesalahan jaringan: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
    }

    private void finishSuccess(String status) {
        binding.progressBar.setVisibility(View.GONE);
        Toast.makeText(this, "Dokumen berhasil " + status, Toast.LENGTH_SHORT).show();
        loadDocuments();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDocuments();
    }

    private void loadDocuments() {
        binding.progressBar.setVisibility(View.VISIBLE);
        String token = prefsManager.getToken();
        
        if (token == null) return;

        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        apiService.getAllDocuments("Bearer " + token).enqueue(new Callback<DocumentListResponse>() {
            @Override
            public void onResponse(Call<DocumentListResponse> call, Response<DocumentListResponse> response) {
                binding.progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    adapter.setDocuments(response.body().getData());
                    binding.tvEmpty.setVisibility(response.body().getData().isEmpty() ? View.VISIBLE : View.GONE);
                } else {
                    Toast.makeText(AdminMonitoringDokumenActivity.this, "Gagal memuat daftar dokumen", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<DocumentListResponse> call, Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(AdminMonitoringDokumenActivity.this, "Kesalahan jaringan: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}

