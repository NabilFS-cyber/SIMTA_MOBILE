package com.example.simta_mobile.ui.dosen;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.simta_mobile.data.model.BaseResponse;
import com.example.simta_mobile.data.model.GradeRequest;
import com.example.simta_mobile.databinding.ActivityDosenGradeBinding;
import com.example.simta_mobile.network.ApiService;
import com.example.simta_mobile.network.RetrofitClient;
import com.example.simta_mobile.utils.SharedPrefsManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DosenGradeActivity extends AppCompatActivity {
    private ActivityDosenGradeBinding binding;
    private int proposalId;
    private SharedPrefsManager prefsManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDosenGradeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        prefsManager = new SharedPrefsManager(this);
        proposalId = getIntent().getIntExtra("PROPOSAL_ID", -1);

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        String[] sidangs = {"seminar_proposal", "seminar_hasil", "ujian_ta"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, sidangs);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerJenisSidang.setAdapter(adapter);

        binding.btnSimpan.setOnClickListener(v -> simpanNilai());
    }

    private void simpanNilai() {
        String jenis = (String) binding.spinnerJenisSidang.getSelectedItem();
        String angkaStr = binding.etNilaiAngka.getText().toString();
        String huruf = binding.etNilaiHuruf.getText().toString();
        String komentar = binding.etKomentar.getText().toString();

        if (angkaStr.isEmpty() || huruf.isEmpty()) {
            Toast.makeText(this, "Nilai tidak boleh kosong", Toast.LENGTH_SHORT).show();
            return;
        }

        double angka = Double.parseDouble(angkaStr);
        String token = prefsManager.getToken();
        
        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        apiService.inputNilai("Bearer " + token, new GradeRequest(proposalId, jenis, angka, huruf, komentar))
            .enqueue(new Callback<BaseResponse>() {
                @Override
                public void onResponse(Call<BaseResponse> call, Response<BaseResponse> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                        Toast.makeText(DosenGradeActivity.this, "Nilai berhasil disimpan", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(DosenGradeActivity.this, "Gagal: " + (response.body() != null ? response.body().getMessage() : "Error Server"), Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onFailure(Call<BaseResponse> call, Throwable t) {
                    Toast.makeText(DosenGradeActivity.this, "Network error", Toast.LENGTH_SHORT).show();
                }
            });
    }
}

