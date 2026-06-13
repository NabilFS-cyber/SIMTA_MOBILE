package com.example.simta_mobile.ui.dosen;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.simta_mobile.data.model.BaseResponse;
import com.example.simta_mobile.data.model.GuidanceResponse;
import com.example.simta_mobile.data.model.ValidateGuidanceRequest;
import com.example.simta_mobile.databinding.ActivityDosenGuidanceBinding;
import com.example.simta_mobile.network.ApiService;
import com.example.simta_mobile.network.RetrofitClient;
import com.example.simta_mobile.utils.SharedPrefsManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DosenGuidanceActivity extends AppCompatActivity {
    private ActivityDosenGuidanceBinding binding;
    private DosenGuidanceAdapter adapter;
    private SharedPrefsManager prefsManager;
    private int proposalId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDosenGuidanceBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        prefsManager = new SharedPrefsManager(this);
        proposalId = getIntent().getIntExtra("PROPOSAL_ID", -1);

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        adapter = new DosenGuidanceAdapter((logId, action) -> {
            if ("validasi".equals(action)) {
                ValidasiBottomSheet bottomSheet = new ValidasiBottomSheet(logId);
                bottomSheet.show(getSupportFragmentManager(), "ValidasiBottomSheet");
            }
        });
        binding.rvGuidance.setAdapter(adapter);

        loadLogs();
    }

    public void loadLogs() {
        binding.progressBar.setVisibility(View.VISIBLE);
        String token = prefsManager.getToken();
        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        apiService.getGuidanceLogs("Bearer " + token, "eq." + proposalId).enqueue(new Callback<GuidanceResponse>() {
            @Override
            public void onResponse(Call<GuidanceResponse> call, Response<GuidanceResponse> response) {
                binding.progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().isSuccess()) {
                        java.util.List<com.example.simta_mobile.data.model.GuidanceLog> logs = response.body().getData();
                        adapter.setLogs(logs);
                        if (logs == null || logs.isEmpty()) {
                            binding.llEmptyState.setVisibility(View.VISIBLE);
                            binding.rvGuidance.setVisibility(View.GONE);
                        } else {
                            binding.llEmptyState.setVisibility(View.GONE);
                            binding.rvGuidance.setVisibility(View.VISIBLE);
                        }
                    }
                }
            }

            @Override
            public void onFailure(Call<GuidanceResponse> call, Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(DosenGuidanceActivity.this, "Network Error", Toast.LENGTH_SHORT).show();
            }
        });
    }
}

