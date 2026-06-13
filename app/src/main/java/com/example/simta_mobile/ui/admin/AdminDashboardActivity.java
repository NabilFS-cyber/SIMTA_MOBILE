package com.example.simta_mobile.ui.admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import com.example.simta_mobile.utils.SweetAlertUtils;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.simta_mobile.R;
import com.example.simta_mobile.databinding.ActivityAdminDashboardBinding;
import com.example.simta_mobile.ui.auth.LoginActivity;
import com.example.simta_mobile.utils.SharedPrefsManager;

public class AdminDashboardActivity extends AppCompatActivity {
    private ActivityAdminDashboardBinding binding;
    private AdminDashboardViewModel viewModel;
    private SharedPrefsManager prefsManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAdminDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        prefsManager = new SharedPrefsManager(this);
        viewModel = new ViewModelProvider(this).get(AdminDashboardViewModel.class);

        setupDrawer();
        setupActions();
        setupObservers();

        String name = prefsManager.getName() != null ? prefsManager.getName() : "Admin";
        if (binding.tvWelcomeName != null) {
            binding.tvWelcomeName.setText("Selamat datang, " + name + " 👋");
        }
    }
    
    private void setupDrawer() {
        if (binding.drawerLayout == null || binding.navigationView == null || binding.toolbar == null) return;
        
        setSupportActionBar(binding.toolbar);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, binding.drawerLayout, binding.toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        binding.drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        android.view.View headerView = binding.navigationView.getHeaderView(0);
        if (headerView != null) {
            android.widget.TextView tvNavName = headerView.findViewById(R.id.tvNavName);
            android.widget.TextView tvNavNim = headerView.findViewById(R.id.tvNavNim);
            if (tvNavName != null) tvNavName.setText(prefsManager.getName() != null ? prefsManager.getName() : "Pengguna");
            if (tvNavNim != null) {
                String userId = prefsManager.getNimNip() != null ? prefsManager.getNimNip() : "-";
                tvNavNim.setText(userId);
            }
        }


        if (toggle.getDrawerArrowDrawable() != null) {
            toggle.getDrawerArrowDrawable().setColor(getResources().getColor(R.color.black));
        }

        binding.navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_dashboard) {
                // Pengguna sudah berada di halaman ini
            } else if (id == R.id.nav_monitoring) {
                Intent intent = new Intent(AdminDashboardActivity.this, AdminMonitoringDokumenActivity.class);
                startActivity(intent);
            } else if (id == R.id.nav_master_pengguna) {
                Intent intent = new Intent(AdminDashboardActivity.this, AdminUsersActivity.class);
                startActivity(intent);
            } else if (id == R.id.nav_change_password) {
                com.example.simta_mobile.ui.ChangePasswordDialog.show(this, prefsManager.getToken());
            } else if (id == R.id.nav_logout) {
                logout();
            }
            binding.drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });
        
        binding.navigationView.setCheckedItem(R.id.nav_dashboard);
    }
    
    private void setupActions() {
        if (binding.cardAksiVerifikasi != null) {
            binding.cardAksiVerifikasi.setOnClickListener(v -> {
                Intent intent = new Intent(AdminDashboardActivity.this, AdminMonitoringDokumenActivity.class);
                startActivity(intent);
            });
        }
        if (binding.cardMasterPengguna != null) {
            binding.cardMasterPengguna.setOnClickListener(v -> {
                Intent intent = new Intent(AdminDashboardActivity.this, AdminUsersActivity.class);
                startActivity(intent);
            });
        }
    }
    
    private void logout() {
        prefsManager.clear();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public void onBackPressed() {
        if (binding.drawerLayout != null && binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
            binding.drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (binding.navigationView != null) {
            binding.navigationView.setCheckedItem(R.id.nav_dashboard);
        }
        String token = prefsManager.getToken();
        if (token != null && !token.isEmpty()) {
            viewModel.loadStats(token);
        } else {
            logout();
        }
    }

    private void setupObservers() {
        viewModel.getIsLoading().observe(this, isLoading -> {
            if (binding.progressBar != null) binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        });

        viewModel.getErrorMessage().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getStats().observe(this, stats -> {
            if (stats != null) {
                if (binding.tvTotalUser != null) binding.tvTotalUser.setText(String.valueOf(stats.getTotalUsersAktif()));
                if (binding.tvDokumenPending != null) binding.tvDokumenPending.setText(String.valueOf(stats.getDokumenPending()));
                if (binding.tvTerverifikasi != null) binding.tvTerverifikasi.setText(String.valueOf(stats.getJadwalSidangHariIni()));
                
                // Remove the Jadwal Hari Ini title override so it stays "Terverifikasi"
                // Or hide the 4th card entirely if we don't have the terverifikasi data
                if (binding.tvTerverifikasi != null) {
                    android.view.View parent = (android.view.View) binding.tvTerverifikasi.getParent().getParent().getParent();
                    if (parent != null) parent.setVisibility(View.GONE);
                }
            }
        });

        viewModel.getTotalProposal().observe(this, total -> {
            if (binding.tvTotalProposal != null) binding.tvTotalProposal.setText(String.valueOf(total));
        });
    }
}


