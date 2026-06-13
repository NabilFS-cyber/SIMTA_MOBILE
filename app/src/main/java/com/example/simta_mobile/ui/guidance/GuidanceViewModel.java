package com.example.simta_mobile.ui.guidance;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.simta_mobile.data.model.GuidanceLog;
import com.example.simta_mobile.data.model.GuidanceResponse;
import com.example.simta_mobile.network.ApiService;
import com.example.simta_mobile.network.RetrofitClient;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class GuidanceViewModel extends ViewModel {
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>(null);
    private final MutableLiveData<List<GuidanceLog>> logs = new MutableLiveData<>(null);

    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getErrorMessage() { return errorMessage; }
    public LiveData<List<GuidanceLog>> getLogs() { return logs; }

    public void loadLogs(String token, int proposalId) {
        isLoading.setValue(true);
        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        
        apiService.getGuidanceLogs("Bearer " + token, "eq." + proposalId).enqueue(new Callback<GuidanceResponse>() {
            @Override
            public void onResponse(Call<GuidanceResponse> call, Response<GuidanceResponse> response) {
                isLoading.setValue(false);
                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().isSuccess()) {
                        logs.setValue(response.body().getData());
                    } else {
                        errorMessage.setValue("Gagal memuat log bimbingan");
                    }
                } else {
                    errorMessage.setValue("Gagal mengambil data dari server");
                }
            }

            @Override
            public void onFailure(Call<GuidanceResponse> call, Throwable t) {
                isLoading.setValue(false);
                errorMessage.setValue("Kesalahan jaringan: " + t.getMessage());
            }
        });
    }
}

