package com.example.simta_mobile.ui.mahasiswa.dashboard;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.simta_mobile.R;
import com.example.simta_mobile.data.model.MonitoringResponse;
import com.example.simta_mobile.network.ApiService;
import com.example.simta_mobile.network.RetrofitClient;
import com.example.simta_mobile.ui.auth.LoginActivity;
import com.example.simta_mobile.utils.SharedPrefsManager;
import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MahasiswaDashboardActivity extends AppCompatActivity {
    
    private SharedPrefsManager prefsManager;
    private StepperAdapter stepperAdapter;
    private int currentProposalId = -1;
    private int currentActiveStep = -1;

    // View References
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private View progressBar;
    private androidx.recyclerview.widget.RecyclerView rvStepper;
    private android.widget.TextView tvWelcomeName, tvStatStatus, tvStatBimbingan, tvStatValidasi, tvStatNilai;
    private View btnQuickPengajuan, btnQuickBimbingan, btnQuickUnggah, btnQuickMonitoring;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mahasiswa_dashboard);

        prefsManager = new SharedPrefsManager(this);
        initViews();
        setupRecyclerView();
        setupDrawer();
        setupClickListeners();

        String mhsId = prefsManager.getUserId();
        String token = prefsManager.getToken();

        // We can set name if we store name in prefs
        String name = prefsManager.getName() != null ? prefsManager.getName() : "Mahasiswa";
        tvWelcomeName.setText("Selamat datang, " + name + " 👋");

        if (mhsId == null || token == null) {
            logout();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (navigationView != null) {
            navigationView.setCheckedItem(R.id.nav_dashboard);
        }
        String mhsId = prefsManager.getUserId();
        String token = prefsManager.getToken();
        if (mhsId != null && token != null) {
            loadDashboardData(token, mhsId);
        }
    }

    private void initViews() {
        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        progressBar = findViewById(R.id.progressBar);
        rvStepper = findViewById(R.id.rvStepper);
        tvWelcomeName = findViewById(R.id.tvWelcomeName);
        tvStatStatus = findViewById(R.id.tvStatStatus);
        tvStatBimbingan = findViewById(R.id.tvStatBimbingan);
        tvStatValidasi = findViewById(R.id.tvStatValidasi);
        tvStatNilai = findViewById(R.id.tvStatNilai);
        
        btnQuickPengajuan = findViewById(R.id.btnQuickPengajuan);
        btnQuickBimbingan = findViewById(R.id.btnQuickBimbingan);
        btnQuickUnggah = findViewById(R.id.btnQuickUnggah);
        btnQuickMonitoring = findViewById(R.id.btnQuickMonitoring);
        View btnQuickJadwal = findViewById(R.id.btnQuickJadwal);
        View btnQuickNilai = findViewById(R.id.btnQuickNilai);
        
        if (btnQuickJadwal != null) btnQuickJadwal.setOnClickListener(v -> handleNavigation(R.id.nav_tahapan));
        if (btnQuickNilai != null) btnQuickNilai.setOnClickListener(v -> {
            if (currentProposalId != -1) {
                Intent intent = new Intent(this, com.example.simta_mobile.ui.mahasiswa.MhsNilaiActivity.class);
                intent.putExtra("PROPOSAL_ID", currentProposalId);
                startActivity(intent);
            } else {
                Toast.makeText(this, "Anda belum memiliki proposal", Toast.LENGTH_SHORT).show();
            }
        });
        
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
    }

    private void setupDrawer() {
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        android.view.View headerView = navigationView.getHeaderView(0);
        if (headerView != null) {
            android.widget.TextView tvNavName = headerView.findViewById(R.id.tvNavName);
            android.widget.TextView tvNavNim = headerView.findViewById(R.id.tvNavNim);
            if (tvNavName != null) tvNavName.setText(prefsManager.getName() != null ? prefsManager.getName() : "Pengguna");
            if (tvNavNim != null) {
                String userId = prefsManager.getNimNip() != null ? prefsManager.getNimNip() : "-";
                tvNavNim.setText(userId);
            }
        }


        // Override hamburger icon color
        toggle.getDrawerArrowDrawable().setColor(getResources().getColor(R.color.white));

        navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int id = item.getItemId();
                handleNavigation(id);
                drawerLayout.closeDrawer(GravityCompat.START);
                return true;
            }
        });
        
        // Highlight current menu item
        navigationView.setCheckedItem(R.id.nav_dashboard);
    }
    
    private void handleNavigation(int id) {
        if (id == R.id.nav_dashboard) {
            // Already here
        } else if (id == R.id.nav_pengajuan) {
            String statusProposal = tvStatStatus.getText().toString().toLowerCase().replace(" ", "_");
            if (currentProposalId != -1 && !statusProposal.equals("rejected") && !statusProposal.equals("ditolak") && !statusProposal.equals("belum_ada")) {
                Toast.makeText(MahasiswaDashboardActivity.this, "Anda sudah memiliki proposal aktif!", Toast.LENGTH_SHORT).show();
            } else {
                android.content.Intent intent = new android.content.Intent(MahasiswaDashboardActivity.this, com.example.simta_mobile.ui.proposal.AddProposalActivity.class);
                if (currentProposalId != -1 && (statusProposal.equals("rejected") || statusProposal.equals("ditolak"))) {
                    intent.putExtra("EXISTING_PROPOSAL_ID", currentProposalId);
                }
                startActivity(intent);
            }
        } else if (id == R.id.nav_bimbingan) {
            if (currentProposalId != -1 && currentActiveStep >= 3) { // 3 = approved_dosen / bimbingan
                Intent intent = new Intent(MahasiswaDashboardActivity.this, com.example.simta_mobile.ui.guidance.GuidanceActivity.class);
                intent.putExtra("PROPOSAL_ID", currentProposalId);
                intent.putExtra("ACTIVE_STEP", currentActiveStep);
                startActivity(intent);
            } else {
                Toast.makeText(MahasiswaDashboardActivity.this, "Tahap Bimbingan belum terbuka! Menunggu Dosen Pembimbing.", Toast.LENGTH_SHORT).show();
            }
        } else if (id == R.id.nav_tahapan) {
            if (currentProposalId != -1) {
                Intent intent = new Intent(MahasiswaDashboardActivity.this, com.example.simta_mobile.ui.schedule.ScheduleActivity.class);
                intent.putExtra("PROPOSAL_ID", currentProposalId);
                startActivity(intent);
            } else {
                Toast.makeText(MahasiswaDashboardActivity.this, "Anda belum memiliki proposal", Toast.LENGTH_SHORT).show();
            }
        } else if (id == R.id.nav_unggah) {
            // step >= 7 means sidang_akhir has been completed/graded, entering upload_final or completed
            if (currentProposalId != -1 && currentActiveStep >= 8) { 
                Intent intent = new Intent(MahasiswaDashboardActivity.this, com.example.simta_mobile.ui.document.UploadDocumentActivity.class);
                intent.putExtra("PROPOSAL_ID", currentProposalId);
                startActivity(intent);
            } else {
                Toast.makeText(MahasiswaDashboardActivity.this, "Anda belum menyelesaikan dan dinilai pada Ujian TA!", Toast.LENGTH_SHORT).show();
            }
        } else if (id == R.id.nav_monitoring) {
            startActivity(new Intent(MahasiswaDashboardActivity.this, com.example.simta_mobile.ui.mahasiswa.MahasiswaMonitoringActivity.class));
                    } else if (id == R.id.nav_change_password) {
                com.example.simta_mobile.ui.ChangePasswordDialog.show(this, prefsManager.getToken());
} else if (id == R.id.nav_logout) {
            logout();
        }
    }

    private void setupRecyclerView() {
        // Initialize with empty steps first
        List<StepItem> defaultSteps = generateStepsFallback("belum_ada");
        stepperAdapter = new StepperAdapter(defaultSteps);
        rvStepper.setAdapter(stepperAdapter);
    }

    private void setupClickListeners() {
        if (btnQuickPengajuan != null) {
            btnQuickPengajuan.setOnClickListener(v -> handleNavigation(R.id.nav_pengajuan));
        }
        if (btnQuickBimbingan != null) {
            btnQuickBimbingan.setOnClickListener(v -> handleNavigation(R.id.nav_bimbingan));
        }
        if (btnQuickUnggah != null) {
            btnQuickUnggah.setOnClickListener(v -> handleNavigation(R.id.nav_unggah));
        }
        if (btnQuickMonitoring != null) {
            btnQuickMonitoring.setOnClickListener(v -> handleNavigation(R.id.nav_monitoring));
        }
    }

    private void loadDashboardData(String token, String mhsId) {
        progressBar.setVisibility(View.VISIBLE);
        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        apiService.getMonitoring("Bearer " + token, new java.util.HashMap<>()).enqueue(new Callback<MonitoringResponse>() {
            @Override
            public void onResponse(Call<MonitoringResponse> call, Response<MonitoringResponse> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    MonitoringResponse.MonitoringData data = response.body().getData();
                    
                    apiService.getMyProposalsList("Bearer " + token, "eq." + mhsId).enqueue(new Callback<com.example.simta_mobile.data.model.ProposalListResponse>() {
                        @Override
                        public void onResponse(Call<com.example.simta_mobile.data.model.ProposalListResponse> call, Response<com.example.simta_mobile.data.model.ProposalListResponse> propResp) {
                            com.example.simta_mobile.data.model.Proposal latestProp = null;
                            if (propResp.isSuccessful() && propResp.body() != null && propResp.body().getData() != null && !propResp.body().getData().isEmpty()) {
                                latestProp = propResp.body().getData().get(0);
                            }
                            
                            final com.example.simta_mobile.data.model.Proposal finalLatestProp = latestProp;
                            
                            if (data.getProposalId() != null) {
                                apiService.getAllGrades("Bearer " + token, "eq." + data.getProposalId()).enqueue(new Callback<com.example.simta_mobile.data.model.GradeListResponse>() {
                                    @Override
                                    public void onResponse(Call<com.example.simta_mobile.data.model.GradeListResponse> callGrade, Response<com.example.simta_mobile.data.model.GradeListResponse> responseGrade) {
                                        final java.util.List<com.example.simta_mobile.data.model.Grade> finalGrades;
                                        if (responseGrade.isSuccessful() && responseGrade.body() != null && responseGrade.body().isSuccess() && responseGrade.body().getData() != null) {
                                            finalGrades = responseGrade.body().getData();
                                        } else {
                                            finalGrades = new ArrayList<>();
                                        }
                                        
                                        apiService.getDocumentsByProposal("Bearer " + token, "eq." + data.getProposalId()).enqueue(new Callback<com.example.simta_mobile.data.model.DocumentListResponse>() {
                                            @Override
                                            public void onResponse(Call<com.example.simta_mobile.data.model.DocumentListResponse> callDoc, Response<com.example.simta_mobile.data.model.DocumentListResponse> responseDoc) {
                                                java.util.List<com.example.simta_mobile.data.model.Document> docs = new ArrayList<>();
                                                if (responseDoc.isSuccessful() && responseDoc.body() != null && responseDoc.body().isSuccess()) {
                                                    if (responseDoc.body().getData() != null && !responseDoc.body().getData().isEmpty()) {
                                                        docs = responseDoc.body().getData();
                                                    }
                                                }
                                                updateUI(data, finalGrades, docs, finalLatestProp);
                                            }

                                            @Override
                                            public void onFailure(Call<com.example.simta_mobile.data.model.DocumentListResponse> callDoc, Throwable t) {
                                                updateUI(data, finalGrades, new ArrayList<>(), finalLatestProp);
                                            }
                                        });
                                    }

                                    @Override
                                    public void onFailure(Call<com.example.simta_mobile.data.model.GradeListResponse> callGrade, Throwable t) {
                                        updateUI(data, new ArrayList<>(), new ArrayList<>(), finalLatestProp);
                                    }
                                });
                            } else {
                                updateUI(data, new ArrayList<>(), new ArrayList<>(), finalLatestProp);
                            }
                        }
                        
                        @Override
                        public void onFailure(Call<com.example.simta_mobile.data.model.ProposalListResponse> call, Throwable t) {
                            if (data.getProposalId() != null) {
                                // Fallback logic if getting latest prop fails
                                updateUI(data, new ArrayList<>(), new ArrayList<>(), null);
                            } else {
                                updateUI(data, new ArrayList<>(), new ArrayList<>(), null);
                            }
                        }
                    });
                } else {
                    String err = "Gagal memuat data. ";
                    if (!response.isSuccessful()) {
                        err += "HTTP " + response.code();
                        try {
                            if (response.errorBody() != null) {
                                err += " " + response.errorBody().string();
                            }
                        } catch (Exception e) {}
                    }
                    Toast.makeText(MahasiswaDashboardActivity.this, err, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<MonitoringResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(MahasiswaDashboardActivity.this, "Network Error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String currentNilaiAkhir = null;

    private void updateUI(MonitoringResponse.MonitoringData data, java.util.List<com.example.simta_mobile.data.model.Grade> grades, java.util.List<com.example.simta_mobile.data.model.Document> docs, com.example.simta_mobile.data.model.Proposal latestProp) {
        if (data.getProposalId() != null) {
            currentProposalId = data.getProposalId();
        } else if (latestProp != null) {
            currentProposalId = latestProp.getId();
        }

        // Update Stat Cards
        String statusProposal = data.getStatusKeseluruhan() != null ? data.getStatusKeseluruhan().getProposal() : "Belum Ada";
        
        if (latestProp != null && "rejected".equals(latestProp.getStatus())) {
            statusProposal = "rejected";
            tvStatStatus.setText("DITOLAK");
            tvStatStatus.setTextColor(getResources().getColor(R.color.danger));
        } else if (statusProposal != null) {
            tvStatStatus.setText(statusProposal.replace("_", " ").toUpperCase());
            tvStatStatus.setTextColor(getResources().getColor(R.color.black));
        }
        
        tvStatBimbingan.setText(String.valueOf(data.getStatistikBimbingan()));
        tvStatValidasi.setText(String.valueOf(data.getBimbinganDivalidasi()));
        
        String nilai = data.getNilaiAkhir();
        currentNilaiAkhir = nilai;
        tvStatNilai.setText(nilai != null ? nilai : "Belum dinilai");

        // Update Stepper
        stepperAdapter.updateData(generateSteps(data, grades, docs));
        
        // Auto scroll to current active step
        int activeStepIndex = getActiveStepIndex(data, grades, docs);
        currentActiveStep = activeStepIndex;
        if (activeStepIndex >= 0) {
            rvStepper.smoothScrollToPosition(activeStepIndex);
        }

        // Static card handling
        if (btnQuickPengajuan != null) {
            btnQuickPengajuan.setVisibility(View.VISIBLE);
        }
    }

    private List<StepItem> generateSteps(MonitoringResponse.MonitoringData data, java.util.List<com.example.simta_mobile.data.model.Grade> grades, java.util.List<com.example.simta_mobile.data.model.Document> docs) {
        List<StepItem> steps = new ArrayList<>();
        int activeLevel = getActiveStepIndex(data, grades, docs);

        String[] stepNames = {
            "Pengajuan Proposal",
            "Verifikasi Koordinator",
            "Review Dosen",
            "Bimbingan",
            "Seminar Proposal",
            "Seminar Hasil",
            "Kelayakan Sidang",
            "Sidang Akhir",
            "Upload Final",
            "Lulus"
        };

        for (int i = 0; i < stepNames.length; i++) {
            boolean isCompleted = i < activeLevel && activeLevel != -1;
            steps.add(new StepItem(stepNames[i], isCompleted));
        }

        return steps;
    }

    private List<StepItem> generateStepsFallback(String status) {
        List<StepItem> steps = new ArrayList<>();
        int activeLevel = getActiveStepIndexFallback(status);

        String[] stepNames = {
            "Pengajuan Proposal",
            "Verifikasi Koordinator",
            "Review Dosen",
            "Bimbingan",
            "Seminar Proposal",
            "Seminar Hasil",
            "Kelayakan Sidang",
            "Sidang Akhir",
            "Upload Final",
            "Lulus"
        };

        for (int i = 0; i < stepNames.length; i++) {
            boolean isCompleted = i < activeLevel && activeLevel != -1;
            steps.add(new StepItem(stepNames[i], isCompleted));
        }

        return steps;
    }

    private int getActiveStepIndexFallback(String status) {
        if (status == null) return 0;
        switch (status) {
            case "belum_ada": return 0; 
            case "proposal_submitted": return 1; 
            case "verified_koordinator": return 2; 
            case "approved_dosen": return 3; 
            case "bimbingan": return 3; // Bimbingan is step 3, meaning Review Dosen is done
            case "layak_sempro": return 4;
            case "seminar_proposal": return 4;
            case "layak_semhas": return 5;
            case "seminar_hasil": return 5;
            case "layak_sidang": return 6;
            case "sidang_akhir": return 7;
            case "upload_final": return 8;
            case "completed": return 10;
            default: return 0;
        }
    }

    private int getActiveStepIndex(MonitoringResponse.MonitoringData data, java.util.List<com.example.simta_mobile.data.model.Grade> grades, java.util.List<com.example.simta_mobile.data.model.Document> docs) {
        String status = data.getStatusKeseluruhan() != null ? data.getStatusKeseluruhan().getProposal() : "belum_ada";
        int step = getActiveStepIndexFallback(status);

        boolean hasSemproGrade = false;
        boolean hasSemhasGrade = false;
        boolean hasSidangGrade = false;
        
        if (grades != null) {
            for (com.example.simta_mobile.data.model.Grade g : grades) {
                if ("seminar_proposal".equals(g.getJenisSidang())) hasSemproGrade = true;
                if ("seminar_hasil".equals(g.getJenisSidang())) hasSemhasGrade = true;
                if ("ujian_ta".equals(g.getJenisSidang())) hasSidangGrade = true;
            }
        }

        if ("layak".equals(data.getStatusSempro()) && step < 4) step = 4;
        if (hasSemproGrade && step < 5) step = 5;
        
        if ("layak".equals(data.getStatusSemhas()) && step < 5) step = 5;
        if (hasSemhasGrade && step < 6) step = 6;
        
        if ("layak".equals(data.getStatusSidang()) && step < 7) step = 7;
        if (hasSidangGrade && step < 8) step = 8;

        if (docs != null && !docs.isEmpty()) {
            com.example.simta_mobile.data.model.Document latestDoc = docs.get(0);
            if (latestDoc.getFilePath() != null && !latestDoc.getFilePath().isEmpty()) {
                String statusDokumen = latestDoc.getStatus();
                if (statusDokumen == null) statusDokumen = "pending";
                
                if ("verified".equals(statusDokumen) || "disetujui".equals(statusDokumen) || "acc".equals(statusDokumen.toLowerCase())) {
                    step = 10;
                } else if (!"rejected".equals(statusDokumen) && !"ditolak".equals(statusDokumen) && !"revisi".equals(statusDokumen)) {
                    step = 9;
                }
            }
        } else if (data.getDokumenTerakhir() != null && data.getDokumenTerakhir().getFilePath() != null && !data.getDokumenTerakhir().getFilePath().isEmpty()) {
            String statusDokumen = data.getDokumenTerakhir().getStatus();
            if (statusDokumen == null) statusDokumen = "pending";
            
            if ("verified".equals(statusDokumen) || "disetujui".equals(statusDokumen) || "acc".equals(statusDokumen.toLowerCase())) {
                step = 10;
            } else if (!"rejected".equals(statusDokumen) && !"ditolak".equals(statusDokumen) && !"revisi".equals(statusDokumen)) {
                step = 9;
            }
        }
        
        return step;
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }

    private void logout() {
        prefsManager.clear();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}

