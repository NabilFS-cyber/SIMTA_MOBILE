package com.example.simta_mobile.ui.document;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.simta_mobile.databinding.ActivityUploadDocumentBinding;
import com.example.simta_mobile.utils.SharedPrefsManager;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;

public class UploadDocumentActivity extends AppCompatActivity {
    private ActivityUploadDocumentBinding binding;
    private UploadDocumentViewModel viewModel;
    private SharedPrefsManager prefsManager;
    private int proposalId = -1;
    private Uri selectedFileUri = null;
    private DocumentHistoryAdapter adapter;

    private final ActivityResultLauncher<Intent> filePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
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
        binding = ActivityUploadDocumentBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        prefsManager = new SharedPrefsManager(this);
        proposalId = getIntent().getIntExtra("PROPOSAL_ID", -1);

        binding.toolbar.setNavigationOnClickListener(v -> finish());
        
        viewModel = new ViewModelProvider(this).get(UploadDocumentViewModel.class);
        
        adapter = new DocumentHistoryAdapter(new java.util.ArrayList<>());
        binding.rvDocuments.setAdapter(adapter);

        setupObservers();

        String token = prefsManager.getToken();
        if (token != null && proposalId != -1) {
            viewModel.fetchDocuments(token, proposalId);
        }

        binding.btnPilihFile.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("application/pdf");
            filePickerLauncher.launch(intent);
        });

        binding.btnSubmit.setOnClickListener(v -> {
            String jenis = binding.etJenisDokumen.getText().toString().trim();
            if (jenis.isEmpty()) {
                binding.etJenisDokumen.setError("Jenis dokumen tidak boleh kosong");
                return;
            }
            if (selectedFileUri == null) {
                Toast.makeText(this, "Pilih file PDF terlebih dahulu", Toast.LENGTH_SHORT).show();
                return;
            }

            String currentToken = prefsManager.getToken();
            if (currentToken != null && proposalId != -1) {
                try {
                    binding.btnSubmit.setEnabled(false);
                    binding.btnSubmit.setText("Mengunggah...");
                    File file = getFileFromUri(selectedFileUri);
                    RequestBody requestFile = RequestBody.create(MediaType.parse("application/pdf"), file);
                    
                    viewModel.uploadAndRecord(currentToken, proposalId, requestFile, jenis);
                } catch (Exception e) {
                    binding.btnSubmit.setEnabled(true);
                    binding.btnSubmit.setText("Unggah Dokumen");
                    Toast.makeText(this, "Gagal memproses file", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void setupObservers() {
        viewModel.getIsLoading().observe(this, isLoading -> {
            binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            if (!isLoading) {
                binding.btnSubmit.setEnabled(true);
                binding.btnSubmit.setText("Unggah Dokumen");
            }
        });

        viewModel.getErrorMessage().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_LONG).show();
            }
        });

        viewModel.getSuccessSubmit().observe(this, success -> {
            if (success) {
                Toast.makeText(this, "Berhasil mengunggah dokumen!", Toast.LENGTH_SHORT).show();
                String token = prefsManager.getToken();
                if (token != null && proposalId != -1) {
                    viewModel.fetchDocuments(token, proposalId);
                }
            }
        });

        viewModel.getDocumentList().observe(this, documents -> {
            if (documents != null && !documents.isEmpty()) {
                binding.tvEmpty.setVisibility(View.GONE);
                binding.rvDocuments.setVisibility(View.VISIBLE);
                adapter.updateData(documents);

                // Lock the form if the latest document is pending or approved
                String latestStatus = documents.get(0).getStatus();
                if (latestStatus == null) latestStatus = "pending";

                if (latestStatus.equals("pending") || latestStatus.equals("menunggu_verifikasi") || latestStatus.equals("verified") || latestStatus.equals("disetujui") || latestStatus.equals("acc")) {
                    lockUploadForm(latestStatus);
                } else {
                    unlockUploadForm(); // rejected
                }
            } else {
                binding.tvEmpty.setVisibility(View.VISIBLE);
                binding.rvDocuments.setVisibility(View.GONE);
                unlockUploadForm();
            }
        });
    }

    private void lockUploadForm(String status) {
        binding.cardLockedWarning.setVisibility(View.VISIBLE);
        binding.cardUploadForm.setVisibility(View.GONE);

        if ("verified".equals(status) || "disetujui".equals(status) || "acc".equals(status)) {
            binding.tvLockedTitle.setText("Dokumen Disetujui");
            binding.tvLockedDesc.setText("Dokumen akhir Anda telah disetujui oleh admin. Tidak perlu mengunggah ulang.");
            binding.ivLockedIcon.setImageResource(android.R.drawable.ic_dialog_info);
            binding.cardLockedWarning.setStrokeColor(android.graphics.Color.parseColor("#10B981")); // Emerald 500
            binding.cardLockedWarning.setCardBackgroundColor(android.graphics.Color.parseColor("#D1FAE5")); // Emerald 100
            binding.tvLockedTitle.setTextColor(android.graphics.Color.parseColor("#047857"));
            binding.tvLockedDesc.setTextColor(android.graphics.Color.parseColor("#065F46"));
        } else {
            binding.tvLockedTitle.setText("Menunggu Verifikasi");
            binding.tvLockedDesc.setText("Dokumen Anda sedang menunggu proses verifikasi oleh admin. Harap tunggu hasilnya sebelum mengunggah kembali.");
            binding.ivLockedIcon.setImageResource(android.R.drawable.ic_menu_recent_history);
            binding.cardLockedWarning.setStrokeColor(android.graphics.Color.parseColor("#3B82F6")); // Blue 500
            binding.cardLockedWarning.setCardBackgroundColor(android.graphics.Color.parseColor("#DBEAFE")); // Blue 100
            binding.tvLockedTitle.setTextColor(android.graphics.Color.parseColor("#1D4ED8"));
            binding.tvLockedDesc.setTextColor(android.graphics.Color.parseColor("#1E3A8A"));
        }
    }

    private void unlockUploadForm() {
        binding.cardLockedWarning.setVisibility(View.GONE);
        binding.cardUploadForm.setVisibility(View.VISIBLE);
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

