package com.example.simta_mobile.ui.koor;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.simta_mobile.data.model.AssignDosenRequest;
import com.example.simta_mobile.data.model.BaseResponse;
import com.example.simta_mobile.data.model.Dosen;
import com.example.simta_mobile.data.model.DosenListResponse;
import com.example.simta_mobile.data.model.Proposal;
import com.example.simta_mobile.databinding.ActivityKoorPlottingBinding;
import com.example.simta_mobile.network.ApiService;
import com.example.simta_mobile.network.RetrofitClient;
import com.example.simta_mobile.utils.SharedPrefsManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class KoorPlottingActivity extends AppCompatActivity {
    private ActivityKoorPlottingBinding binding;
    private KoorDashboardViewModel viewModel;
    private KoorPlottingAdapter adapter;
    private SharedPrefsManager prefsManager;
    private List<Dosen> dosenList = new ArrayList<>();
    private List<Proposal> proposalList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityKoorPlottingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        if (binding.toolbar != null) {
            binding.toolbar.setNavigationOnClickListener(v -> finish());
        }

        prefsManager = new SharedPrefsManager(this);
        viewModel = new ViewModelProvider(this).get(KoorDashboardViewModel.class);

        adapter = new KoorPlottingAdapter();
        if (binding.rvProposals != null) {
            binding.rvProposals.setAdapter(adapter);
        }

        adapter.setOnPlottingListener((proposal, selectedDosen) -> {
            simpanPlotting(proposal.getId(), selectedDosen.getId());
        });

        setupObservers();
    }

    @Override
    protected void onResume() {
        super.onResume();
        String token = prefsManager.getToken();
        if (token != null) {
            loadDaftarDosen(token);
        }
    }

    private void loadDaftarDosen(String token) {
        if (binding.progressBar != null) binding.progressBar.setVisibility(View.VISIBLE);
        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        apiService.getDaftarDosen("Bearer " + token).enqueue(new Callback<java.util.List<Dosen>>() {
            @Override
            public void onResponse(Call<java.util.List<Dosen>> call, Response<java.util.List<Dosen>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    dosenList = new ArrayList<>();
                    Dosen emptyDosen = new Dosen(null, "-- Belum Ada Pembimbing --");
                    dosenList.add(emptyDosen);
                    dosenList.addAll(response.body());
                    viewModel.loadProposals(token);
                } else {
                    if (binding.progressBar != null) binding.progressBar.setVisibility(View.GONE);
                    Toast.makeText(KoorPlottingActivity.this, "Gagal memuat daftar dosen", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<java.util.List<Dosen>> call, Throwable t) {
                if (binding.progressBar != null) binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(KoorPlottingActivity.this, "Kesalahan jaringan: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupObservers() {
        viewModel.getIsLoading().observe(this, isLoading -> {
            if (binding.progressBar != null) {
                binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            }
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
                for (Proposal p : proposals) {
                    String mhsId = p.getMhsId();
                    if (mhsId != null && !seenMhsIds.contains(mhsId)) {
                        seenMhsIds.add(mhsId);
                        
                        if (!"proposal_submitted".equals(p.getStatus()) && !"pending".equals(p.getStatus())) {
                            if ("rejected".equals(p.getStatus())) {
                                if (p.getDsnId() != null) {
                                    pendingProposals.add(p);
                                }
                            } else {
                                pendingProposals.add(p);
                            }
                        }
                    }
                }
                proposalList = pendingProposals;
                adapter.setData(proposalList, dosenList);
                
                if (binding.tvEmpty != null) {
                    binding.tvEmpty.setVisibility(pendingProposals.isEmpty() ? View.VISIBLE : View.GONE);
                }
            }
        });
    }

    private void simpanPlotting(int proposalId, String dosenId) {
        if (binding.progressBar != null) binding.progressBar.setVisibility(View.VISIBLE);
        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        
        com.google.gson.JsonObject jsonObject = new com.google.gson.JsonObject();
        if (dosenId == null) {
            jsonObject.add("dsn_id", com.google.gson.JsonNull.INSTANCE);
        } else {
            jsonObject.addProperty("dsn_id", dosenId);
            jsonObject.addProperty("status", "verified_koordinator");
        }

        apiService.assignDosenJson("Bearer " + prefsManager.getToken(), "eq." + proposalId, jsonObject).enqueue(new Callback<BaseResponse>() {
            @Override
            public void onResponse(Call<BaseResponse> call, Response<BaseResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(KoorPlottingActivity.this, "Plotting berhasil disimpan", Toast.LENGTH_SHORT).show();
                    prefsManager.savePlottedProposal(proposalId);
                    onResume(); // Reload data
                } else {
                    if (binding.progressBar != null) binding.progressBar.setVisibility(View.GONE);
                    String errMsg = "";
                    try { if (response.errorBody() != null) errMsg = response.errorBody().string(); } catch(Exception e){}
                    Toast.makeText(KoorPlottingActivity.this, "Gagal: " + response.code() + " " + errMsg, Toast.LENGTH_LONG).show();
                    adapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onFailure(Call<BaseResponse> call, Throwable t) {
                if (binding.progressBar != null) binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(KoorPlottingActivity.this, "Kesalahan jaringan: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                adapter.notifyDataSetChanged();
            }
        });
    }
}

