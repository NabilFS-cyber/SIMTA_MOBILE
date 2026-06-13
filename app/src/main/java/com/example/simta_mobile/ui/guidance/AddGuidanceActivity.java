package com.example.simta_mobile.ui.guidance;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.simta_mobile.databinding.ActivityAddGuidanceBinding;
import com.example.simta_mobile.utils.SharedPrefsManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AddGuidanceActivity extends AppCompatActivity {

    private ActivityAddGuidanceBinding binding;
    private AddGuidanceViewModel viewModel;
    private SharedPrefsManager prefsManager;
    private int proposalId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddGuidanceBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        proposalId = getIntent().getIntExtra("PROPOSAL_ID", -1);
        prefsManager = new SharedPrefsManager(this);

        binding.toolbar.setNavigationOnClickListener(v -> finish());
        
        // Default ke tanggal hari ini
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        binding.etTanggal.setText(today);

        viewModel = new ViewModelProvider(this).get(AddGuidanceViewModel.class);
        setupObservers();

        binding.btnSubmit.setOnClickListener(v -> {
            String token = prefsManager.getToken();
            if (proposalId != -1 && token != null) {
                String tanggal = binding.etTanggal.getText().toString();
                String catatan = binding.etCatatan.getText().toString();
                viewModel.submitGuidanceWithFile(token, proposalId, tanggal, catatan, null);
            } else {
                Toast.makeText(this, "Akses tidak valid", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupObservers() {
        viewModel.getIsLoading().observe(this, isLoading -> {
            binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            binding.btnSubmit.setEnabled(!isLoading);
        });

        viewModel.getErrorMessage().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getSuccessSubmit().observe(this, success -> {
            if (success) {
                Toast.makeText(this, "Berhasil menambahkan log bimbingan!", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK); // So GuidanceActivity can refresh
                finish(); 
            }
        });
    }
}


