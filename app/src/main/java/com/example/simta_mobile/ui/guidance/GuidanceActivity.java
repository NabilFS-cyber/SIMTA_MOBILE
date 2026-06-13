package com.example.simta_mobile.ui.guidance;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.simta_mobile.databinding.ActivityGuidanceBinding;
import com.example.simta_mobile.utils.SharedPrefsManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import okhttp3.MediaType;
import okhttp3.RequestBody;

public class GuidanceActivity extends AppCompatActivity {
    private ActivityGuidanceBinding binding;
    private GuidanceViewModel viewModel;
    private AddGuidanceViewModel addViewModel;
    private GuidanceAdapter adapter;
    private int proposalId = -1;
    private SharedPrefsManager prefsManager;
    private Uri selectedFileUri = null;

    private final ActivityResultLauncher<Intent> filePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    selectedFileUri = result.getData().getData();
                    if (selectedFileUri != null && binding.tvFileName != null) {
                        String fileName = getFileName(selectedFileUri);
                        binding.tvFileName.setText(fileName);
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityGuidanceBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        prefsManager = new SharedPrefsManager(this);
        proposalId = getIntent().getIntExtra("PROPOSAL_ID", -1);
        
        binding.toolbar.setNavigationOnClickListener(v -> finish());
        
        int activeStep = getIntent().getIntExtra("ACTIVE_STEP", 0);
        // Step 6 adalah "Kelayakan Sidang". Jika sudah di tahap ini atau lebih tinggi, kunci form bimbingan.
        if (activeStep >= 6 && binding.cardAddGuidance != null) {
            binding.cardAddGuidance.setVisibility(View.GONE);
        }

        // Default ke tanggal hari ini
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        if(binding.etTanggal != null) {
            binding.etTanggal.setText(today);
            binding.etTanggal.setFocusable(false);
            binding.etTanggal.setClickable(true);
            binding.etTanggal.setOnClickListener(v -> {
                java.util.Calendar calendar = java.util.Calendar.getInstance();
                int year = calendar.get(java.util.Calendar.YEAR);
                int month = calendar.get(java.util.Calendar.MONTH);
                int day = calendar.get(java.util.Calendar.DAY_OF_MONTH);

                android.app.DatePickerDialog datePickerDialog = new android.app.DatePickerDialog(
                        GuidanceActivity.this,
                        (view, year1, month1, dayOfMonth) -> {
                            String selectedDate = String.format(Locale.getDefault(), "%04d-%02d-%02d", year1, month1 + 1, dayOfMonth);
                            binding.etTanggal.setText(selectedDate);
                        },
                        year, month, day);
                datePickerDialog.show();
            });
        }

        adapter = new GuidanceAdapter();
        binding.rvGuidance.setAdapter(adapter);

        viewModel = new ViewModelProvider(this).get(GuidanceViewModel.class);
        addViewModel = new ViewModelProvider(this).get(AddGuidanceViewModel.class);
        setupObservers();

        if (binding.btnPilihFile != null) {
            binding.btnPilihFile.setOnClickListener(v -> {
                Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
                intent.setType("application/pdf");
                filePickerLauncher.launch(intent);
            });
        }

        if (binding.btnSubmit != null) {
            binding.btnSubmit.setOnClickListener(v -> {
                String token = prefsManager.getToken();
                if (proposalId != -1 && token != null) {
                    String tanggal = binding.etTanggal.getText().toString();
                    String catatan = binding.etCatatan.getText().toString();
                    if(catatan.isEmpty()) {
                        Toast.makeText(this, "Catatan bimbingan tidak boleh kosong!", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    
                    RequestBody requestFile = null;
                    if (selectedFileUri != null) {
                        try {
                            File file = getFileFromUri(selectedFileUri);
                            requestFile = RequestBody.create(MediaType.parse("application/pdf"), file);
                        } catch (Exception e) {
                            Toast.makeText(this, "Gagal memproses file lampiran", Toast.LENGTH_SHORT).show();
                            return;
                        }
                    }
                    
                    addViewModel.submitGuidanceWithFile(token, proposalId, tanggal, catatan, requestFile);
                } else {
                    Toast.makeText(this, "Akses tidak valid", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadLogs();
    }
    
    private void loadLogs() {
        String token = prefsManager.getToken();
        if (proposalId != -1 && token != null && !token.isEmpty()) {
            viewModel.loadLogs(token, proposalId);
        }
    }

    private void setupObservers() {
        // Muat Observer untuk Log
        viewModel.getIsLoading().observe(this, isLoading -> {
            if (binding.progressBar != null) {
                // Jika melakukan pull-to-refresh, sembunyikan sementara daftar log
                // Layout baru memiliki progress bar di form, mari gunakan itu
            }
        });

        viewModel.getErrorMessage().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getLogs().observe(this, logs -> {
            if (logs != null && !logs.isEmpty()) {
                adapter.setLogs(logs);
                binding.rvGuidance.setVisibility(View.VISIBLE);
                binding.tvEmpty.setVisibility(View.GONE);
            } else {
                binding.rvGuidance.setVisibility(View.GONE);
                binding.tvEmpty.setVisibility(View.VISIBLE);
            }
        });
        
        // Muat Observer untuk Menambah Log
        addViewModel.getIsLoading().observe(this, isLoading -> {
            if(binding.progressBar != null) {
                binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            }
            if(binding.btnSubmit != null) {
                binding.btnSubmit.setEnabled(!isLoading);
            }
        });

        addViewModel.getErrorMessage().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            }
        });

        addViewModel.getSuccessSubmit().observe(this, success -> {
            if (success) {
                Toast.makeText(this, "Berhasil menambahkan log bimbingan!", Toast.LENGTH_SHORT).show();
                binding.etCatatan.setText(""); // clear form
                selectedFileUri = null;
                if (binding.tvFileName != null) {
                    binding.tvFileName.setText("Belum ada file");
                }
                loadLogs(); // reload table
            }
        });
    }

    private String getFileName(Uri uri) {
        String result = null;
        if (uri.getScheme().equals("content")) {
            try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if(idx >= 0) {
                        result = cursor.getString(idx);
                    }
                }
            }
        }
        if (result == null) {
            result = uri.getPath();
            int cut = result.lastIndexOf('/');
            if (cut != -1) {
                result = result.substring(cut + 1);
            }
        }
        return result;
    }

    private File getFileFromUri(Uri uri) throws Exception {
        InputStream inputStream = getContentResolver().openInputStream(uri);
        String fileName = getFileName(uri);
        File tempFile = new File(getCacheDir(), fileName);
        
        try (OutputStream outputStream = new FileOutputStream(tempFile)) {
            byte[] buffer = new byte[4096];
            int length;
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }
        }
        return tempFile;
    }
}


