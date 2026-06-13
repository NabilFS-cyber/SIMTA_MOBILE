package com.example.simta_mobile.ui.kaprodi;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.simta_mobile.data.model.KaprodiStats;
import com.example.simta_mobile.data.model.KaprodiStatsResponse;
import com.example.simta_mobile.network.ApiService;
import com.example.simta_mobile.network.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class KaprodiDashboardViewModel extends ViewModel {
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>(null);
    private final MutableLiveData<KaprodiStats> stats = new MutableLiveData<>(null);

    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getErrorMessage() { return errorMessage; }
    public LiveData<KaprodiStats> getStats() { return stats; }

    public void loadStats(String token) {
        isLoading.setValue(true);
        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);

        apiService.getAllProposals("Bearer " + token).enqueue(new Callback<com.example.simta_mobile.data.model.ProposalListResponse>() {
            @Override
            public void onResponse(Call<com.example.simta_mobile.data.model.ProposalListResponse> call, Response<com.example.simta_mobile.data.model.ProposalListResponse> response) {
                isLoading.setValue(false);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess() && response.body().getData() != null) {
                    KaprodiStats newStats = new KaprodiStats();
                    int mhsAktif = 0, pending = 0, disetujui = 0, semproStat = 0, semhasStat = 0, sidangStat = 0, lulusStat = 0;
                    for (com.example.simta_mobile.data.model.Proposal p : response.body().getData()) {
                        mhsAktif++;
                        String status = p.getStatus() != null ? p.getStatus().toLowerCase() : "";
                        String sempro = p.getStatusSempro() != null ? p.getStatusSempro().toLowerCase() : "";
                        String semhas = p.getStatusSemhas() != null ? p.getStatusSemhas().toLowerCase() : "";
                        String sidang = p.getStatusSidang() != null ? p.getStatusSidang().toLowerCase() : "";
                        
                        boolean hasSempro = !sempro.isEmpty() && !sempro.equals("null") && !sempro.contains("belum");
                        boolean hasSemhas = !semhas.isEmpty() && !semhas.equals("null") && !semhas.contains("belum");
                        boolean hasSidang = !sidang.isEmpty() && !sidang.equals("null") && !sidang.contains("belum");

                        // Tentukan tahapan tertinggi mahasiswa (Level 0 sampai 5)
                        int level = 0;
                        if (status.contains("lulus") || status.contains("completed") || ("disetujui".equals(status) && hasSidang)) {
                            level = 5;
                        } else if (status.contains("sidang") || hasSidang) {
                            level = 4;
                        } else if (status.contains("semhas") || hasSemhas) {
                            level = 3;
                        } else if (status.contains("sempro") || hasSempro) {
                            level = 2;
                        } else if (status.contains("approved") || status.contains("disetujui") || status.contains("verified") || status.contains("bimbingan") || "acc".equals(status)) {
                            level = 1;
                        } else {
                            level = 0;
                        }

                        // Perhitungan kumulatif (Funnel)
                        if (level == 0) pending++;
                        if (level >= 1) disetujui++;
                        if (level >= 2) semproStat++;
                        if (level >= 3) semhasStat++;
                        if (level >= 4) sidangStat++;
                        if (level >= 5) lulusStat++;
                    }
                    
                    newStats.setMahasiswaAktif(mhsAktif);
                    newStats.setProposalPending(pending);
                    newStats.setProposalDisetujui(disetujui);
                    newStats.setSeminarProposal(semproStat);
                    newStats.setSeminarHasil(semhasStat);
                    newStats.setSidangTA(sidangStat);
                    // Untuk grafik, 'Seminar' cukup diwakili oleh yang sudah mencapai Seminar Proposal (semproStat), bukan dijumlah agar tidak duplikat
                    newStats.setSeminar(semproStat);
                    newStats.setUjian(sidangStat);
                    newStats.setLulus(lulusStat);
                    
                    if (mhsAktif > 0) {
                        float percent = ((float) lulusStat / mhsAktif) * 100f;
                        newStats.setPersentaseKelulusan(String.format(java.util.Locale.US, "%.1f%%", percent));
                    } else {
                        newStats.setPersentaseKelulusan("0.0%");
                    }
                    
                    stats.setValue(newStats);
                } else {
                    errorMessage.setValue("Gagal memuat data statistik proposal.");
                }
            }

            @Override
            public void onFailure(Call<com.example.simta_mobile.data.model.ProposalListResponse> call, Throwable t) {
                isLoading.setValue(false);
                errorMessage.setValue("Kesalahan jaringan: " + t.getMessage());
            }
        });
    }
}

