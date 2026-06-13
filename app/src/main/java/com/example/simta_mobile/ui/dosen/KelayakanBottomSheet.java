package com.example.simta_mobile.ui.dosen;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.simta_mobile.data.model.BaseResponse;
import com.example.simta_mobile.data.model.KelayakanTahapRequest;
import com.example.simta_mobile.databinding.BottomSheetKelayakanBinding;
import com.example.simta_mobile.network.ApiService;
import com.example.simta_mobile.network.RetrofitClient;
import com.example.simta_mobile.utils.SharedPrefsManager;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class KelayakanBottomSheet extends BottomSheetDialogFragment {
    private BottomSheetKelayakanBinding binding;
    private final int proposalId;

    public KelayakanBottomSheet(int proposalId) {
        this.proposalId = proposalId;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = BottomSheetKelayakanBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        String[] tahaps = {"sempro", "semhas", "sidang"};
        ArrayAdapter<String> tahapAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, tahaps);
        tahapAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerTahap.setAdapter(tahapAdapter);

        String[] statuses = {"layak", "tidak_layak"};
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, statuses);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerStatus.setAdapter(statusAdapter);

        binding.btnSimpan.setOnClickListener(v -> {
            String selectedTahap = (String) binding.spinnerTahap.getSelectedItem();
            String selectedStatus = (String) binding.spinnerStatus.getSelectedItem();
            updateKelayakan(selectedTahap, selectedStatus);
        });
    }

    private void updateKelayakan(String tahap, String status) {
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.btnSimpan.setEnabled(false);
        binding.btnSimpan.setText("Menyimpan...");
        SharedPrefsManager prefs = new SharedPrefsManager(requireContext());
        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        
        com.google.gson.JsonObject requestObj = new com.google.gson.JsonObject();
        requestObj.addProperty("status_" + tahap, status);
        apiService.updateKelayakanTahap("Bearer " + prefs.getToken(), "eq." + proposalId, requestObj)
            .enqueue(new Callback<BaseResponse>() {
                @Override
                public void onResponse(Call<BaseResponse> call, Response<BaseResponse> response) {
                    if (isAdded()) {
                        binding.progressBar.setVisibility(View.GONE);
                        if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                            Toast.makeText(getContext(), "Status kelayakan berhasil diubah", Toast.LENGTH_SHORT).show();
                            dismiss();
                        } else {
                            Toast.makeText(getContext(), "Gagal mengubah kelayakan", Toast.LENGTH_SHORT).show();
                            binding.btnSimpan.setEnabled(true);
                            binding.btnSimpan.setText("Simpan Kelayakan");
                        }
                    }
                }
                @Override
                public void onFailure(Call<BaseResponse> call, Throwable t) {
                    if (isAdded()) {
                        binding.progressBar.setVisibility(View.GONE);
                        Toast.makeText(getContext(), "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        binding.btnSimpan.setEnabled(true);
                        binding.btnSimpan.setText("Simpan Kelayakan");
                    }
                }
            });
    }
}

