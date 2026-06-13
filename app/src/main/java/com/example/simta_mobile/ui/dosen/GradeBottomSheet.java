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
import com.example.simta_mobile.data.model.GradeRequest;
import com.example.simta_mobile.data.model.GradeListResponse;
import com.example.simta_mobile.databinding.BottomSheetGradeBinding;
import com.example.simta_mobile.network.ApiService;
import com.example.simta_mobile.network.RetrofitClient;
import com.example.simta_mobile.utils.SharedPrefsManager;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class GradeBottomSheet extends BottomSheetDialogFragment {
    private BottomSheetGradeBinding binding;
    private final int proposalId;
    private java.util.Map<String, com.example.simta_mobile.data.model.Grade> existingGrades = new java.util.HashMap<>();

    public GradeBottomSheet(int proposalId) {
        this.proposalId = proposalId;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = BottomSheetGradeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        String[] sidangs = {"seminar_proposal", "seminar_hasil", "ujian_ta"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, sidangs);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerJenisSidang.setAdapter(adapter);

        binding.spinnerJenisSidang.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                updateFormVisibility();
            }
            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });

        binding.btnSimpan.setOnClickListener(v -> simpanNilai());
        
        fetchGrades();
    }

    private void fetchGrades() {
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.llForm.setVisibility(View.GONE);
        
        SharedPrefsManager prefs = new SharedPrefsManager(requireContext());
        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        
        apiService.getAllGrades("Bearer " + prefs.getToken(), "eq." + proposalId)
            .enqueue(new Callback<GradeListResponse>() {
                @Override
                public void onResponse(Call<GradeListResponse> call, Response<GradeListResponse> response) {
                    if (isAdded()) {
                        binding.progressBar.setVisibility(View.GONE);
                        if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                            if (response.body().getData() != null) {
                                for (com.example.simta_mobile.data.model.Grade g : response.body().getData()) {
                                    existingGrades.put(g.getJenisSidang(), g);
                                }
                            }
                        }
                        updateFormVisibility();
                    }
                }

                @Override
                public void onFailure(Call<GradeListResponse> call, Throwable t) {
                    if (isAdded()) {
                        binding.progressBar.setVisibility(View.GONE);
                        updateFormVisibility();
                    }
                }
            });
    }

    private void updateFormVisibility() {
        if (!isAdded()) return;
        String jenis = (String) binding.spinnerJenisSidang.getSelectedItem();
        com.example.simta_mobile.data.model.Grade grade = existingGrades.get(jenis);
        
        if (grade != null) {
            binding.llForm.setVisibility(View.GONE);
            binding.llSudahDinilai.setVisibility(View.VISIBLE);
            binding.tvNilaiInfo.setText(String.format("Nilai Angka: %.2f\nNilai Huruf: %s\nKomentar: %s", 
                grade.getNilaiAngka(), grade.getNilaiHuruf(), grade.getKomentar() != null ? grade.getKomentar() : "-"));
        } else {
            binding.llForm.setVisibility(View.VISIBLE);
            binding.llSudahDinilai.setVisibility(View.GONE);
        }
    }

    private void simpanNilai() {
        String jenis = (String) binding.spinnerJenisSidang.getSelectedItem();
        String angkaStr = binding.etNilaiAngka.getText().toString();
        String huruf = binding.etNilaiHuruf.getText().toString();
        String komentar = binding.etKomentar.getText().toString();

        boolean hasError = false;
        
        if (angkaStr.isEmpty()) {
            binding.tilNilaiAngka.setError("Nilai angka wajib diisi");
            hasError = true;
        } else {
            try {
                double val = Double.parseDouble(angkaStr);
                if (val < 0 || val > 100) {
                    binding.tilNilaiAngka.setError("Nilai harus antara 0 - 100");
                    hasError = true;
                } else {
                    binding.tilNilaiAngka.setError(null);
                }
            } catch (NumberFormatException e) {
                binding.tilNilaiAngka.setError("Format angka tidak valid");
                hasError = true;
            }
        }

        if (huruf.isEmpty()) {
            binding.tilNilaiHuruf.setError("Nilai huruf wajib diisi");
            hasError = true;
        } else if (!huruf.matches("^[A-Ea-e]$")) {
            binding.tilNilaiHuruf.setError("Harus A, B, C, D, atau E");
            hasError = true;
        } else {
            binding.tilNilaiHuruf.setError(null);
        }

        if (hasError) return;

        binding.progressBar.setVisibility(View.VISIBLE);
        binding.btnSimpan.setEnabled(false);
        binding.btnSimpan.setText("Menyimpan...");
        
        double angka = Double.parseDouble(angkaStr);
        SharedPrefsManager prefs = new SharedPrefsManager(requireContext());
        
        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        apiService.inputNilai("Bearer " + prefs.getToken(), new GradeRequest(proposalId, jenis, angka, huruf, komentar))
            .enqueue(new Callback<BaseResponse>() {
                @Override
                public void onResponse(Call<BaseResponse> call, Response<BaseResponse> response) {
                    if (isAdded()) {
                        binding.progressBar.setVisibility(View.GONE);
                        if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                            Toast.makeText(getContext(), "Nilai berhasil disimpan", Toast.LENGTH_SHORT).show();
                            dismiss();
                        } else {
                            Toast.makeText(getContext(), "Gagal menyimpan nilai", Toast.LENGTH_SHORT).show();
                            binding.btnSimpan.setEnabled(true);
                            binding.btnSimpan.setText("Simpan Nilai");
                        }
                    }
                }
                @Override
                public void onFailure(Call<BaseResponse> call, Throwable t) {
                    if (isAdded()) {
                        binding.progressBar.setVisibility(View.GONE);
                        Toast.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        binding.btnSimpan.setEnabled(true);
                        binding.btnSimpan.setText("Simpan Nilai");
                    }
                }
            });
    }
}

