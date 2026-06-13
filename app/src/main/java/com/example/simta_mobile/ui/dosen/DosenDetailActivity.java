package com.example.simta_mobile.ui.dosen;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;
import com.example.simta_mobile.utils.SweetAlertUtils;

import androidx.appcompat.app.AppCompatActivity;

import com.example.simta_mobile.data.model.BaseResponse;
import com.example.simta_mobile.data.model.GradeRequest;
import com.example.simta_mobile.data.model.KelayakanTahapRequest;
import com.example.simta_mobile.databinding.ActivityDosenDetailBinding;
import com.example.simta_mobile.network.ApiService;
import com.example.simta_mobile.network.RetrofitClient;
import com.example.simta_mobile.utils.SharedPrefsManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.util.List;
import java.util.ArrayList;

public class DosenDetailActivity extends AppCompatActivity {
    private ActivityDosenDetailBinding binding;
    private int proposalId;
    private SharedPrefsManager prefs;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDosenDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbar.setNavigationOnClickListener(v -> finish());
        
        prefs = new SharedPrefsManager(this);
        apiService = RetrofitClient.getClient().create(ApiService.class);

        proposalId = getIntent().getIntExtra("PROPOSAL_ID", -1);
        String status = getIntent().getStringExtra("STATUS");
        String judul = getIntent().getStringExtra("JUDUL");
        String deskripsi = getIntent().getStringExtra("DESKRIPSI");
        String nama = getIntent().getStringExtra("NAMA_MHS");
        String nim = getIntent().getStringExtra("NIM_NIP");

        binding.tvJudul.setText(judul != null ? judul : "-");
        if (deskripsi != null) {
            if (deskripsi.contains("📌 Usulan Dosen Pembimbing:")) {
                String[] parts = deskripsi.split("\n\n", 2);
                deskripsi = parts.length > 1 ? parts[1] : "";
            } else if (deskripsi.contains("Saran Dosen Pembimbing:")) {
                String[] parts = deskripsi.split("\n\n", 2);
                deskripsi = parts.length > 1 ? parts[1] : "";
            }
        }
        binding.tvDeskripsi.setText(deskripsi != null && !deskripsi.isEmpty() ? deskripsi : "Tidak ada deskripsi");
        binding.tvNamaMhs.setText((nama != null ? nama : "Unknown") + " (" + (nim != null ? nim : "-") + ")");
        if (status != null) {
            binding.tvStatus.setText(status.replace("_", " ").toUpperCase());
        }

        statusSempro = getIntent().getStringExtra("STATUS_SEMPRO");
        statusSemhas = getIntent().getStringExtra("STATUS_SEMHAS");
        statusSidang = getIntent().getStringExtra("STATUS_SIDANG");

        String fileUrl = getIntent().getStringExtra("FILE_URL");

        binding.btnLihatProposal.setOnClickListener(v -> {
            if (fileUrl != null && !fileUrl.isEmpty()) {
                String fullUrl = com.example.simta_mobile.network.RetrofitClient.SUPABASE_URL + "/storage/v1/object/public/dokumen_simta/" + fileUrl;
                android.widget.Toast.makeText(this, "Membuka berkas...", android.widget.Toast.LENGTH_SHORT).show();
                
                java.util.concurrent.Executors.newSingleThreadExecutor().execute(() -> {
                    try {
                        java.net.URL url = new java.net.URL(fullUrl);
                        java.net.HttpURLConnection connection = (java.net.HttpURLConnection) url.openConnection();
                        connection.connect();
                        
                        if (connection.getResponseCode() != java.net.HttpURLConnection.HTTP_OK) {
                            throw new Exception("HTTP error code: " + connection.getResponseCode());
                        }
                        
                        java.io.File file = new java.io.File(getCacheDir(), "Proposal_" + proposalId + ".pdf");
                        java.io.InputStream input = new java.io.BufferedInputStream(connection.getInputStream());
                        java.io.OutputStream output = new java.io.FileOutputStream(file);
                        
                        byte data[] = new byte[1024];
                        int count;
                        while ((count = input.read(data)) != -1) {
                            output.write(data, 0, count);
                        }
                        output.flush();
                        output.close();
                        input.close();
                        
                        new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                            try {
                                android.net.Uri uri = androidx.core.content.FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", file);
                                android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_VIEW);
                                intent.setDataAndType(uri, "application/pdf");
                                intent.addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION);
                                startActivity(intent);
                            } catch (Exception e) {
                                android.widget.Toast.makeText(this, "Gagal membuka PDF", android.widget.Toast.LENGTH_SHORT).show();
                            }
                        });
                    } catch (Exception e) {
                        String errMsg = e.getMessage();
                        new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                            android.widget.Toast.makeText(this, "Gagal mengunduh: " + errMsg, android.widget.Toast.LENGTH_LONG).show();
                        });
                    }
                });
            } else {
                Toast.makeText(this, "File proposal tidak tersedia", Toast.LENGTH_SHORT).show();
            }
        });

        setupKelayakanForm();
        setupPenilaianForm();
        loadSchedulesAndGrades();
    }

    private boolean hasSemproSchedule = false;
    private boolean hasSemhasSchedule = false;
    private boolean hasSidangSchedule = false;
    private boolean hasSemproGrade = false;
    private boolean hasSemhasGrade = false;
    private boolean hasSidangGrade = false;
    private boolean hasValidatedGuidance = false;
    private java.util.Map<String, com.google.gson.JsonObject> existingGrades = new java.util.HashMap<>();

    private void loadSchedulesAndGrades() {
        binding.progressBar.setVisibility(View.VISIBLE);
        apiService.getSchedules("Bearer " + prefs.getToken(), "eq." + proposalId).enqueue(new Callback<com.example.simta_mobile.data.model.ScheduleResponse>() {
            @Override
            public void onResponse(Call<com.example.simta_mobile.data.model.ScheduleResponse> call, Response<com.example.simta_mobile.data.model.ScheduleResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    for (com.example.simta_mobile.data.model.Schedule schedule : response.body().getData()) {
                        if ("seminar_proposal".equals(schedule.getJenisSidang())) hasSemproSchedule = true;
                        if ("seminar_hasil".equals(schedule.getJenisSidang())) hasSemhasSchedule = true;
                        if ("ujian_ta".equals(schedule.getJenisSidang())) hasSidangSchedule = true;
                    }
                }
                loadGrades();
            }
            @Override
            public void onFailure(Call<com.example.simta_mobile.data.model.ScheduleResponse> call, Throwable t) {
                loadGrades();
            }
        });
    }

    private void loadGrades() {
        apiService.getGrades("Bearer " + prefs.getToken(), "eq." + proposalId, null).enqueue(new Callback<com.google.gson.JsonObject>() {
            @Override
            public void onResponse(Call<com.google.gson.JsonObject> call, Response<com.google.gson.JsonObject> response) {
                binding.progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    com.google.gson.JsonArray data = response.body().getAsJsonArray("data");
                    if (data != null) {
                        for (int i = 0; i < data.size(); i++) {
                            com.google.gson.JsonObject grade = data.get(i).getAsJsonObject();
                            String jenis = grade.get("jenis_sidang").getAsString();
                            existingGrades.put(jenis, grade);
                            if ("seminar_proposal".equals(jenis)) hasSemproGrade = true;
                            if ("seminar_hasil".equals(jenis)) hasSemhasGrade = true;
                            if ("ujian_ta".equals(jenis)) hasSidangGrade = true;
                        }
                    }
                }
                updatePenilaianSpinner();
                loadGuidanceLogs();
            }
            @Override
            public void onFailure(Call<com.google.gson.JsonObject> call, Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
                updatePenilaianSpinner();
                loadGuidanceLogs();
            }
        });
    }

    private void updatePenilaianSpinner() {
        List<String> options = new ArrayList<>();
        options.add("-- Pilih Jenis Sidang --");
        
        if (hasSemproSchedule) {
            options.add("Seminar Proposal");
        } else {
            options.add("Seminar Proposal (Belum Dijadwalkan Koordinator)");
        }
        
        if (hasSemhasSchedule) {
            options.add("Seminar Hasil");
        } else {
            options.add("Seminar Hasil (Belum Dijadwalkan Koordinator)");
        }
        
        if (hasSidangSchedule) {
            options.add("Sidang Akhir");
        } else {
            options.add("Sidang Akhir (Belum Dijadwalkan Koordinator)");
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, options);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerJenisSidang.setAdapter(adapter);
    }

    private String statusSempro;
    private String statusSemhas;
    private String statusSidang;

    private void setupKelayakanForm() {
        updateKelayakanUI();

        binding.btnSetLayakSempro.setOnClickListener(v -> handleSetLayak("sempro"));
        binding.btnSetLayakSemhas.setOnClickListener(v -> handleSetLayak("semhas"));
        binding.btnSetLayakSidang.setOnClickListener(v -> handleSetLayak("sidang"));
    }

    private void updateKelayakanUI() {
        setTahapUI(binding.tvStatusSempro, binding.btnSetLayakSempro, binding.cardSempro, statusSempro, 0xFF10B981, 0xFFECFDF5); // Emerald
        setTahapUI(binding.tvStatusSemhas, binding.btnSetLayakSemhas, binding.cardSemhas, statusSemhas, 0xFF3B82F6, 0xFFEFF6FF); // Blue
        setTahapUI(binding.tvStatusSidang, binding.btnSetLayakSidang, binding.cardSidang, statusSidang, 0xFF06B6D4, 0xFFECFEFF); // Cyan
    }

    private void setTahapUI(android.widget.TextView tvStatus, com.google.android.material.button.MaterialButton btnLayak, com.google.android.material.card.MaterialCardView card, String status, int strokeColor, int bgColor) {
        if ("layak".equalsIgnoreCase(status)) {
            tvStatus.setText("Layak");
            tvStatus.setBackgroundTintList(android.content.res.ColorStateList.valueOf(strokeColor));
            tvStatus.setTextColor(android.graphics.Color.WHITE);
            btnLayak.setVisibility(View.GONE);
            card.setStrokeColor(strokeColor);
            card.setCardBackgroundColor(bgColor);
        } else {
            tvStatus.setText("Belum Layak");
            tvStatus.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFFE2E8F0)); // Gray
            tvStatus.setTextColor(0xFF475569); // Gray 600
            btnLayak.setVisibility(View.VISIBLE);
            card.setStrokeColor(0xFFE2E8F0);
            card.setCardBackgroundColor(0xFFFFFFFF);
        }
    }

    private void handleSetLayak(String tahap) {
        if ("sempro".equals(tahap) && "layak".equals(statusSempro)) {
            Toast.makeText(this, "Tahap Seminar Proposal sudah diset Layak", Toast.LENGTH_SHORT).show();
            return;
        }
        if ("semhas".equals(tahap) && "layak".equals(statusSemhas)) {
            Toast.makeText(this, "Tahap Seminar Hasil sudah diset Layak", Toast.LENGTH_SHORT).show();
            return;
        }
        if ("sidang".equals(tahap) && "layak".equals(statusSidang)) {
            Toast.makeText(this, "Tahap Sidang Akhir sudah diset Layak", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!hasValidatedGuidance) {
            SweetAlertUtils.show(this, SweetAlertUtils.AlertType.WARNING, "Bimbingan Belum Cukup", 
                "Minimal harus ada 1 bimbingan yang telah Anda Validasi (Disetujui) sebelum mahasiswa bisa dinyatakan Layak.", 
                "Mengerti", null);
            return;
        }

        if ("semhas".equals(tahap)) {
            if (!"layak".equals(statusSempro) || !hasSemproSchedule || !hasSemproGrade) {
                Toast.makeText(this, "⚠️ Tahapan Seminar Proposal belum selesai dilewati.", Toast.LENGTH_LONG).show();
                return;
            }
        }
        if ("sidang".equals(tahap)) {
            if (!"layak".equals(statusSemhas) || !hasSemhasSchedule || !hasSemhasGrade) {
                Toast.makeText(this, "⚠️ Tahapan Seminar Hasil belum selesai dilewati.", Toast.LENGTH_LONG).show();
                return;
            }
        }

        updateKelayakan(tahap, "layak");
    }

    private void loadGuidanceLogs() {
        apiService.getGuidanceLogs("Bearer " + prefs.getToken(), "eq." + proposalId).enqueue(new Callback<com.example.simta_mobile.data.model.GuidanceResponse>() {
            @Override
            public void onResponse(Call<com.example.simta_mobile.data.model.GuidanceResponse> call, Response<com.example.simta_mobile.data.model.GuidanceResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    for (com.example.simta_mobile.data.model.GuidanceLog log : response.body().getData()) {
                        if ("divalidasi".equalsIgnoreCase(log.getStatusValidasi())) {
                            hasValidatedGuidance = true;
                            break;
                        }
                    }
                }
            }

            @Override
            public void onFailure(Call<com.example.simta_mobile.data.model.GuidanceResponse> call, Throwable t) {
                // Ignore error, assume false
            }
        });
    }

    private void updateKelayakan(String tahap, String status) {
        binding.progressBar.setVisibility(View.VISIBLE);

        com.google.gson.JsonObject requestObj = new com.google.gson.JsonObject();
        requestObj.addProperty("status_" + tahap, status);
        
        apiService.updateKelayakanTahap("Bearer " + prefs.getToken(), "eq." + proposalId, requestObj)
            .enqueue(new Callback<BaseResponse>() {
                @Override
                public void onResponse(Call<BaseResponse> call, Response<BaseResponse> response) {
                    binding.progressBar.setVisibility(View.GONE);
                    if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                        Toast.makeText(DosenDetailActivity.this, "Status kelayakan berhasil diubah", Toast.LENGTH_SHORT).show();
                        if ("sempro".equals(tahap)) statusSempro = status;
                        if ("semhas".equals(tahap)) statusSemhas = status;
                        if ("sidang".equals(tahap)) statusSidang = status;
                        updateKelayakanUI();
                    } else {
                        Toast.makeText(DosenDetailActivity.this, "Gagal mengubah kelayakan", Toast.LENGTH_SHORT).show();
                    }
                }
                @Override
                public void onFailure(Call<BaseResponse> call, Throwable t) {
                    binding.progressBar.setVisibility(View.GONE);
                    Toast.makeText(DosenDetailActivity.this, "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
    }

    private void setupPenilaianForm() {
        List<String> options = new ArrayList<>();
        options.add("-- Pilih Jenis Sidang --");
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, options);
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

        binding.btnSimpanNilai.setOnClickListener(v -> simpanNilai());
    }

    private void updateFormVisibility() {
        String selectedText = (String) binding.spinnerJenisSidang.getSelectedItem();
        if (selectedText == null || selectedText.startsWith("--")) {
            binding.llFormNilai.setVisibility(View.VISIBLE);
            binding.llSudahDinilai.setVisibility(View.GONE);
            return;
        }

        String jenis = "";
        if (selectedText.contains("Seminar Proposal")) jenis = "seminar_proposal";
        else if (selectedText.contains("Seminar Hasil")) jenis = "seminar_hasil";
        else if (selectedText.contains("Sidang Akhir")) jenis = "ujian_ta";

        com.google.gson.JsonObject grade = existingGrades.get(jenis);
        if (grade != null) {
            binding.llFormNilai.setVisibility(View.GONE);
            binding.llSudahDinilai.setVisibility(View.VISIBLE);
            
            double angka = grade.has("nilai_angka") && !grade.get("nilai_angka").isJsonNull() ? grade.get("nilai_angka").getAsDouble() : 0;
            String huruf = grade.has("nilai_huruf") && !grade.get("nilai_huruf").isJsonNull() ? grade.get("nilai_huruf").getAsString() : "-";
            String komentar = grade.has("komentar") && !grade.get("komentar").isJsonNull() ? grade.get("komentar").getAsString() : "-";

            binding.tvNilaiInfo.setText(String.format("Nilai Angka: %.2f\nNilai Huruf: %s\nKomentar: %s", angka, huruf, komentar));
        } else {
            binding.llFormNilai.setVisibility(View.VISIBLE);
            binding.llSudahDinilai.setVisibility(View.GONE);
        }
    }

    private void simpanNilai() {
        String selectedText = (String) binding.spinnerJenisSidang.getSelectedItem();
        if (selectedText == null || selectedText.startsWith("--")) {
            Toast.makeText(this, "Pilih jenis sidang terlebih dahulu", Toast.LENGTH_SHORT).show();
            return;
        }

        String jenis = "";
        if (selectedText.contains("Seminar Proposal")) jenis = "seminar_proposal";
        else if (selectedText.contains("Seminar Hasil")) jenis = "seminar_hasil";
        else if (selectedText.contains("Sidang Akhir")) jenis = "ujian_ta";

        String angkaStr = binding.etNilaiAngka.getText().toString();
        String komentar = binding.etKomentar.getText().toString();

        boolean hasError = false;
        
        if ("seminar_proposal".equals(jenis)) {
            if (hasSemproGrade) { Toast.makeText(this, "⚠️ Seminar Proposal sudah dinilai.", Toast.LENGTH_LONG).show(); return; }
            if (!hasSemproSchedule) { Toast.makeText(this, "⚠️ Seminar Proposal belum dapat dinilai.", Toast.LENGTH_LONG).show(); return; }
        } else if ("seminar_hasil".equals(jenis)) {
            if (hasSemhasGrade) { Toast.makeText(this, "⚠️ Seminar Hasil sudah dinilai.", Toast.LENGTH_LONG).show(); return; }
            if (!hasSemhasSchedule) { Toast.makeText(this, "⚠️ Seminar Hasil belum dapat dinilai.", Toast.LENGTH_LONG).show(); return; }
            if (!"layak".equals(statusSempro) || !hasSemproSchedule || !hasSemproGrade) { Toast.makeText(this, "⚠️ Tahapan Seminar Proposal belum selesai dilewati.", Toast.LENGTH_LONG).show(); return; }
        } else if ("ujian_ta".equals(jenis)) {
            if (hasSidangGrade) { Toast.makeText(this, "⚠️ Sidang Akhir sudah dinilai.", Toast.LENGTH_LONG).show(); return; }
            if (!hasSidangSchedule) { Toast.makeText(this, "⚠️ Sidang Akhir belum dapat dinilai.", Toast.LENGTH_LONG).show(); return; }
            if (!"layak".equals(statusSemhas) || !hasSemhasSchedule || !hasSemhasGrade) { Toast.makeText(this, "⚠️ Tahapan Seminar Hasil belum selesai dilewati.", Toast.LENGTH_LONG).show(); return; }
        }
        
        if (angkaStr.isEmpty()) {
            binding.tilNilaiAngka.setError("Nilai angka wajib diisi");
            hasError = true;
        } else {
            binding.tilNilaiAngka.setError(null);
        }

        if (hasError) return;

        binding.progressBar.setVisibility(View.VISIBLE);
        binding.btnSimpanNilai.setEnabled(false);
        binding.btnSimpanNilai.setText("Menyimpan...");
        
        double angka = 0;
        try {
            angka = Double.parseDouble(angkaStr);
        } catch (NumberFormatException e) {
            binding.tilNilaiAngka.setError("Format angka salah");
            binding.progressBar.setVisibility(View.GONE);
            binding.btnSimpanNilai.setEnabled(true);
            binding.btnSimpanNilai.setText("Simpan Nilai");
            return;
        }

        String huruf;
        if (angka >= 80) huruf = "A";
        else if (angka >= 75) huruf = "AB";
        else if (angka >= 70) huruf = "B";
        else if (angka >= 65) huruf = "BC";
        else if (angka >= 60) huruf = "C";
        else if (angka >= 50) huruf = "D";
        else huruf = "E";
        
        apiService.inputNilai("Bearer " + prefs.getToken(), new GradeRequest(proposalId, jenis, angka, huruf, komentar))
            .enqueue(new Callback<BaseResponse>() {
                @Override
                public void onResponse(Call<BaseResponse> call, Response<BaseResponse> response) {
                    binding.progressBar.setVisibility(View.GONE);
                    binding.btnSimpanNilai.setEnabled(true);
                    binding.btnSimpanNilai.setText("Simpan Nilai");
                    if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                        Toast.makeText(DosenDetailActivity.this, "Nilai berhasil disimpan", Toast.LENGTH_SHORT).show();
                        binding.etNilaiAngka.setText("");
                        binding.etKomentar.setText("");
                        loadGrades(); // Reload grades to show the history
                    } else {
                        Toast.makeText(DosenDetailActivity.this, "Gagal menyimpan nilai", Toast.LENGTH_SHORT).show();
                    }
                }
                @Override
                public void onFailure(Call<BaseResponse> call, Throwable t) {
                    binding.progressBar.setVisibility(View.GONE);
                    binding.btnSimpanNilai.setEnabled(true);
                    binding.btnSimpanNilai.setText("Simpan Nilai");
                    Toast.makeText(DosenDetailActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
    }
}

