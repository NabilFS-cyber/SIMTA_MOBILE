package com.example.simta_mobile.ui.dosen;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.simta_mobile.databinding.ActivityDosenValidasiBinding;
import com.example.simta_mobile.utils.SharedPrefsManager;

public class DosenValidasiActivity extends AppCompatActivity {
    private ActivityDosenValidasiBinding binding;
    private DosenDashboardViewModel viewModel;
    private DosenProposalAdapter adapter;
    private SharedPrefsManager prefsManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDosenValidasiBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        prefsManager = new SharedPrefsManager(this);
        viewModel = new ViewModelProvider(this).get(DosenDashboardViewModel.class);

        adapter = new DosenProposalAdapter();
        adapter.setShowLihatButton(false);
        binding.rvProposals.setAdapter(adapter);

        adapter.setOnItemClickListener((proposal, action) -> {
            Intent intent = new Intent(this, DosenGuidanceActivity.class);
            intent.putExtra("PROPOSAL_ID", proposal.getId());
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
            }
        });
    }
}

