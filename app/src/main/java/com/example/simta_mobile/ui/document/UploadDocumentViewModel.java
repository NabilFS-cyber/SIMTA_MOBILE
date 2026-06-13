package com.example.simta_mobile.ui.document;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.simta_mobile.data.model.BaseResponse;
import com.example.simta_mobile.data.model.DocumentRecordRequest;
import com.example.simta_mobile.data.model.UploadResponse;
import com.example.simta_mobile.network.ApiService;
import com.example.simta_mobile.network.RetrofitClient;

import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UploadDocumentViewModel extends ViewModel {
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>(null);
    private final MutableLiveData<Boolean> successSubmit = new MutableLiveData<>(false);
    private final MutableLiveData<java.util.List<com.example.simta_mobile.data.model.Document>> documentList = new MutableLiveData<>();

    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getErrorMessage() { return errorMessage; }
    public LiveData<Boolean> getSuccessSubmit() { return successSubmit; }
    public LiveData<java.util.List<com.example.simta_mobile.data.model.Document>> getDocumentList() { return documentList; }

    public void uploadAndRecord(String token, int proposalId, okhttp3.RequestBody requestFile, String jenisDokumen) {
        if (requestFile == null) {
            errorMessage.setValue("Pilih file terlebih dahulu");
            return;
        }

        isLoading.setValue(true);
        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);

        // Langkah 1: Unggah File
        apiService.uploadFile("Bearer " + token, System.currentTimeMillis() + ".pdf", requestFile).enqueue(new Callback<UploadResponse>() {
            @Override
            public void onResponse(Call<UploadResponse> call, Response<UploadResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    String filePath = response.body().getFilePath();
                    // Langkah 2: Rekam Dokumen
                    recordDocument(apiService, token, proposalId, filePath, jenisDokumen);
                } else {
                    isLoading.setValue(false);
                    errorMessage.setValue("Gagal mengunggah file");
                }
            }

            @Override
            public void onFailure(Call<UploadResponse> call, Throwable t) {
                isLoading.setValue(false);
                errorMessage.setValue("Kesalahan jaringan: " + t.getMessage());
            }
        });
    }

    private void recordDocument(ApiService apiService, String token, int proposalId, String filePath, String jenisDokumen) {
        int maxVersi = 0;
        if (documentList.getValue() != null) {
            for (com.example.simta_mobile.data.model.Document doc : documentList.getValue()) {
                if (jenisDokumen.equals(doc.getJenisDokumen())) {
                    if (doc.getVersi() > maxVersi) {
                        maxVersi = doc.getVersi();
                    }
                }
            }
        }
        int nextVersi = maxVersi + 1;

        // Insert new document version
        DocumentRecordRequest request = new DocumentRecordRequest(proposalId, filePath, jenisDokumen, nextVersi);
        
        apiService.recordDocument("Bearer " + token, request).enqueue(new Callback<BaseResponse>() {
            @Override
            public void onResponse(Call<BaseResponse> call, Response<BaseResponse> response) {
                isLoading.setValue(false);
                if (response.isSuccessful() && response.body() != null && (response.body().isSuccess() || response.code() == 201)) {
                    successSubmit.setValue(true);
                } else {
                    String err = "";
                    try { if (response.errorBody() != null) err = response.errorBody().string(); } catch(Exception e){}
                    errorMessage.setValue("Terjadi kesalahan: " + response.code() + " " + err);
                }
            }

            @Override
            public void onFailure(Call<BaseResponse> call, Throwable t) {
                isLoading.setValue(false);
                errorMessage.setValue("Kesalahan jaringan: " + t.getMessage());
            }
        });
    }

    public void fetchDocuments(String token, int proposalId) {
        isLoading.setValue(true);
        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        apiService.getDocumentsByProposal("Bearer " + token, "eq." + proposalId).enqueue(new Callback<com.example.simta_mobile.data.model.DocumentListResponse>() {
            @Override
            public void onResponse(Call<com.example.simta_mobile.data.model.DocumentListResponse> call, Response<com.example.simta_mobile.data.model.DocumentListResponse> response) {
                isLoading.setValue(false);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    documentList.setValue(response.body().getData());
                } else {
                    errorMessage.setValue("Gagal mengambil riwayat dokumen");
                }
            }

            @Override
            public void onFailure(Call<com.example.simta_mobile.data.model.DocumentListResponse> call, Throwable t) {
                isLoading.setValue(false);
                errorMessage.setValue("Kesalahan jaringan: " + t.getMessage());
            }
        });
    }
}


