package com.example.simta_mobile.ui.dosen;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.simta_mobile.data.model.BaseResponse;
import com.example.simta_mobile.data.model.ValidateGuidanceRequest;
import com.example.simta_mobile.databinding.BottomSheetValidasiBinding;
import com.example.simta_mobile.network.ApiService;
import com.example.simta_mobile.network.RetrofitClient;
import com.example.simta_mobile.utils.SharedPrefsManager;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ValidasiBottomSheet extends BottomSheetDialogFragment {

    private BottomSheetValidasiBinding binding;
    private final int logId;

    public ValidasiBottomSheet(int logId) {
        this.logId = logId;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = BottomSheetValidasiBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        String[] options = {"Diterima / ACC", "Kurang / Harus Revisi"};
        android.widget.ArrayAdapter<String> adapter = new android.widget.ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_dropdown_item,
                options
        );
        binding.spinnerStatus.setAdapter(adapter);

        binding.btnSetuju.setOnClickListener(v -> {
            int selectedPos = binding.spinnerStatus.getSelectedItemPosition();
            String statusRevisi = (selectedPos == 0) ? "acc" : "revisi";
            submitValidasi("divalidasi", statusRevisi);
        });
        
        binding.btnTolak.setOnClickListener(v -> dismiss());
    }

    private void submitValidasi(String statusValidasi, String statusRevisi) {
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.btnSetuju.setEnabled(false);
        binding.btnTolak.setEnabled(false);

        SharedPrefsManager prefs = new SharedPrefsManager(requireContext());
        String token = prefs.getToken();

        String catatanDosen = binding.etCatatanDosen.getText().toString().trim();
        if (catatanDosen.isEmpty()) {
            catatanDosen = null;
        }

        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        apiService.validateGuidanceLog("Bearer " + token, "eq." + logId, new ValidateGuidanceRequest(statusValidasi, statusRevisi, catatanDosen)).enqueue(new Callback<BaseResponse>() {
            @Override
            public void onResponse(Call<BaseResponse> call, Response<BaseResponse> response) {
                if (isAdded()) {
                    binding.progressBar.setVisibility(View.GONE);
                    if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                        Toast.makeText(getContext(), "Validasi berhasil disimpan", Toast.LENGTH_SHORT).show();
                        if (getActivity() instanceof DosenGuidanceActivity) {
                            ((DosenGuidanceActivity) getActivity()).loadLogs();
                        }
                        dismiss();
                    } else {
                        Toast.makeText(getContext(), "Gagal menyimpan validasi", Toast.LENGTH_SHORT).show();
                        binding.btnSetuju.setEnabled(true);
                        binding.btnTolak.setEnabled(true);
                    }
                }
            }

            @Override
            public void onFailure(Call<BaseResponse> call, Throwable t) {
                if (isAdded()) {
                    binding.progressBar.setVisibility(View.GONE);
                    binding.btnSetuju.setEnabled(true);
                    binding.btnTolak.setEnabled(true);
                    Toast.makeText(getContext(), "Kesalahan jaringan: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}

