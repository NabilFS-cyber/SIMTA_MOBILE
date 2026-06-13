package com.example.simta_mobile.ui.dosen;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.simta_mobile.data.model.Proposal;
import com.example.simta_mobile.databinding.ActivityDosenReviewBinding;
import com.example.simta_mobile.utils.SharedPrefsManager;

import java.util.ArrayList;
import java.util.List;

public class DosenReviewActivity extends AppCompatActivity {
    private ActivityDosenReviewBinding binding;
    private DosenDashboardViewModel viewModel;
    private DosenProposalAdapter adapter;
    private SharedPrefsManager prefsManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDosenReviewBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        prefsManager = new SharedPrefsManager(this);
        viewModel = new ViewModelProvider(this).get(DosenDashboardViewModel.class);

        adapter = new DosenProposalAdapter();
        binding.rvProposals.setAdapter(adapter);

        adapter.setOnItemClickListener((proposal, action) -> {
            if ("verified_koordinator".equals(proposal.getStatus()) || "pending".equals(proposal.getStatus())) {
                if ("approve".equals(action)) {
                    reviewProposal(proposal.getId(), "approved_dosen");
                } else if ("reject".equals(action)) {
                    ReviewProposalBottomSheet bottomSheet = new ReviewProposalBottomSheet(proposal.getId(), proposal.getJudul());
                    bottomSheet.show(getSupportFragmentManager(), "ReviewBottomSheet");
                }
            } else {
                Toast.makeText(this, "Proposal ini sudah direview", Toast.LENGTH_SHORT).show();
            }
        });

        setupObservers();
    }

    private void reviewProposal(int proposalId, String status) {
        binding.progressBar.setVisibility(View.VISIBLE);
        String token = prefsManager.getToken();
        com.example.simta_mobile.network.ApiService apiService = com.example.simta_mobile.network.RetrofitClient.getClient().create(com.example.simta_mobile.network.ApiService.class);
        apiService.updateProposalStatus("Bearer " + token, "eq." + proposalId, new com.example.simta_mobile.data.model.UpdateStatusRequest(status, null))
            .enqueue(new retrofit2.Callback<com.example.simta_mobile.data.model.BaseResponse>() {
                @Override
                public void onResponse(retrofit2.Call<com.example.simta_mobile.data.model.BaseResponse> call, retrofit2.Response<com.example.simta_mobile.data.model.BaseResponse> response) {
                    binding.progressBar.setVisibility(View.GONE);
                    if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                        Toast.makeText(DosenReviewActivity.this, "Review berhasil disimpan", Toast.LENGTH_SHORT).show();
                        onResume(); // Reload data
                    } else {
                        Toast.makeText(DosenReviewActivity.this, "Gagal mengubah status", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(retrofit2.Call<com.example.simta_mobile.data.model.BaseResponse> call, Throwable t) {
                    binding.progressBar.setVisibility(View.GONE);
                    Toast.makeText(DosenReviewActivity.this, "Kesalahan jaringan: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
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


