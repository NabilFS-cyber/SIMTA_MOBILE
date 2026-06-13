package com.example.simta_mobile.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Toast;

import com.example.simta_mobile.R;
import com.example.simta_mobile.network.RetrofitClient;
import com.example.simta_mobile.network.ApiService;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.gson.JsonObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChangePasswordDialog {

    public static void show(Context context, String token) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_change_password, null);
        builder.setView(view);
        
        AlertDialog dialog = builder.create();
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        TextInputEditText etPassword = view.findViewById(R.id.etPassword);
        MaterialButton btnSimpan = view.findViewById(R.id.btnSimpan);
        MaterialButton btnBatal = view.findViewById(R.id.btnBatal);

        btnBatal.setOnClickListener(v -> dialog.dismiss());

        btnSimpan.setOnClickListener(v -> {
            String newPassword = etPassword.getText().toString().trim();
            if (newPassword.isEmpty() || newPassword.length() < 6) {
                Toast.makeText(context, "Password minimal 6 karakter!", Toast.LENGTH_SHORT).show();
                return;
            }

            btnSimpan.setText("Menyimpan...");
            btnSimpan.setEnabled(false);

            ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
            JsonObject req = new JsonObject();
            req.addProperty("password", newPassword);

            apiService.ubahPassword("Bearer " + token, req).enqueue(new Callback<JsonObject>() {
                @Override
                public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(context, "Password berhasil diubah!", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                    } else {
                        Toast.makeText(context, "Gagal mengubah password!", Toast.LENGTH_SHORT).show();
                        btnSimpan.setText("Simpan");
                        btnSimpan.setEnabled(true);
                    }
                }

                @Override
                public void onFailure(Call<JsonObject> call, Throwable t) {
                    Toast.makeText(context, "Koneksi error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    btnSimpan.setText("Simpan");
                    btnSimpan.setEnabled(true);
                }
            });
        });

        dialog.show();
    }
}
