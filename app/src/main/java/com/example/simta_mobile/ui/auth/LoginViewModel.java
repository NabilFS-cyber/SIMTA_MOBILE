package com.example.simta_mobile.ui.auth;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.simta_mobile.data.model.LoginRequest;
import com.example.simta_mobile.data.model.LoginResponse;
import com.example.simta_mobile.data.model.SupabaseAuthResponse;
import com.example.simta_mobile.network.RetrofitClient;
import com.example.simta_mobile.network.ApiService;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginViewModel extends ViewModel {

    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>(null);
    private final MutableLiveData<LoginResponse> loginResult = new MutableLiveData<>(null);

    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getErrorMessage() { return errorMessage; }
    public LiveData<LoginResponse> getLoginResult() { return loginResult; }

    public void login(String email, String password) {
        if (email.isEmpty() || password.isEmpty()) {
            errorMessage.setValue("Email dan password tidak boleh kosong");
            return;
        }

        isLoading.setValue(true);
        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        Call<SupabaseAuthResponse> call = apiService.login(new LoginRequest(email, password));

        call.enqueue(new Callback<SupabaseAuthResponse>() {
            @Override
            public void onResponse(Call<SupabaseAuthResponse> call, Response<SupabaseAuthResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    SupabaseAuthResponse authResponse = response.body();
                    String token = authResponse.getAccessToken();
                    String authUid = authResponse.getUser().getId();
                    
                    fetchUserProfile(apiService, token, authUid);
                } else {
                    isLoading.setValue(false);
                    errorMessage.setValue("Gagal login, periksa kembali kredensial Anda.");
                }
            }

            @Override
            public void onFailure(Call<SupabaseAuthResponse> call, Throwable t) {
                isLoading.setValue(false);
                errorMessage.setValue("Terjadi kesalahan jaringan: " + t.getMessage());
            }
        });
    }

    private void fetchUserProfile(ApiService apiService, String token, String userId) {
        apiService.getUserProfile("Bearer " + token, "eq." + userId).enqueue(new Callback<List<LoginResponse.UserData>>() {
            @Override
            public void onResponse(Call<List<LoginResponse.UserData>> call, Response<List<LoginResponse.UserData>> response) {
                isLoading.setValue(false);
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    LoginResponse.UserData userData = response.body().get(0);
                    
                    LoginResponse loginResponse = new LoginResponse();
                    loginResponse.setSuccess(true);
                    loginResponse.setMessage("Login Berhasil");
                    loginResponse.setToken(token);
                    loginResponse.setUser(userData);
                    
                    loginResult.setValue(loginResponse);
                } else {
                    String err = "Gagal mengambil data profil pengguna. ";
                    if (!response.isSuccessful()) {
                        err += "HTTP " + response.code();
                        try {
                            if (response.errorBody() != null) {
                                err += " " + response.errorBody().string();
                            }
                        } catch (Exception e) {}
                    } else if (response.body() == null) {
                        err += "Body null";
                    } else if (response.body().isEmpty()) {
                        err += "Data kosong (User tidak ada di tabel public.users)";
                    }
                    errorMessage.setValue(err);
                }
            }

            @Override
            public void onFailure(Call<List<LoginResponse.UserData>> call, Throwable t) {
                isLoading.setValue(false);
                errorMessage.setValue("Kesalahan mengambil profil: " + t.getMessage());
            }
        });
    }
}

