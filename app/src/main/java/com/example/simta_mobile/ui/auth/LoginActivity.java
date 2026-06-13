package com.example.simta_mobile.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import com.example.simta_mobile.utils.SweetAlertUtils;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.simta_mobile.R;
import com.example.simta_mobile.databinding.ActivityLoginBinding;
import com.example.simta_mobile.utils.SharedPrefsManager;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private LoginViewModel loginViewModel;
    private SharedPrefsManager prefsManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        prefsManager = new SharedPrefsManager(this);
        
        // Redirect otomatis jika token tersedia
        if (prefsManager.getToken() != null && !prefsManager.getToken().isEmpty()) {
            routeBasedOnRole(prefsManager.getUserRole());
            return;
        }

        loginViewModel = new ViewModelProvider(this).get(LoginViewModel.class);

        setupObservers();

        binding.btnLogin.setOnClickListener(v -> {
            String email = binding.etEmail.getText() != null ? binding.etEmail.getText().toString() : "";
            String password = binding.etPassword.getText() != null ? binding.etPassword.getText().toString() : "";
            loginViewModel.login(email, password);
        });
    }

    private void setupObservers() {
        loginViewModel.getIsLoading().observe(this, isLoading -> {
            binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            binding.btnLogin.setEnabled(!isLoading);
        });

        loginViewModel.getErrorMessage().observe(this, error -> {
            if (error != null) {
                SweetAlertUtils.show(
                    this,
                    SweetAlertUtils.AlertType.ERROR,
                    "Gagal Login",
                    error,
                    "Tutup",
                    null
                );
            }
        });

        loginViewModel.getLoginResult().observe(this, result -> {
            if (result != null && result.isSuccess()) {
                prefsManager.saveToken(result.getToken());
                if (result.getUser() != null) {
                    prefsManager.saveUserId(result.getUser().getId());
                    if (result.getUser().getRole() != null) {
                        prefsManager.saveUserRole(result.getUser().getRole());
                    }
                    if (result.getUser().getName() != null) {
                        prefsManager.saveName(result.getUser().getName());
                    }
                    if (result.getUser().getNimNip() != null) {
                        prefsManager.saveNimNip(result.getUser().getNimNip());
                    }
                }
                
                showSuccessDialog(result.getUser() != null && result.getUser().getName() != null ? result.getUser().getName() : "");
            }
        });
    }

    private void showSuccessDialog(String userName) {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_success, null);
        builder.setView(view);
        android.app.AlertDialog dialog = builder.create();
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        
        android.widget.TextView tvMessage = view.findViewById(R.id.tvSuccessMessage);
        tvMessage.setText("Login berhasil! Selamat datang, " + userName);
        
        dialog.show();
        
        new android.os.Handler().postDelayed(() -> {
            dialog.dismiss();
            routeBasedOnRole(prefsManager.getUserRole());
        }, 1500);
    }

    private void routeBasedOnRole(String role) {
        Intent intent;
        switch (role != null ? role : "") {
            case "koor":
                intent = new Intent(this, com.example.simta_mobile.ui.koor.KoorDashboardActivity.class);
                break;
            case "dsn":
                intent = new Intent(this, com.example.simta_mobile.ui.dosen.DosenDashboardActivity.class);
                break;
            case "admin":
                intent = new Intent(LoginActivity.this, com.example.simta_mobile.ui.admin.AdminDashboardActivity.class);
                break;
            case "kaprodi":
                intent = new Intent(LoginActivity.this, com.example.simta_mobile.ui.kaprodi.KaprodiDashboardActivity.class);
                break;
            case "mhs":
            case "mahasiswa":
                intent = new Intent(this, com.example.simta_mobile.ui.mahasiswa.dashboard.MahasiswaDashboardActivity.class);
                break;
            default:
                Toast.makeText(this, "Role tidak dikenali: " + role, Toast.LENGTH_LONG).show();
                prefsManager.clear();
                return;
        }
        
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}


