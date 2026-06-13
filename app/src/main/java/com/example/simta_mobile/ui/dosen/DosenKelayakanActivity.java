package com.example.simta_mobile.ui.dosen;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.simta_mobile.data.model.BaseResponse;
import com.example.simta_mobile.data.model.KelayakanTahapRequest;
import com.example.simta_mobile.databinding.ActivityDosenKelayakanBinding;
import com.example.simta_mobile.network.ApiService;
import com.example.simta_mobile.network.RetrofitClient;
import com.example.simta_mobile.utils.SharedPrefsManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DosenKelayakanActivity extends AppCompatActivity {
    private ActivityDosenKelayakanBinding binding;
    private int proposalId;
    private SharedPrefsManager prefsManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDosenKelayakanBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        prefsManager = new SharedPrefsManager(this);
        proposalId = getIntent().getIntExtra("PROPOSAL_ID", -1);

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        // Inisialisasi Spinner
        String[] tahaps = {"sempro", "semhas", "sidang"};
        ArrayAdapter<String> tahapAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, tahaps);
        tahapAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerTahap.setAdapter(tahapAdapter);

        String[] statuses = {"layak", "tidak_layak"};
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, statuses);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerStatus.setAdapter(statusAdapter);

        binding.btnSimpan.setOnClickListener(v -> {
            String selectedTahap = (String) binding.spinnerTahap.getSelectedItem();
            String selectedStatus = (String) binding.spinnerStatus.getSelectedItem();
            
            updateKelayakan(selectedTahap, selectedStatus);
        });
    }

    private void updateKelayakan(String tahap, String status) {
        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        String token = prefsManager.getToken();
        com.google.gson.JsonObject requestObj = new com.google.gson.JsonObject();
        requestObj.addProperty("status_" + tahap, status);
        apiService.updateKelayakanTahap("Bearer " + token, "eq." + proposalId, requestObj)
            .enqueue(new Callback<BaseResponse>() {
                @Override
                public void onResponse(Call<BaseResponse> call, Response<BaseResponse> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                        Toast.makeText(DosenKelayakanActivity.this, "Status kelayakan berhasil diubah", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(DosenKelayakanActivity.this, "Gagal: " + (response.body() != null ? response.body().getMessage() : "Error Server"), Toast.LENGTH_LONG).show();
                    }
                }
                @Override
                public void onFailure(Call<BaseResponse> call, Throwable t) {
                    Toast.makeText(DosenKelayakanActivity.this, "Network Error", Toast.LENGTH_SHORT).show();
                }
            });
    }
}


