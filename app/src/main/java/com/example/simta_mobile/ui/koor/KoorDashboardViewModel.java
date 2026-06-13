package com.example.simta_mobile.ui.koor;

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

public class KoorDashboardViewModel extends ViewModel {
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>(null);
    private final MutableLiveData<List<Proposal>> proposals = new MutableLiveData<>(null);
    private final MutableLiveData<com.example.simta_mobile.data.model.KoorStatsData> stats = new MutableLiveData<>(null);

    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getErrorMessage() { return errorMessage; }
    public LiveData<List<Proposal>> getProposals() { return proposals; }
    public LiveData<com.example.simta_mobile.data.model.KoorStatsData> getStats() { return stats; }

    public void loadProposals(String token) {
        isLoading.setValue(true);
        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);

        apiService.getAllProposals("Bearer " + token).enqueue(new Callback<ProposalListResponse>() {
            @Override
            public void onResponse(Call<ProposalListResponse> call, Response<ProposalListResponse> response) {
                isLoading.setValue(false);
                if (response.isSuccessful() && response.body() != null) {
                    proposals.setValue(response.body().getData());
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

    public void loadStats(String token) {
        isLoading.setValue(true);
        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);

        apiService.getKoorStats("Bearer " + token, new java.util.HashMap<>()).enqueue(new Callback<com.example.simta_mobile.data.model.KoorStatsResponse>() {
            @Override
            public void onResponse(Call<com.example.simta_mobile.data.model.KoorStatsResponse> call, Response<com.example.simta_mobile.data.model.KoorStatsResponse> response) {
                isLoading.setValue(false);
                if (response.isSuccessful() && response.body() != null) {
                    stats.setValue(response.body().getData());
                } else {
                    String errMsg = "Gagal memuat statistik. ";
                    if (!response.isSuccessful()) {
                        errMsg += "HTTP " + response.code();
                        try {
                            if (response.errorBody() != null) {
                                errMsg += " " + response.errorBody().string();
                            }
                        } catch (Exception e) {}
                    } else if (response.body() == null) {
                        errMsg += "Body null";
                    } else {
                        errMsg += "Success=false";
                    }
                    errorMessage.setValue(errMsg);
                }
            }

            @Override
            public void onFailure(Call<com.example.simta_mobile.data.model.KoorStatsResponse> call, Throwable t) {
                isLoading.setValue(false);
                errorMessage.setValue("Kesalahan jaringan: " + t.getMessage());
            }
        });
    }
}

