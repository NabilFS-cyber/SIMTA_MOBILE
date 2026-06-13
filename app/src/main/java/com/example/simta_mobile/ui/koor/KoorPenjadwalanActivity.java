package com.example.simta_mobile.ui.koor;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.simta_mobile.R;
import com.example.simta_mobile.data.model.AddScheduleRequest;
import com.example.simta_mobile.data.model.BaseResponse;
import com.example.simta_mobile.data.model.Proposal;
import com.example.simta_mobile.databinding.ActivityKoorPenjadwalanBinding;
import com.example.simta_mobile.network.ApiService;
import com.example.simta_mobile.network.RetrofitClient;
import com.example.simta_mobile.utils.SharedPrefsManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class KoorPenjadwalanActivity extends AppCompatActivity {
    private ActivityKoorPenjadwalanBinding binding;
    private KoorDashboardViewModel viewModel;
    private SharedPrefsManager prefsManager;
    private List<Proposal> proposalList = new ArrayList<>();
    private com.example.simta_mobile.ui.schedule.ScheduleAdapter scheduleAdapter;
    private java.util.Set<String> existingSchedules = new java.util.HashSet<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityKoorPenjadwalanBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        if (binding.toolbar != null) {
            binding.toolbar.setNavigationOnClickListener(v -> finish());
        }

        scheduleAdapter = new com.example.simta_mobile.ui.schedule.ScheduleAdapter();
        if (binding.rvSchedules != null) {
            binding.rvSchedules.setAdapter(scheduleAdapter);
        }

        prefsManager = new SharedPrefsManager(this);
        viewModel = new ViewModelProvider(this).get(KoorDashboardViewModel.class);

        if (binding.btnSimpan != null) {
            binding.btnSimpan.setOnClickListener(v -> tampilkanKonfirmasiRilis());
        }

        setupDateAndTimePickers();
        setupObservers();
    }

    private void setupDateAndTimePickers() {
        if (binding.etTanggal != null) {
            binding.etTanggal.setOnClickListener(v -> {
                java.util.Calendar calendar = java.util.Calendar.getInstance();
                int year = calendar.get(java.util.Calendar.YEAR);
                int month = calendar.get(java.util.Calendar.MONTH);
                int day = calendar.get(java.util.Calendar.DAY_OF_MONTH);

                new android.app.DatePickerDialog(this, (view, year1, month1, dayOfMonth) -> {
                    String formattedDate = String.format("%04d-%02d-%02d", year1, month1 + 1, dayOfMonth);
                    binding.etTanggal.setText(formattedDate);
                }, year, month, day).show();
            });
        }

        if (binding.etWaktu != null) {
            binding.etWaktu.setOnClickListener(v -> {
                java.util.Calendar calendar = java.util.Calendar.getInstance();
                int hour = calendar.get(java.util.Calendar.HOUR_OF_DAY);
                int minute = calendar.get(java.util.Calendar.MINUTE);

                new android.app.TimePickerDialog(this, (view, hourOfDay, minute1) -> {
                    String formattedTime = String.format("%02d:%02d", hourOfDay, minute1);
                    binding.etWaktu.setText(formattedTime);
                }, hour, minute, true).show();
            });
        }
    }

    private static class ScheduleOption {
        Proposal proposal;
        String jenisSidang;
        String label;

        ScheduleOption(Proposal proposal, String jenisSidang, String label) {
            this.proposal = proposal;
            this.jenisSidang = jenisSidang;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }
    
    private List<ScheduleOption> scheduleOptions = new ArrayList<>();

    @Override
    protected void onResume() {
        super.onResume();
        String token = prefsManager.getToken();
        if (token != null) {
            loadSchedulesHistory(token);
        }
    }

    private void loadSchedulesHistory(String token) {
        if (binding.progressBar != null) binding.progressBar.setVisibility(View.VISIBLE);
        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        apiService.getSchedules("Bearer " + token, null).enqueue(new Callback<com.example.simta_mobile.data.model.ScheduleResponse>() {
            @Override
            public void onResponse(Call<com.example.simta_mobile.data.model.ScheduleResponse> call, Response<com.example.simta_mobile.data.model.ScheduleResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    List<com.example.simta_mobile.data.model.Schedule> schedules = response.body().getData();
                    
                    apiService.getAllGradesGlobally("Bearer " + token).enqueue(new Callback<com.example.simta_mobile.data.model.GradeListResponse>() {
                        @Override
                        public void onResponse(Call<com.example.simta_mobile.data.model.GradeListResponse> callGrade, Response<com.example.simta_mobile.data.model.GradeListResponse> responseGrade) {
                            java.util.Map<String, com.example.simta_mobile.data.model.Grade> gradeMap = new java.util.HashMap<>();
                            if (responseGrade.isSuccessful() && responseGrade.body() != null && responseGrade.body().isSuccess()) {
                                if (responseGrade.body().getData() != null) {
                                    for (com.example.simta_mobile.data.model.Grade g : responseGrade.body().getData()) {
                                        gradeMap.put(g.getProposalId() + "_" + g.getJenisSidang(), g);
                                    }
                                }
                            }
                            
                            scheduleAdapter.setSchedules(schedules, gradeMap);
                            if (binding.tvEmptySchedules != null) {
                                binding.tvEmptySchedules.setVisibility(schedules.isEmpty() ? View.VISIBLE : View.GONE);
                            }
                            existingSchedules.clear();
                            for (com.example.simta_mobile.data.model.Schedule s : schedules) {
                                existingSchedules.add(s.getProposalId() + "_" + s.getJenisSidang());
                            }
                            viewModel.loadProposals(token); // Next load proposals
                        }
                        
                        @Override
                        public void onFailure(Call<com.example.simta_mobile.data.model.GradeListResponse> callGrade, Throwable t) {
                            scheduleAdapter.setSchedules(schedules, new java.util.HashMap<>());
                            viewModel.loadProposals(token); // Next load proposals
                        }
                    });
                } else {
                    viewModel.loadProposals(token);
                }
            }

            @Override
            public void onFailure(Call<com.example.simta_mobile.data.model.ScheduleResponse> call, Throwable t) {
                Toast.makeText(KoorPenjadwalanActivity.this, "Gagal memuat jadwal: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                viewModel.loadProposals(token);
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
                List<Proposal> eligibleProposals = new ArrayList<>();
                for (Proposal p : proposals) {
                    if ("layak".equals(p.getStatusSempro()) || "layak".equals(p.getStatusSemhas()) || "layak".equals(p.getStatusSidang()) ||
                        "seminar_proposal".equals(p.getStatus()) || "seminar_hasil".equals(p.getStatus()) || "layak_sidang".equals(p.getStatus()) || "sidang_akhir".equals(p.getStatus())) {
                        eligibleProposals.add(p);
                    }
                }
                this.proposalList = eligibleProposals;
                
                // Isi opsi Spinner dengan kombinasi Mahasiswa + Jenis Sidang
                scheduleOptions.clear();
                for (Proposal p : eligibleProposals) {
                    String identifier = p.getNamaMhs() + " (" + p.getNimNip() + ")";
                    if (("layak".equals(p.getStatusSempro()) || "seminar_proposal".equals(p.getStatus())) && !existingSchedules.contains(p.getId() + "_seminar_proposal")) {
                        scheduleOptions.add(new ScheduleOption(p, "seminar_proposal", identifier + " - seminar proposal"));
                    }
                    if (("layak".equals(p.getStatusSemhas()) || "seminar_hasil".equals(p.getStatus())) && !existingSchedules.contains(p.getId() + "_seminar_hasil")) {
                        scheduleOptions.add(new ScheduleOption(p, "seminar_hasil", identifier + " - seminar hasil"));
                    }
                    if (("layak".equals(p.getStatusSidang()) || "layak_sidang".equals(p.getStatus())) && !existingSchedules.contains(p.getId() + "_ujian_ta")) {
                        scheduleOptions.add(new ScheduleOption(p, "ujian_ta", identifier + " - sidang akhir"));
                    }
                }

                ArrayAdapter<ScheduleOption> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, scheduleOptions);
                if (binding.spinnerMahasiswa != null) {
                    binding.spinnerMahasiswa.setAdapter(spinnerAdapter);
                }
                
                if (binding.cardFormPenjadwalan != null) {
                    binding.cardFormPenjadwalan.setVisibility(scheduleOptions.isEmpty() ? View.GONE : View.VISIBLE);
                }
                if (binding.tvNoEligible != null) {
                    binding.tvNoEligible.setVisibility(scheduleOptions.isEmpty() ? View.VISIBLE : View.GONE);
                }
            }
        });
    }

    private void tampilkanKonfirmasiRilis() {
        int selectedIndex = binding.spinnerMahasiswa.getSelectedItemPosition();
        if (selectedIndex == android.widget.AdapterView.INVALID_POSITION || scheduleOptions.isEmpty()) {
            Toast.makeText(this, "Pilih mahasiswa terlebih dahulu", Toast.LENGTH_SHORT).show();
            return;
        }

        String tanggal = binding.etTanggal.getText().toString().trim();
        String waktu = binding.etWaktu.getText().toString().trim();
        String ruang = binding.etRuang.getText().toString().trim();

        binding.tilTanggal.setError(null);
        binding.tilWaktu.setError(null);
        binding.tilRuang.setError(null);

        boolean isValid = true;
        if (tanggal.isEmpty()) {
            binding.tilTanggal.setError("Wajib diisi");
            isValid = false;
        }
        if (waktu.isEmpty()) {
            binding.tilWaktu.setError("Wajib diisi");
            isValid = false;
        } else if (!waktu.matches("^\\d{2}:\\d{2}(:\\d{2})?$")) {
            binding.tilWaktu.setError("Format waktu tidak valid (HH:MM)");
            isValid = false;
        }
        if (ruang.isEmpty()) {
            binding.tilRuang.setError("Wajib diisi");
            isValid = false;
        }

        if (!isValid) return;

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Rilis Jadwal Sidang?")
                .setMessage("Jadwal ini akan segera terpublikasi dan dapat dipilih/dilihat oleh mahasiswa.")
                .setPositiveButton("Ya, Rilis!", (dialog, which) -> simpanJadwal())
                .setNegativeButton("Batal", null)
                .show();
    }

    private void simpanJadwal() {
        int selectedIndex = binding.spinnerMahasiswa.getSelectedItemPosition();
        ScheduleOption option = scheduleOptions.get(selectedIndex);
        Proposal selectedProposal = option.proposal;
        String jenis = option.jenisSidang;
        
        String tanggal = binding.etTanggal.getText().toString().trim();
        String waktu = binding.etWaktu.getText().toString().trim();
        String ruang = binding.etRuang.getText().toString().trim();

        binding.progressBar.setVisibility(View.VISIBLE);
        binding.btnSimpan.setEnabled(false);
        binding.btnSimpan.setText("Menyimpan...");

        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        apiService.addSchedule("Bearer " + prefsManager.getToken(), new AddScheduleRequest(selectedProposal.getId(), tanggal, waktu, ruang, jenis)).enqueue(new Callback<BaseResponse>() {
            @Override
            public void onResponse(Call<BaseResponse> call, Response<BaseResponse> response) {
                binding.progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(KoorPenjadwalanActivity.this, "Jadwal berhasil disimpan", Toast.LENGTH_SHORT).show();
                    binding.etTanggal.setText("");
                    binding.etWaktu.setText("");
                    binding.etRuang.setText("");
                    onResume(); // Reload data
                } else {
                    Toast.makeText(KoorPenjadwalanActivity.this, "Gagal menyimpan jadwal", Toast.LENGTH_SHORT).show();
                }
                binding.btnSimpan.setEnabled(true);
                binding.btnSimpan.setText("Rilis Jadwal Baru");
            }

            @Override
            public void onFailure(Call<BaseResponse> call, Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
                binding.btnSimpan.setEnabled(true);
                binding.btnSimpan.setText("Rilis Jadwal Baru");
                Toast.makeText(KoorPenjadwalanActivity.this, "Kesalahan jaringan: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}


