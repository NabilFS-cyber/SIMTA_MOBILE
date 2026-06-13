package com.example.simta_mobile.ui.proposal;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.simta_mobile.databinding.ActivityAddProposalBinding;
import com.example.simta_mobile.utils.SharedPrefsManager;

public class AddProposalActivity extends AppCompatActivity {

    private ActivityAddProposalBinding binding;
    private AddProposalViewModel viewModel;
    private SharedPrefsManager prefsManager;

    private android.net.Uri selectedFileUri = null;
    private String selectedDsnId = null;
    private java.util.List<com.example.simta_mobile.data.model.Dosen> dosenList = new java.util.ArrayList<>();

    private final androidx.activity.result.ActivityResultLauncher<android.content.Intent> filePickerLauncher = registerForActivityResult(
            new androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == android.app.Activity.RESULT_OK && result.getData() != null) {
                    selectedFileUri = result.getData().getData();
                    if (selectedFileUri != null) {
                        String fileName = getFileName(selectedFileUri);
                        binding.tvFileName.setText(fileName);
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddProposalBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        prefsManager = new SharedPrefsManager(this);

        binding.toolbar.setNavigationOnClickListener(v -> finish());
        
        viewModel = new ViewModelProvider(this).get(AddProposalViewModel.class);
        setupObservers();

        String token = prefsManager.getToken();
        if (token != null) {
            viewModel.loadDaftarDosen(token);
        }

        binding.spinDosen.setOnItemClickListener((parent, view, position, id) -> {
            if (dosenList != null && position < dosenList.size()) {
                selectedDsnId = dosenList.get(position).getId();
            }
        });

        binding.btnPilihFile.setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_GET_CONTENT);
            intent.setType("application/pdf");
            filePickerLauncher.launch(intent);
        });

        binding.btnSubmit.setOnClickListener(v -> {
            String judul = binding.etJudul.getText().toString().trim();
            String deskripsiAsli = binding.etDeskripsi.getText().toString().trim();
            String dosenSaranText = binding.spinDosen.getText().toString().trim();
            
            String finalDeskripsi = deskripsiAsli;
            if (!dosenSaranText.isEmpty() && !dosenSaranText.equals("-- Pilih Dosen (Opsional) --")) {
                finalDeskripsi = "📌 Usulan Dosen Pembimbing: " + dosenSaranText + "\n\n" + deskripsiAsli;
            }

            if (judul.isEmpty()) {
                binding.etJudul.setError("Judul tidak boleh kosong");
                return;
            }
            if (judul.length() < 10) {
                binding.etJudul.setError("Judul minimal 10 karakter");
                return;
            }
            
            if (deskripsiAsli.isEmpty()) {
                binding.etDeskripsi.setError("Deskripsi tidak boleh kosong");
                return;
            }
            if (deskripsiAsli.length() < 20) {
                binding.etDeskripsi.setError("Deskripsi minimal 20 karakter");
                return;
            }
            
            if (selectedFileUri == null) {
                Toast.makeText(this, "Silakan pilih file dokumen PDF", Toast.LENGTH_SHORT).show();
                return;
            }

            // Nonaktifkan tombol untuk mencegah klik berulang
            binding.btnSubmit.setEnabled(false);
            binding.btnSubmit.setText("Mengirim...");

            String submitToken = prefsManager.getToken();
            String mhsId = prefsManager.getUserId();

            if (submitToken != null && mhsId != null) {
                try {
                    okhttp3.RequestBody requestFile = null;
                    if (selectedFileUri != null) {
                        java.io.File file = getFileFromUri(selectedFileUri);
                        requestFile = okhttp3.RequestBody.create(okhttp3.MediaType.parse("application/pdf"), file);
                    }
                    int existingId = getIntent().getIntExtra("EXISTING_PROPOSAL_ID", -1);
                    viewModel.uploadAndSubmitProposal(submitToken, mhsId, judul, finalDeskripsi, requestFile, null, existingId);
                } catch (Exception e) {
                    binding.btnSubmit.setEnabled(true);
                    binding.btnSubmit.setText("Kirim Pengajuan");
                    Toast.makeText(this, "Gagal memproses file PDF", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Akses tidak valid", Toast.LENGTH_SHORT).show();
                binding.btnSubmit.setEnabled(true);
                binding.btnSubmit.setText("Kirim Pengajuan");
            }
        });
    }

    private String getFileName(android.net.Uri uri) {
        String result = null;
        if (uri.getScheme().equals("content")) {
            try (android.database.Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int idx = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME);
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

    private java.io.File getFileFromUri(android.net.Uri uri) throws Exception {
        java.io.InputStream inputStream = getContentResolver().openInputStream(uri);
        String fileName = getFileName(uri);
        java.io.File tempFile = new java.io.File(getCacheDir(), fileName);
        
        try (java.io.OutputStream outputStream = new java.io.FileOutputStream(tempFile)) {
            byte[] buffer = new byte[4096];
            int length;
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }
        }
        return tempFile;
    }

    private void setupObservers() {
        viewModel.getIsLoading().observe(this, isLoading -> {
            binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            if (!isLoading) {
                binding.btnSubmit.setEnabled(true);
                binding.btnSubmit.setText("Ajukan Proposal");
            }
        });

        viewModel.getErrorMessage().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_LONG).show();
            }
        });

        viewModel.getSuccessSubmit().observe(this, success -> {
            if (success) {
                Toast.makeText(this, "Berhasil mengajukan proposal!", Toast.LENGTH_SHORT).show();
                finish(); // Return to MainActivity
            }
        });

        viewModel.getDosenList().observe(this, dosens -> {
            if (dosens != null && !dosens.isEmpty()) {
                this.dosenList = dosens;
                java.util.List<String> dosenNames = new java.util.ArrayList<>();
                for (com.example.simta_mobile.data.model.Dosen dsn : dosens) {
                    dosenNames.add(dsn.getName() + " (" + dsn.getNimNip() + ")");
                }
                android.widget.ArrayAdapter<String> adapter = new android.widget.ArrayAdapter<>(
                        this,
                        android.R.layout.simple_dropdown_item_1line,
                        dosenNames
                );
                binding.spinDosen.setAdapter(adapter);
            }
        });
    }
}


