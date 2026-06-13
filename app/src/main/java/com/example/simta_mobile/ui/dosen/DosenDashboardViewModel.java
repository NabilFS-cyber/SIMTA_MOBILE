package com.example.simta_mobile.ui.dosen;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.simta_mobile.data.model.Proposal;
import com.example.simta_mobile.data.model.ProposalListResponse;
import com.example.simta_mobile.network.ApiService;
import com.example.simta_mobile.network.RetrofitClient;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DosenDashboardViewModel extends ViewModel {
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>(null);
    private final MutableLiveData<List<Proposal>> proposals = new MutableLiveData<>(null);
    private final MutableLiveData<com.example.simta_mobile.data.model.DosenStatsData> stats = new MutableLiveData<>(null);

    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getErrorMessage() { return errorMessage; }
    public LiveData<List<Proposal>> getProposals() { return proposals; }
    public LiveData<com.example.simta_mobile.data.model.DosenStatsData> getStats() { return stats; }

    public void loadProposals(String token, String dsnId) {
        isLoading.setValue(true);
        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);

        apiService.getProposalsByDosen("Bearer " + token, "eq." + dsnId).enqueue(new Callback<ProposalListResponse>() {
            @Override
            public void onResponse(Call<ProposalListResponse> call, Response<ProposalListResponse> response) {
                isLoading.setValue(false);
                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().isSuccess()) {
                        proposals.setValue(response.body().getData());
                    } else {
                        errorMessage.setValue("Gagal memuat daftar proposal");
                    }
                } else {
                    errorMessage.setValue("Gagal mengambil data dari server");
                }
            }

            @Override
            public void onFailure(Call<ProposalListResponse> call, Throwable t) {
                isLoading.setValue(false);
                errorMessage.setValue("Kesalahan jaringan: " + t.getMessage());
            }
        });
    }

    public void loadStats(String token, String dsnId) {
        isLoading.setValue(true);
        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);

        java.util.Map<String, String> bodyParams = new java.util.HashMap<>();
        // get_dosen_stats() di Supabase menggunakan auth.uid() dan tidak menerima parameter
        apiService.getDosenStats("Bearer " + token, bodyParams).enqueue(new Callback<com.example.simta_mobile.data.model.DosenStatsResponse>() {
            @Override
            public void onResponse(Call<com.example.simta_mobile.data.model.DosenStatsResponse> call, Response<com.example.simta_mobile.data.model.DosenStatsResponse> response) {
                isLoading.setValue(false);
                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().isSuccess()) {
                        stats.setValue(response.body().getData());
                    }
                }
            }

            @Override
            public void onFailure(Call<com.example.simta_mobile.data.model.DosenStatsResponse> call, Throwable t) {
                isLoading.setValue(false);
            }
        });
    }
}

