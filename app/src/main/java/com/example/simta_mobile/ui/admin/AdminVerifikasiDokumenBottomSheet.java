package com.example.simta_mobile.ui.admin;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.simta_mobile.data.model.BaseResponse;
import com.example.simta_mobile.data.model.VerifyDocumentRequest;
import com.example.simta_mobile.databinding.BottomSheetAdminVerifikasiDokumenBinding;
import com.example.simta_mobile.network.ApiService;
import com.example.simta_mobile.network.RetrofitClient;
import com.example.simta_mobile.utils.SharedPrefsManager;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminVerifikasiDokumenBottomSheet extends BottomSheetDialogFragment {

    private BottomSheetAdminVerifikasiDokumenBinding binding;
    private final int documentId;
    private final String judulDokumen;

    private final int proposalId;

    public AdminVerifikasiDokumenBottomSheet(int documentId, String judulDokumen, int proposalId) {
        this.documentId = documentId;
        this.judulDokumen = judulDokumen;
        this.proposalId = proposalId;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = BottomSheetAdminVerifikasiDokumenBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.tvJudulDokumen.setText(judulDokumen != null ? judulDokumen : "Tanpa Judul");

        binding.btnSetuju.setOnClickListener(v -> verifikasiDokumen("terverifikasi"));
        binding.btnTolak.setOnClickListener(v -> verifikasiDokumen("ditolak"));
    }

    private void verifikasiDokumen(String status) {
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.btnSetuju.setEnabled(false);
        binding.btnTolak.setEnabled(false);

        SharedPrefsManager prefs = new SharedPrefsManager(requireContext());
        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);

        apiService.verifyDocument("Bearer " + prefs.getToken(), "eq." + documentId, new VerifyDocumentRequest(status))
            .enqueue(new Callback<BaseResponse>() {
                @Override
                public void onResponse(Call<BaseResponse> call, Response<BaseResponse> response) {
                    if (isAdded()) {
                        if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                            if ("terverifikasi".equals(status) && proposalId != -1) {
                                // Update proposal status to completed
                                apiService.updateProposalStatus("Bearer " + prefs.getToken(), "eq." + proposalId, new com.example.simta_mobile.data.model.UpdateStatusRequest("completed"))
                                    .enqueue(new Callback<BaseResponse>() {
                                        @Override
                                        public void onResponse(Call<BaseResponse> call, Response<BaseResponse> response) {
                                            finishSuccess(status);
                                        }
                                        @Override
                                        public void onFailure(Call<BaseResponse> call, Throwable t) {
                                            finishSuccess(status); // Even if proposal update fails, document verification succeeded
                                        }
                                    });
                            } else {
                                finishSuccess(status);
                            }
                        } else {
                            binding.progressBar.setVisibility(View.GONE);
                            Toast.makeText(getContext(), "Gagal mengubah status dokumen", Toast.LENGTH_SHORT).show();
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

    private void finishSuccess(String status) {
        binding.progressBar.setVisibility(View.GONE);
        Toast.makeText(getContext(), "Dokumen berhasil " + status, Toast.LENGTH_SHORT).show();
        if (getActivity() instanceof AdminMonitoringDokumenActivity) {
            ((AdminMonitoringDokumenActivity) getActivity()).onResume();
        }
        dismiss();
    }
}

