package com.example.simta_mobile.ui.admin;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.simta_mobile.data.model.AdminStatsData;
import com.example.simta_mobile.data.model.AdminStatsResponse;
import com.example.simta_mobile.network.ApiService;
import com.example.simta_mobile.network.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminDashboardViewModel extends ViewModel {
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>(null);
    private final MutableLiveData<AdminStatsData> stats = new MutableLiveData<>(null);
    private final MutableLiveData<Integer> totalProposal = new MutableLiveData<>(0);

    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getErrorMessage() { return errorMessage; }
    public LiveData<AdminStatsData> getStats() { return stats; }
    public LiveData<Integer> getTotalProposal() { return totalProposal; }

    public void loadStats(String token) {
        isLoading.setValue(true);
        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);

        apiService.getAllProposals("Bearer " + token).enqueue(new Callback<com.example.simta_mobile.data.model.ProposalListResponse>() {
            @Override
            public void onResponse(Call<com.example.simta_mobile.data.model.ProposalListResponse> call, Response<com.example.simta_mobile.data.model.ProposalListResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess() && response.body().getData() != null) {
                    totalProposal.setValue(response.body().getData().size());
                }
            }
            @Override
            public void onFailure(Call<com.example.simta_mobile.data.model.ProposalListResponse> call, Throwable t) {}
        });

        apiService.getAdminStats("Bearer " + token, new java.util.HashMap<>()).enqueue(new Callback<AdminStatsResponse>() {
            @Override
            public void onResponse(Call<AdminStatsResponse> call, Response<AdminStatsResponse> response) {
                isLoading.setValue(false);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    stats.setValue(response.body().getData());
                } else {
                    String errMsg = "Gagal memuat statistik admin. ";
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
            public void onFailure(Call<AdminStatsResponse> call, Throwable t) {
                isLoading.setValue(false);
                errorMessage.setValue("Kesalahan jaringan: " + t.getMessage());
            }
        });
    }
}

