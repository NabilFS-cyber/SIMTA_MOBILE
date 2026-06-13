package com.example.simta_mobile.ui.guidance;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.simta_mobile.data.model.BaseResponse;
import com.example.simta_mobile.data.model.GuidanceRequest;
import com.example.simta_mobile.network.ApiService;
import com.example.simta_mobile.network.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddGuidanceViewModel extends ViewModel {
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>(null);
    private final MutableLiveData<Boolean> successSubmit = new MutableLiveData<>(false);

    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getErrorMessage() { return errorMessage; }
    public LiveData<Boolean> getSuccessSubmit() { return successSubmit; }

    public void submitGuidanceWithFile(String token, int proposalId, String tanggal, String catatan, okhttp3.RequestBody requestFile) {
        if (tanggal.isEmpty() || catatan.isEmpty()) {
            errorMessage.setValue("Tanggal dan catatan tidak boleh kosong");
            return;
        }

        isLoading.setValue(true);
        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);

        if (requestFile != null) {
            apiService.uploadFile("Bearer " + token, System.currentTimeMillis() + "_bimbingan.pdf", requestFile).enqueue(new Callback<com.example.simta_mobile.data.model.UploadResponse>() {
                @Override
                public void onResponse(Call<com.example.simta_mobile.data.model.UploadResponse> call, Response<com.example.simta_mobile.data.model.UploadResponse> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                        String filePath = response.body().getFilePath();
                        submitGuidanceData(apiService, token, proposalId, tanggal, catatan, filePath);
                    } else {
                        isLoading.setValue(false);
                        errorMessage.setValue("Gagal mengunggah file lampiran");
                    }
                }

                @Override
                public void onFailure(Call<com.example.simta_mobile.data.model.UploadResponse> call, Throwable t) {
                    isLoading.setValue(false);
                    errorMessage.setValue("Kesalahan jaringan upload file: " + t.getMessage());
                }
            });
        } else {
            submitGuidanceData(apiService, token, proposalId, tanggal, catatan, null);
        }
    }

    private void submitGuidanceData(ApiService apiService, String token, int proposalId, String tanggal, String catatan, String fileLampiran) {
        GuidanceRequest request = new GuidanceRequest(proposalId, tanggal, catatan, fileLampiran);

        apiService.addGuidanceLog("Bearer " + token, request).enqueue(new Callback<BaseResponse>() {
            @Override
            public void onResponse(Call<BaseResponse> call, Response<BaseResponse> response) {
                isLoading.setValue(false);
                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().isSuccess()) {
                        successSubmit.setValue(true);
                    } else {
                        errorMessage.setValue(response.body().getMessage());
                    }
                } else {
                    errorMessage.setValue("Gagal menyimpan log bimbingan");
                }
            }

            @Override
            public void onFailure(Call<BaseResponse> call, Throwable t) {
                isLoading.setValue(false);
                errorMessage.setValue("Kesalahan jaringan: " + t.getMessage());
            }
        });
    }
}

