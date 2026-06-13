package com.example.simta_mobile.ui.koor;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.simta_mobile.data.model.Proposal;
import com.example.simta_mobile.databinding.ActivityKoorVerifikasiBinding;
import com.example.simta_mobile.utils.SharedPrefsManager;

import java.util.ArrayList;
import java.util.List;

public class KoorVerifikasiActivity extends AppCompatActivity {
    private ActivityKoorVerifikasiBinding binding;
    private KoorDashboardViewModel viewModel;
    private KoorProposalAdapter adapter;
    private SharedPrefsManager prefsManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityKoorVerifikasiBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        prefsManager = new SharedPrefsManager(this);
        viewModel = new ViewModelProvider(this).get(KoorDashboardViewModel.class);

        adapter = new KoorProposalAdapter();
        binding.rvProposals.setAdapter(adapter);

        adapter.setOnItemClickListener((proposal, action) -> {
            if ("approve".equals(action)) {
                verifikasiProposal(proposal.getId(), "verified_koordinator");
            } else if ("reject".equals(action)) {
                KoorVerifikasiBottomSheet bottomSheet = new KoorVerifikasiBottomSheet(proposal.getId(), proposal.getJudul());
                bottomSheet.show(getSupportFragmentManager(), "KoorVerifikasiBottomSheet");
            }
        });

        setupObservers();
    }

    private void verifikasiProposal(int proposalId, String status) {
        binding.progressBar.setVisibility(View.VISIBLE);
        String token = prefsManager.getToken();
        com.example.simta_mobile.network.ApiService apiService = com.example.simta_mobile.network.RetrofitClient.getClient().create(com.example.simta_mobile.network.ApiService.class);
        apiService.updateProposalStatus("Bearer " + token, "eq." + proposalId, new com.example.simta_mobile.data.model.UpdateStatusRequest(status, null))
            .enqueue(new retrofit2.Callback<com.example.simta_mobile.data.model.BaseResponse>() {
                @Override
                public void onResponse(retrofit2.Call<com.example.simta_mobile.data.model.BaseResponse> call, retrofit2.Response<com.example.simta_mobile.data.model.BaseResponse> response) {
                    binding.progressBar.setVisibility(View.GONE);
                    if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                        Toast.makeText(KoorVerifikasiActivity.this, "Verifikasi berhasil disimpan", Toast.LENGTH_SHORT).show();
                        onResume(); // Reload data
                    } else {
                        Toast.makeText(KoorVerifikasiActivity.this, "Gagal mengubah status", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(retrofit2.Call<com.example.simta_mobile.data.model.BaseResponse> call, Throwable t) {
                    binding.progressBar.setVisibility(View.GONE);
                    Toast.makeText(KoorVerifikasiActivity.this, "Kesalahan jaringan: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
    }

    @Override
    protected void onResume() {
        super.onResume();
        String token = prefsManager.getToken();
        if (token != null) {
            viewModel.loadProposals(token);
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
                List<Proposal> pendingProposals = new ArrayList<>();
                java.util.Set<String> seenMhsIds = new java.util.HashSet<>();
                
                if (proposals != null) {
                    for (Proposal p : proposals) {
                        String mhsId = p.getMhsId();
                        if (mhsId != null && !seenMhsIds.contains(mhsId)) {
                            seenMhsIds.add(mhsId);
                            pendingProposals.add(p);
                        }
                    }
                }
                adapter.setProposals(pendingProposals);
                if (pendingProposals.isEmpty()) {
                    binding.llEmptyState.setVisibility(View.VISIBLE);
                    binding.rvProposals.setVisibility(View.GONE);
                } else {
                    binding.llEmptyState.setVisibility(View.GONE);
                    binding.rvProposals.setVisibility(View.VISIBLE);
                }
            }
        });
    }
}

