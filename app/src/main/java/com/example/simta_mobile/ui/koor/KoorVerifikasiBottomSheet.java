package com.example.simta_mobile.ui.koor;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.simta_mobile.data.model.BaseResponse;
import com.example.simta_mobile.data.model.UpdateStatusRequest;
import com.example.simta_mobile.databinding.BottomSheetKoorVerifikasiBinding;
import com.example.simta_mobile.network.ApiService;
import com.example.simta_mobile.network.RetrofitClient;
import com.example.simta_mobile.utils.SharedPrefsManager;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class KoorVerifikasiBottomSheet extends BottomSheetDialogFragment {

    private BottomSheetKoorVerifikasiBinding binding;
    private final int proposalId;
    private final String judulProposal;

    public KoorVerifikasiBottomSheet(int proposalId, String judulProposal) {
        this.proposalId = proposalId;
        this.judulProposal = judulProposal;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = BottomSheetKoorVerifikasiBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Change title since this is now only for rejection
        android.widget.TextView tvTitle = view.findViewById(com.example.simta_mobile.R.id.tvTitle);
        if (tvTitle != null) {
            tvTitle.setText("Tolak Proposal");
        }

        binding.tvJudulProposal.setText(judulProposal);

        binding.tilKeterangan.setVisibility(View.VISIBLE);
        
        binding.btnTolak.setText("Batal");
        binding.btnSetuju.setText("Simpan");
        binding.btnSetuju.setBackgroundTintList(android.content.res.ColorStateList.valueOf(getResources().getColor(com.example.simta_mobile.R.color.danger)));

        binding.btnSetuju.setOnClickListener(v -> {
            String ket = binding.etKeterangan.getText().toString().trim();
            if (ket.isEmpty()) {
                binding.etKeterangan.setError("Catatan tidak boleh kosong");
                binding.etKeterangan.requestFocus();
                return;
            }
            verifikasiProposal("rejected");
        });

        binding.btnTolak.setOnClickListener(v -> dismiss());
    }

    private void verifikasiProposal(String status) {
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.btnSetuju.setEnabled(false);
        binding.btnTolak.setEnabled(false);

        SharedPrefsManager prefs = new SharedPrefsManager(requireContext());
        String token = prefs.getToken();

        String keterangan = binding.etKeterangan.getText().toString().trim();
        UpdateStatusRequest request = new UpdateStatusRequest(status, keterangan.isEmpty() ? null : keterangan);

        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        apiService.updateProposalStatus("Bearer " + token, "eq." + proposalId, request).enqueue(new Callback<BaseResponse>() {
            @Override
            public void onResponse(Call<BaseResponse> call, Response<BaseResponse> response) {
                if (isAdded()) {
                    binding.progressBar.setVisibility(View.GONE);
                    if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                        Toast.makeText(getContext(), "Verifikasi berhasil disimpan", Toast.LENGTH_SHORT).show();
                        if (getActivity() instanceof KoorVerifikasiActivity) {
                            ((KoorVerifikasiActivity) getActivity()).onResume(); // Reload data
                        }
                        dismiss();
                    } else {
                        String errMsg = "";
                        try { if (response.errorBody() != null) errMsg = response.errorBody().string(); } catch(Exception e){}
                        Toast.makeText(getContext(), "Gagal: " + response.code() + " " + errMsg, Toast.LENGTH_LONG).show();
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

