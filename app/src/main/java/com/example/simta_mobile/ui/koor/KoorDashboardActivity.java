package com.example.simta_mobile.ui.koor;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.simta_mobile.R;
import com.example.simta_mobile.databinding.ActivityKoorDashboardBinding;
import com.example.simta_mobile.ui.auth.LoginActivity;
import com.example.simta_mobile.utils.SharedPrefsManager;
import com.google.android.material.navigation.NavigationView;

public class KoorDashboardActivity extends AppCompatActivity {
    private ActivityKoorDashboardBinding binding;
    private KoorDashboardViewModel viewModel;
    private SharedPrefsManager prefsManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityKoorDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        prefsManager = new SharedPrefsManager(this);
        viewModel = new ViewModelProvider(this).get(KoorDashboardViewModel.class);

        setupDrawer();

        if (binding.btnVerifikasi != null) binding.btnVerifikasi.setOnClickListener(v -> startActivity(new Intent(this, KoorVerifikasiActivity.class)));
        if (binding.btnPlotting != null) binding.btnPlotting.setOnClickListener(v -> startActivity(new Intent(this, KoorPlottingActivity.class)));
        if (binding.btnPenjadwalan != null) binding.btnPenjadwalan.setOnClickListener(v -> startActivity(new Intent(this, KoorPenjadwalanActivity.class)));

        setupObservers();

        String name = prefsManager.getName() != null ? prefsManager.getName() : "Koordinator";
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


        toggle.getDrawerArrowDrawable().setColor(getResources().getColor(R.color.black));

        binding.navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_dashboard) {
                // Pengguna sudah berada di halaman ini
            } else if (id == R.id.nav_verifikasi) {
                startActivity(new Intent(this, KoorVerifikasiActivity.class));
            } else if (id == R.id.nav_plotting) {
                startActivity(new Intent(this, KoorPlottingActivity.class));
            } else if (id == R.id.nav_penjadwalan) {
                startActivity(new Intent(this, KoorPenjadwalanActivity.class));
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
            if(binding.progressBar != null) binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        });

        viewModel.getErrorMessage().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getStats().observe(this, stats -> {
            if (stats != null) {
                if (binding.tvTotalProposal != null) binding.tvTotalProposal.setText(String.valueOf(stats.getTotalMhs()));
                if (binding.tvMenungguVerifikasi != null) binding.tvMenungguVerifikasi.setText(String.valueOf(stats.getProposalMasuk()));
                
                try {
                    if (binding.tvMenungguPlotting != null) binding.tvMenungguPlotting.setText(String.valueOf(stats.getJadwalSidangAktif()));
                } catch (Exception e) {}
                
                try {
                    if (binding.tvMenungguJadwal != null) binding.tvMenungguJadwal.setText(String.valueOf(stats.getSelesai()));
                } catch (Exception e) {}
            }
        });
    }
}


