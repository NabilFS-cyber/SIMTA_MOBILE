package com.example.simta_mobile.ui.schedule;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.simta_mobile.data.model.AddScheduleRequest;
import com.example.simta_mobile.data.model.BaseResponse;
import com.example.simta_mobile.databinding.ActivityAddScheduleBinding;
import com.example.simta_mobile.network.ApiService;
import com.example.simta_mobile.network.RetrofitClient;
import com.example.simta_mobile.utils.SharedPrefsManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddScheduleActivity extends AppCompatActivity {
    private ActivityAddScheduleBinding binding;
    private SharedPrefsManager prefsManager;
    private int proposalId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddScheduleBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        prefsManager = new SharedPrefsManager(this);
        proposalId = getIntent().getIntExtra("PROPOSAL_ID", -1);

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        binding.btnSimpan.setOnClickListener(v -> simpanJadwal());
    }

    private void simpanJadwal() {
        String jenis = binding.etJenisSidang.getText().toString();
        String tanggal = binding.etTanggal.getText().toString();
        String waktu = binding.etWaktu.getText().toString();
        String ruang = binding.etRuang.getText().toString();

        if (jenis.isEmpty() || tanggal.isEmpty() || waktu.isEmpty() || ruang.isEmpty()) {
            Toast.makeText(this, "Harap isi semua data", Toast.LENGTH_SHORT).show();
            return;
        }

        String token = prefsManager.getToken();
        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        apiService.addSchedule("Bearer " + token, new AddScheduleRequest(proposalId, tanggal, waktu, ruang, jenis))
            .enqueue(new Callback<BaseResponse>() {
                @Override
                public void onResponse(Call<BaseResponse> call, Response<BaseResponse> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                        Toast.makeText(AddScheduleActivity.this, "Jadwal berhasil disimpan!", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(AddScheduleActivity.this, "Gagal: " + (response.body() != null ? response.body().getMessage() : "Error Server"), Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onFailure(Call<BaseResponse> call, Throwable t) {
                    Toast.makeText(AddScheduleActivity.this, "Network Error", Toast.LENGTH_SHORT).show();
                }
            });
    }
}

