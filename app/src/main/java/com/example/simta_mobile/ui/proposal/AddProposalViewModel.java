package com.example.simta_mobile.ui.proposal;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.simta_mobile.data.model.AddProposalRequest;
import com.example.simta_mobile.data.model.Dosen;
import com.example.simta_mobile.data.model.BaseResponse;
import com.example.simta_mobile.network.ApiService;
import com.example.simta_mobile.network.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddProposalViewModel extends ViewModel {
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>(null);
    private final MutableLiveData<Boolean> successSubmit = new MutableLiveData<>(false);
    private final MutableLiveData<java.util.List<Dosen>> dosenList = new MutableLiveData<>(null);

    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getErrorMessage() { return errorMessage; }
    public LiveData<Boolean> getSuccessSubmit() { return successSubmit; }
    public LiveData<java.util.List<Dosen>> getDosenList() { return dosenList; }

    public void loadDaftarDosen(String token) {
        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        apiService.getDaftarDosen("Bearer " + token).enqueue(new Callback<java.util.List<Dosen>>() {
            @Override
            public void onResponse(Call<java.util.List<Dosen>> call, Response<java.util.List<Dosen>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    dosenList.setValue(response.body());
                }
            }

            @Override
            public void onFailure(Call<java.util.List<Dosen>> call, Throwable t) {
                // Ignore failure for optional dropdown
            }
        });
    }

    public void uploadAndSubmitProposal(String token, String mhsId, String judul, String deskripsi, okhttp3.RequestBody requestFile, String dsnId, int existingId) {
        if (judul.isEmpty() || deskripsi.isEmpty()) {
            errorMessage.setValue("Judul dan deskripsi tidak boleh kosong");
            return;
        }

        isLoading.setValue(true);
        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);

        if (requestFile == null) {
            // Tidak ada file yang diunggah, langsung ajukan
            submitProposalInternal(apiService, token, mhsId, judul, deskripsi, null, dsnId, existingId);
            return;
        }

        apiService.uploadFile("Bearer " + token, System.currentTimeMillis() + ".pdf", requestFile).enqueue(new Callback<com.example.simta_mobile.data.model.UploadResponse>() {
            @Override
            public void onResponse(Call<com.example.simta_mobile.data.model.UploadResponse> call, Response<com.example.simta_mobile.data.model.UploadResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    String filePath = response.body().getFilePath();
                    submitProposalInternal(apiService, token, mhsId, judul, deskripsi, filePath, dsnId, existingId);
                } else {
                    isLoading.setValue(false);
                    try {
                        String errorMsg = response.errorBody() != null ? response.errorBody().string() : "Unknown";
                        errorMessage.setValue("Gagal (Kode " + response.code() + "): " + errorMsg);
                    } catch (Exception e) {
                        errorMessage.setValue("Gagal mengunggah file PDF (Kode " + response.code() + ")");
                    }
                }
            }

            @Override
            public void onFailure(Call<com.example.simta_mobile.data.model.UploadResponse> call, Throwable t) {
                isLoading.setValue(false);
                errorMessage.setValue("Network error saat upload: " + t.getMessage());
            }
        });
    }

    private void submitProposalInternal(ApiService apiService, String token, String mhsId, String judul, String deskripsi, String filePath, String dsnId, int existingId) {
        AddProposalRequest request = new AddProposalRequest(mhsId, judul, deskripsi, filePath, dsnId);
        Call<BaseResponse> call;
        if (existingId != -1) {
            request.setStatus("proposal_submitted");
            call = apiService.updateProposal("Bearer " + token, "eq." + existingId, request);
        } else {
            call = apiService.addProposal("Bearer " + token, request);
        }
        
        call.enqueue(new Callback<BaseResponse>() {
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
                    String err = "Gagal mengajukan proposal. ";
                    if (!response.isSuccessful()) {
                        err += "HTTP " + response.code();
                        try {
                            if (response.errorBody() != null) {
                                err += " " + response.errorBody().string();
                            }
                        } catch (Exception e) {}
                    }
                    errorMessage.setValue(err);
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


