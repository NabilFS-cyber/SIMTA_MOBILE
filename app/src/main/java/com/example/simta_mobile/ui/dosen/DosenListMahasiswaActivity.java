package com.example.simta_mobile.ui.dosen;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.simta_mobile.databinding.ActivityDosenListMahasiswaBinding;
import com.example.simta_mobile.utils.SharedPrefsManager;

public class DosenListMahasiswaActivity extends AppCompatActivity {
    private ActivityDosenListMahasiswaBinding binding;
    private DosenDashboardViewModel viewModel;
    private DosenMahasiswaAdapter adapter;
    private SharedPrefsManager prefsManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDosenListMahasiswaBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        prefsManager = new SharedPrefsManager(this);
        viewModel = new ViewModelProvider(this).get(DosenDashboardViewModel.class);

        adapter = new DosenMahasiswaAdapter();
        binding.rvProposals.setAdapter(adapter);

        adapter.setOnItemClickListener(proposal -> {
            Intent intent = new Intent(this, DosenDetailActivity.class);
            intent.putExtra("PROPOSAL_ID", proposal.getId());
            intent.putExtra("STATUS", proposal.getStatus());
            intent.putExtra("JUDUL", proposal.getJudul());
            intent.putExtra("DESKRIPSI", proposal.getDeskripsi());
            intent.putExtra("NAMA_MHS", proposal.getNamaMhs());
            intent.putExtra("NIM_NIP", proposal.getNimNip());
            intent.putExtra("STATUS_SEMPRO", proposal.getStatusSempro());
            intent.putExtra("STATUS_SEMHAS", proposal.getStatusSemhas());
            intent.putExtra("STATUS_SIDANG", proposal.getStatusSidang());
            intent.putExtra("FILE_URL", proposal.getFilePath());
            startActivity(intent);
        });

        setupObservers();
    }

    @Override
    protected void onResume() {
        super.onResume();
        String token = prefsManager.getToken();
        String dsnId = prefsManager.getUserId();
        if (token != null && dsnId != null) {
            viewModel.loadProposals(token, dsnId);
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

        viewModel.getProposals().observe(this, proposals -> {
            if (proposals != null) {
                adapter.setProposals(proposals);
                if (proposals.isEmpty()) {
                    binding.tvEmpty.setVisibility(View.VISIBLE);
                    binding.rvProposals.setVisibility(View.GONE);
                } else {
                    binding.tvEmpty.setVisibility(View.GONE);
                    binding.rvProposals.setVisibility(View.VISIBLE);
                }
            }
        });
    }
}

