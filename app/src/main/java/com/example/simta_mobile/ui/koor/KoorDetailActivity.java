package com.example.simta_mobile.ui.koor;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.simta_mobile.data.model.Dosen;
import com.example.simta_mobile.databinding.ActivityKoorDetailBinding;
import com.example.simta_mobile.utils.SharedPrefsManager;

import java.util.List;

public class KoorDetailActivity extends AppCompatActivity {
    private ActivityKoorDetailBinding binding;
    private KoorDetailViewModel viewModel;
    private SharedPrefsManager prefsManager;
    private int proposalId;
    private String status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityKoorDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        prefsManager = new SharedPrefsManager(this);
        viewModel = new ViewModelProvider(this).get(KoorDetailViewModel.class);

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        proposalId = getIntent().getIntExtra("PROPOSAL_ID", -1);
        status = getIntent().getStringExtra("STATUS");
        String judul = getIntent().getStringExtra("JUDUL");
        String deskripsi = getIntent().getStringExtra("DESKRIPSI");
        String nama = getIntent().getStringExtra("NAMA_MHS");
        String nim = getIntent().getStringExtra("NIM_NIP");

        binding.tvJudul.setText(judul);
        binding.tvDeskripsi.setText(deskripsi);
        binding.tvNamaMhs.setText(nama + " (" + nim + ")");
        if (status != null) {
            binding.tvStatus.setText(status.replace("_", " ").toUpperCase());
        }

        updateUIBasedOnStatus();
        setupObservers();

        String token = prefsManager.getToken();
        if ("verified_koordinator".equals(status)) {
            viewModel.loadDosen(token);
        }

        binding.btnAcc.setOnClickListener(v -> {
            viewModel.updateStatus(token, proposalId, "verified_koordinator");
        });

        binding.btnTolak.setOnClickListener(v -> {
            viewModel.updateStatus(token, proposalId, "rejected");
        });

        binding.btnSimpanDosen.setOnClickListener(v -> {
            Dosen selectedDosen = (Dosen) binding.spinnerDosen.getSelectedItem();
            if (selectedDosen != null) {
                viewModel.assignDosen(token, proposalId, selectedDosen.getId());
            } else {
                Toast.makeText(this, "Pilih dosen terlebih dahulu", Toast.LENGTH_SHORT).show();
            }
        });

        binding.btnBuatJadwal.setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(this, com.example.simta_mobile.ui.schedule.AddScheduleActivity.class);
            intent.putExtra("PROPOSAL_ID", proposalId);
            startActivity(intent);
        });
    }

    private void updateUIBasedOnStatus() {
        if ("menunggu".equals(status) || "pending".equals(status)) {
            binding.layoutVerifikasi.setVisibility(View.VISIBLE);
            binding.cardPlotDosen.setVisibility(View.GONE);
            binding.btnBuatJadwal.setVisibility(View.GONE);
        } else if ("verified_koordinator".equals(status)) {
            binding.layoutVerifikasi.setVisibility(View.GONE);
            binding.cardPlotDosen.setVisibility(View.VISIBLE);
            binding.btnBuatJadwal.setVisibility(View.GONE);
        } else if ("rejected".equals(status)) {
            binding.layoutVerifikasi.setVisibility(View.GONE);
            binding.cardPlotDosen.setVisibility(View.GONE);
            binding.btnBuatJadwal.setVisibility(View.GONE);
        } else {
            binding.layoutVerifikasi.setVisibility(View.GONE);
            binding.cardPlotDosen.setVisibility(View.GONE);
            binding.btnBuatJadwal.setVisibility(View.VISIBLE);
        }
    }

    private void setupObservers() {
        viewModel.getIsLoading().observe(this, isLoading -> {
            binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        });

        viewModel.getErrorMessage().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getSuccessMessage().observe(this, success -> {
            if (success != null) {
                Toast.makeText(this, success, Toast.LENGTH_SHORT).show();
                finish(); // Kemabali ke dashboard agar di refresh
            }
        });

        viewModel.getDosenList().observe(this, dosenList -> {
            if (dosenList != null) {
                ArrayAdapter<Dosen> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, dosenList);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                binding.spinnerDosen.setAdapter(adapter);
            }
        });
    }
}

