package com.example.simta_mobile.ui.mahasiswa;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.simta_mobile.R;
import com.example.simta_mobile.databinding.ActivityMahasiswaMonitoringBinding;
import com.example.simta_mobile.data.model.MonitoringResponse;
import com.example.simta_mobile.data.model.Schedule;
import com.example.simta_mobile.network.ApiService;
import com.example.simta_mobile.network.RetrofitClient;
import com.example.simta_mobile.utils.SharedPrefsManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MahasiswaMonitoringActivity extends AppCompatActivity {
    private ActivityMahasiswaMonitoringBinding binding;
    private SharedPrefsManager prefsManager;
    private TimelineAdapter timelineAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMahasiswaMonitoringBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbar.setNavigationOnClickListener(v -> finish());
        prefsManager = new SharedPrefsManager(this);
        
        timelineAdapter = new TimelineAdapter();
        binding.rvTimeline.setAdapter(timelineAdapter);

        loadData();
    }

    private void loadData() {
        String token = prefsManager.getToken();
        String mhsId = prefsManager.getUserId();

        if (token == null || mhsId == null) return;

        binding.progressBar.setVisibility(View.VISIBLE);
        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        
        apiService.getMonitoring("Bearer " + token, new java.util.HashMap<>()).enqueue(new Callback<MonitoringResponse>() {
            @Override
            public void onResponse(Call<MonitoringResponse> call, Response<MonitoringResponse> response) {
                binding.progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    MonitoringResponse.MonitoringData data = response.body().getData();
                    apiService.getMyProposalsList("Bearer " + token, "eq." + mhsId).enqueue(new Callback<com.example.simta_mobile.data.model.ProposalListResponse>() {
                        @Override
                        public void onResponse(Call<com.example.simta_mobile.data.model.ProposalListResponse> call, Response<com.example.simta_mobile.data.model.ProposalListResponse> propResp) {
                            com.example.simta_mobile.data.model.Proposal latestProp = null;
                            if (propResp.isSuccessful() && propResp.body() != null && propResp.body().getData() != null && !propResp.body().getData().isEmpty()) {
                                latestProp = propResp.body().getData().get(0);
                            }
                            
                            final com.example.simta_mobile.data.model.Proposal finalLatestProp = latestProp;
                            
                            if (data.getProposalId() != null) {
                                apiService.getAllGrades("Bearer " + token, "eq." + data.getProposalId()).enqueue(new Callback<com.example.simta_mobile.data.model.GradeListResponse>() {
                                    @Override
                                    public void onResponse(Call<com.example.simta_mobile.data.model.GradeListResponse> callGrade, Response<com.example.simta_mobile.data.model.GradeListResponse> gradeResponse) {
                                        final java.util.List<com.example.simta_mobile.data.model.Grade> finalGrades;
                                        if (gradeResponse.isSuccessful() && gradeResponse.body() != null && gradeResponse.body().isSuccess() && gradeResponse.body().getData() != null) {
                                            finalGrades = gradeResponse.body().getData();
                                        } else {
                                            finalGrades = new ArrayList<>();
                                        }
                                        apiService.getDocumentsByProposal("Bearer " + token, "eq." + data.getProposalId()).enqueue(new Callback<com.example.simta_mobile.data.model.DocumentListResponse>() {
                                            @Override
                                            public void onResponse(Call<com.example.simta_mobile.data.model.DocumentListResponse> callDoc, Response<com.example.simta_mobile.data.model.DocumentListResponse> responseDoc) {
                                                java.util.List<com.example.simta_mobile.data.model.Document> docs = new ArrayList<>();
                                                if (responseDoc.isSuccessful() && responseDoc.body() != null && responseDoc.body().isSuccess()) {
                                                    if (responseDoc.body().getData() != null && !responseDoc.body().getData().isEmpty()) {
                                                        docs = responseDoc.body().getData();
                                                    }
                                                }
                                                updateUI(data, finalGrades, docs, finalLatestProp);
                                            }

                                            @Override
                                            public void onFailure(Call<com.example.simta_mobile.data.model.DocumentListResponse> callDoc, Throwable t) {
                                                updateUI(data, finalGrades, new ArrayList<>(), finalLatestProp);
                                            }
                                        });
                                    }
                                    @Override
                                    public void onFailure(Call<com.example.simta_mobile.data.model.GradeListResponse> callGrade, Throwable t) {
                                        updateUI(data, new ArrayList<>(), new ArrayList<>(), finalLatestProp);
                                    }
                                });
                            } else {
                                updateUI(data, new ArrayList<>(), new ArrayList<>(), finalLatestProp);
                            }
                        }
                        
                        @Override
                        public void onFailure(Call<com.example.simta_mobile.data.model.ProposalListResponse> call, Throwable t) {
                            if (data.getProposalId() != null) {
                                updateUI(data, new ArrayList<>(), new ArrayList<>(), null);
                            } else {
                                updateUI(data, new ArrayList<>(), new ArrayList<>(), null);
                            }
                        }
                    });
                } else {
                    String err = "Gagal memuat monitoring. ";
                    if (!response.isSuccessful()) {
                        err += "HTTP " + response.code();
                        try {
                            if (response.errorBody() != null) {
                                err += " " + response.errorBody().string();
                            }
                        } catch (Exception e) {}
                    }
                    Toast.makeText(MahasiswaMonitoringActivity.this, err, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<MonitoringResponse> call, Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(MahasiswaMonitoringActivity.this, "Network Error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateUI(MonitoringResponse.MonitoringData data, java.util.List<com.example.simta_mobile.data.model.Grade> grades, java.util.List<com.example.simta_mobile.data.model.Document> docs, com.example.simta_mobile.data.model.Proposal latestProp) {
        String status = data.getStatusKeseluruhan() != null && data.getStatusKeseluruhan().getProposal() != null 
                ? data.getStatusKeseluruhan().getProposal() : "";
                
        if (data.getJudulTa() == null && latestProp == null) {
            binding.llEmptyState.setVisibility(View.VISIBLE);
            binding.llContent.setVisibility(View.GONE);
            binding.btnEmptyAjukan.setOnClickListener(v -> {
                android.content.Intent intent = new android.content.Intent(MahasiswaMonitoringActivity.this, com.example.simta_mobile.ui.proposal.AddProposalActivity.class);
                if (latestProp != null && "rejected".equals(latestProp.getStatus())) {
                    intent.putExtra("EXISTING_PROPOSAL_ID", latestProp.getId());
                }
                startActivity(intent);
            });
            return;
        } else {
            binding.llEmptyState.setVisibility(View.GONE);
            binding.llContent.setVisibility(View.VISIBLE);
        }

        if (latestProp != null && "rejected".equals(latestProp.getStatus())) {
            binding.tvJudul.setText(latestProp.getJudul());
            binding.tvDosen.setText("Dosen Pembimbing: " + latestProp.getNamaDosen());
            if (binding.tvAlasanPenolakan != null) {
                binding.tvAlasanPenolakan.setVisibility(View.VISIBLE);
                String keterangan = latestProp.getKeterangan();
                if (keterangan == null || keterangan.isEmpty()) keterangan = "Tidak ada keterangan tambahan.";
                binding.tvAlasanPenolakan.setText("Alasan Penolakan: " + keterangan);
                binding.tvAlasanPenolakan.setTextColor(getResources().getColor(R.color.white));
                binding.tvAlasanPenolakan.setBackground(null); // Remove border, we'll make card red
            }
            if (binding.cvHeader != null) binding.cvHeader.setCardBackgroundColor(getResources().getColor(R.color.danger));
            if (binding.tvHeaderStatus != null) {
                binding.tvHeaderStatus.setText("TUGAS AKHIR DITOLAK");
                binding.tvHeaderStatus.setTextColor(getResources().getColor(R.color.white));
            }
            status = "rejected";
        } else {
            binding.tvJudul.setText(data.getJudulTa());
            binding.tvDosen.setText("Dosen Pembimbing: " + (data.getNamaDosen() != null ? data.getNamaDosen() : "Belum Ditentukan"));
            if (binding.tvAlasanPenolakan != null) {
                binding.tvAlasanPenolakan.setVisibility(View.GONE);
            }
            if (binding.cvHeader != null) binding.cvHeader.setCardBackgroundColor(getResources().getColor(R.color.emerald_600));
            if (binding.tvHeaderStatus != null) {
                binding.tvHeaderStatus.setText("TUGAS AKHIR AKTIF");
                binding.tvHeaderStatus.setTextColor(getResources().getColor(R.color.emerald_100));
            }
        }

        // status already declared above
        
        // We will calculate percent and phase after activeLevel is determined

        // Perbarui langkah-langkah timeline menjadi 10 langkah (sesuai dashboard)
        List<TimelineItem> steps = new ArrayList<>();
        
        int activeLevel = 0;
        switch (status) {
            case "proposal_submitted": activeLevel = 1; break;
            case "verified_koordinator": activeLevel = 2; break;
            case "approved_dosen": activeLevel = 3; break;
            case "bimbingan": activeLevel = 3; break;
            case "seminar_proposal": activeLevel = 4; break;
            case "seminar_hasil": activeLevel = 5; break;
            case "layak_sidang": activeLevel = 6; break;
            case "sidang_akhir": activeLevel = 7; break;
            case "upload_final": activeLevel = 8; break;
            case "completed": activeLevel = 10; break;
        }

        boolean hasSemproGrade = false;
        boolean hasSemhasGrade = false;
        boolean hasSidangGrade = false;
        
        if (grades != null) {
            for (com.example.simta_mobile.data.model.Grade g : grades) {
                if ("seminar_proposal".equals(g.getJenisSidang())) hasSemproGrade = true;
                if ("seminar_hasil".equals(g.getJenisSidang())) hasSemhasGrade = true;
                if ("ujian_ta".equals(g.getJenisSidang())) hasSidangGrade = true;
            }
        }

        if ("layak".equals(data.getStatusSempro()) && activeLevel < 4) activeLevel = 4;
        if (hasSemproGrade && activeLevel < 5) activeLevel = 5;
        
        if ("layak".equals(data.getStatusSemhas()) && activeLevel < 5) activeLevel = 5;
        if (hasSemhasGrade && activeLevel < 6) activeLevel = 6;
        
        if ("layak".equals(data.getStatusSidang()) && activeLevel < 7) activeLevel = 7;
        if (hasSidangGrade && activeLevel < 8) activeLevel = 8;

        if (docs != null && !docs.isEmpty()) {
            com.example.simta_mobile.data.model.Document latestDoc = docs.get(0);
            if (latestDoc.getFilePath() != null && !latestDoc.getFilePath().isEmpty()) {
                String statusDokumen = latestDoc.getStatus();
                if (statusDokumen == null) statusDokumen = "pending";
                
                if ("verified".equals(statusDokumen) || "disetujui".equals(statusDokumen) || "acc".equals(statusDokumen.toLowerCase())) {
                    activeLevel = 10;
                } else if (!"rejected".equals(statusDokumen) && !"ditolak".equals(statusDokumen) && !"revisi".equals(statusDokumen)) {
                    activeLevel = 9;
                }
            }
        } else if (data.getDokumenTerakhir() != null && data.getDokumenTerakhir().getFilePath() != null && !data.getDokumenTerakhir().getFilePath().isEmpty()) {
            String statusDokumen = data.getDokumenTerakhir().getStatus();
            if (statusDokumen == null) statusDokumen = "pending";
            
            if ("verified".equals(statusDokumen) || "disetujui".equals(statusDokumen) || "acc".equals(statusDokumen.toLowerCase())) {
                activeLevel = 10;
            } else if (!"rejected".equals(statusDokumen) && !"ditolak".equals(statusDokumen) && !"revisi".equals(statusDokumen)) {
                activeLevel = 9;
            }
        }

        int percent = 0;
        String phase = "Belum Ada Proposal";
        switch (activeLevel) {
            case 0: percent = 10; phase = "Pengajuan Proposal"; break;
            case 1: percent = 20; phase = "Verifikasi Koordinator"; break;
            case 2: percent = 30; phase = "Review Dosen"; break;
            case 3: percent = 40; phase = "Bimbingan Aktif"; break;
            case 4: percent = 50; phase = "Seminar Proposal"; break;
            case 5: percent = 60; phase = "Seminar Hasil"; break;
            case 6: percent = 70; phase = "Kelayakan Sidang"; break;
            case 7: percent = 80; phase = "Sidang Tugas Akhir"; break;
            case 8: percent = 90; phase = "Upload Dokumen Final"; break;
            case 9: percent = 95; phase = "Menunggu ACC Admin"; break;
            case 10: percent = 100; phase = "Selesai & Lulus"; break;
        }

        binding.pbKeseluruhan.setProgress(percent);
        binding.tvPercent.setText(percent + "%");
        binding.tvPhase.setText("Fase Sekarang: " + phase);

        String[] stepNames = {
            "1. Pengajuan Proposal", "2. Verifikasi Koordinator", "3. Review Dosen",
            "4. Bimbingan", "5. Seminar Proposal", "6. Seminar Hasil",
            "7. Kelayakan Sidang", "8. Sidang Akhir", "9. Upload Final", "10. Selesai"
        };
        String[] stepDesc = {
            "Proposal diajukan", "Verifikasi kelayakan", "Persetujuan pembimbing",
            "Proses penyusunan TA", "Ujian seminar proposal", "Ujian seminar hasil",
            "Pengecekan kelayakan akhir", "Sidang kelulusan TA", "Unggah dokumen final", "Lulus"
        };

        for (int i = 0; i < stepNames.length; i++) {
            String state = "pending";
            if (activeLevel == -1) {
                if (i == 0) state = "active";
            } else {
                if (i < activeLevel) state = "completed";
                else if (i == activeLevel) state = "active";
            }
            steps.add(new TimelineItem(stepNames[i], stepDesc[i], state));
        }

        timelineAdapter.setItems(steps);
        
        // Jadwal has been removed from this screen

        if (data.getDokumenTerakhir() != null 
            && data.getDokumenTerakhir().getFilePath() != null 
            && "acc".equals(data.getDokumenTerakhir().getStatus())) {
            
            if(binding.tvDokumenTitle != null) binding.tvDokumenTitle.setVisibility(View.VISIBLE);
            binding.cvDokumen.setVisibility(View.VISIBLE);
            
            // Set data asli dari database
            if(binding.tvDokumenName != null) {
                String filename = data.getDokumenTerakhir().getFilePath();
                if (filename.contains("/")) {
                    filename = filename.substring(filename.lastIndexOf('/') + 1);
                }
                binding.tvDokumenName.setText(filename);
            }
            if(binding.tvDokumenDate != null) {
                binding.tvDokumenDate.setText("Diunggah: " + (data.getDokumenTerakhir().getTanggalUpload() != null ? data.getDokumenTerakhir().getTanggalUpload() : "-"));
            }

            binding.cvDokumen.setOnClickListener(v -> {
                String path = data.getDokumenTerakhir().getFilePath();
                String url = path;
                if (!path.startsWith("http")) {
                    String filename = path;
                    if (path.contains("/")) {
                        filename = path.substring(path.lastIndexOf('/') + 1);
                    }
                    url = RetrofitClient.BASE_URL.replace("api/", "") + "api/download/" + filename;
                }
                
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                Bundle bundle = new Bundle();
                bundle.putString("Authorization", "Bearer " + prefsManager.getToken());
                intent.putExtra(android.provider.Browser.EXTRA_HEADERS, bundle);
                startActivity(intent);
            });
        } else {
            if(binding.tvDokumenTitle != null) binding.tvDokumenTitle.setVisibility(View.GONE);
            binding.cvDokumen.setVisibility(View.GONE);
        }
    }
}


