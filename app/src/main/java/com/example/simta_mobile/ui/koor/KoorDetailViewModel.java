package com.example.simta_mobile.ui.koor;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.simta_mobile.data.model.AssignDosenRequest;
import com.example.simta_mobile.data.model.BaseResponse;
import com.example.simta_mobile.data.model.Dosen;
import com.example.simta_mobile.data.model.DosenListResponse;
import com.example.simta_mobile.data.model.UpdateStatusRequest;
import com.example.simta_mobile.network.ApiService;
import com.example.simta_mobile.network.RetrofitClient;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class KoorDetailViewModel extends ViewModel {
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>(null);
    private final MutableLiveData<String> successMessage = new MutableLiveData<>(null);
    private final MutableLiveData<List<Dosen>> dosenList = new MutableLiveData<>(null);

    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getErrorMessage() { return errorMessage; }
    public LiveData<String> getSuccessMessage() { return successMessage; }
    public LiveData<List<Dosen>> getDosenList() { return dosenList; }

    public void loadDosen(String token) {
        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        apiService.getDaftarDosen("Bearer " + token).enqueue(new Callback<java.util.List<Dosen>>() {
            @Override
            public void onResponse(Call<java.util.List<Dosen>> call, Response<java.util.List<Dosen>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    dosenList.setValue(response.body());
                }
            }
            @Override
            public void onFailure(Call<java.util.List<Dosen>> call, Throwable t) {}
        });
    }

    public void updateStatus(String token, int proposalId, String status) {
        isLoading.setValue(true);
        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        apiService.updateProposalStatus("Bearer " + token, "eq." + proposalId, new UpdateStatusRequest(status))
            .enqueue(new Callback<BaseResponse>() {
                @Override
                public void onResponse(Call<BaseResponse> call, Response<BaseResponse> response) {
                    isLoading.setValue(false);
                    if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                        successMessage.setValue("Status berhasil diubah");
                    } else {
                        errorMessage.setValue("Gagal mengubah status");
                    }
                }
                @Override
                public void onFailure(Call<BaseResponse> call, Throwable t) {
                    isLoading.setValue(false);
                    errorMessage.setValue("Error: " + t.getMessage());
                }
            });
    }

    public void assignDosen(String token, int proposalId, String dosenId) {
        isLoading.setValue(true);
        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        apiService.assignDosen("Bearer " + token, "eq." + proposalId, new AssignDosenRequest(dosenId))
            .enqueue(new Callback<BaseResponse>() {
                @Override
                public void onResponse(Call<BaseResponse> call, Response<BaseResponse> response) {
                    isLoading.setValue(false);
                    if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                        successMessage.setValue("Dosen pembimbing berhasil ditetapkan");
                    } else {
                        errorMessage.setValue("Gagal menetapkan dosen");
                    }
                }
                @Override
                public void onFailure(Call<BaseResponse> call, Throwable t) {
                    isLoading.setValue(false);
                    errorMessage.setValue("Error: " + t.getMessage());
                }
            });
    }
}

