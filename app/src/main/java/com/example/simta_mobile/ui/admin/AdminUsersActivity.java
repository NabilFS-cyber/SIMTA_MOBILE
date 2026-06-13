package com.example.simta_mobile.ui.admin;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import com.example.simta_mobile.utils.SweetAlertUtils;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.simta_mobile.R;
import com.example.simta_mobile.data.model.BaseResponse;
import com.example.simta_mobile.data.model.LoginResponse.UserData;
import com.example.simta_mobile.databinding.ActivityAdminUsersBinding;
import com.example.simta_mobile.network.RetrofitClient;
import com.example.simta_mobile.network.ApiService;
import com.example.simta_mobile.utils.SharedPrefsManager;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminUsersActivity extends AppCompatActivity {

    private ActivityAdminUsersBinding binding;
    private UserAdapter adapter;
    private SharedPrefsManager prefsManager;
    private ApiService apiService;
    private List<UserData> allUsers = new ArrayList<>();
    
    private final String[] roles = {"Semua Role", "mhs", "dsn", "koor", "kaprodi", "admin"};
    private String selectedFilter = "Semua Role";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAdminUsersBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        prefsManager = new SharedPrefsManager(this);
        apiService = RetrofitClient.getClient().create(ApiService.class);

        binding.toolbar.setNavigationOnClickListener(v -> onBackPressed());

        adapter = new UserAdapter(prefsManager.getUserId(), new UserAdapter.OnUserClickListener() {
            @Override
            public void onEdit(UserData user) {
                showUserForm(user);
            }

            @Override
            public void onResetPassword(UserData user) {
                confirmResetPassword(user);
            }

            @Override
            public void onResetData(UserData user) {
                showResetDataConfirmation(user);
            }
        });
        
        binding.rvUsers.setLayoutManager(new LinearLayoutManager(this));
        binding.rvUsers.setAdapter(adapter);

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, roles);
        binding.spinnerRoleFilter.setAdapter(spinnerAdapter);
        binding.spinnerRoleFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedFilter = roles[position];
                applyFilter();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        binding.btnAddUser.setOnClickListener(v -> showUserForm(null));
        binding.swipeRefresh.setOnRefreshListener(this::loadUsers);
        
        if (binding.cardResetGlobal != null) {
            binding.cardResetGlobal.setOnClickListener(v -> showGlobalResetDialog());
        }

        loadUsers();
    }

    private void loadUsers() {
        binding.swipeRefresh.setRefreshing(true);
        String token = "Bearer " + prefsManager.getToken();
        
        apiService.getAllUsers(token).enqueue(new Callback<List<UserData>>() {
            @Override
            public void onResponse(Call<List<UserData>> call, Response<List<UserData>> response) {
                binding.swipeRefresh.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null) {
                    allUsers = response.body();
                    applyFilter();
                } else {
                    SweetAlertUtils.show(AdminUsersActivity.this, SweetAlertUtils.AlertType.ERROR, "Gagal", "Gagal mengambil data pengguna", "OK", null);
                }
            }

            @Override
            public void onFailure(Call<List<UserData>> call, Throwable t) {
                binding.swipeRefresh.setRefreshing(false);
                SweetAlertUtils.show(AdminUsersActivity.this, SweetAlertUtils.AlertType.ERROR, "Koneksi Error", t.getMessage(), "OK", null);
            }
        });
    }

    private void applyFilter() {
        if ("Semua Role".equals(selectedFilter)) {
            adapter.setUsers(allUsers);
            return;
        }
        
        List<UserData> filteredList = new ArrayList<>();
        for (UserData user : allUsers) {
            if (selectedFilter.equalsIgnoreCase(user.getRole())) {
                filteredList.add(user);
            }
        }
        adapter.setUsers(filteredList);
    }

    private void showUserForm(UserData user) {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.bottom_sheet_user_form, null);
        dialog.setContentView(view);

        TextInputEditText etName = view.findViewById(R.id.etName);
        TextInputEditText etEmail = view.findViewById(R.id.etEmail);
        TextInputEditText etNimNip = view.findViewById(R.id.etNimNip);
        TextInputEditText etPassword = view.findViewById(R.id.etPassword);
        TextInputLayout layoutPassword = view.findViewById(R.id.layoutPassword);
        android.widget.Spinner spinnerRole = view.findViewById(R.id.spinnerRole);
        MaterialButton btnSimpan = view.findViewById(R.id.btnSimpan);

        String[] roleOptions = {"mhs", "dsn", "koor", "kaprodi", "admin"};
        ArrayAdapter<String> roleAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, roleOptions);
        spinnerRole.setAdapter(roleAdapter);

        if (user != null) {
            // Mode Edit
            etName.setText(user.getName());
            etEmail.setText(user.getEmail());
            etNimNip.setText(user.getNimNip());
            layoutPassword.setVisibility(View.GONE); // Edit sandi lewat tombol terpisah
            
            for (int i = 0; i < roleOptions.length; i++) {
                if (roleOptions[i].equalsIgnoreCase(user.getRole())) {
                    spinnerRole.setSelection(i);
                    break;
                }
            }
            ((android.widget.TextView) view.findViewById(R.id.tvTitle)).setText("Edit Pengguna");
        }

        btnSimpan.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String nimnip = etNimNip.getText().toString().trim();
            String role = spinnerRole.getSelectedItem().toString();
            String pass = etPassword.getText().toString().trim();

            if (name.isEmpty() || email.isEmpty() || nimnip.isEmpty()) {
                SweetAlertUtils.show(this, SweetAlertUtils.AlertType.WARNING, "Peringatan", "Nama, Email, dan NIM/NIP wajib diisi!", "OK", null);
                return;
            }

            JsonObject req = new JsonObject();
            req.addProperty("p_name", name);
            req.addProperty("p_email", email);
            req.addProperty("p_role", role);
            req.addProperty("p_nim_nip", nimnip);

            String token = "Bearer " + prefsManager.getToken();
            btnSimpan.setText("Menyimpan...");
            btnSimpan.setEnabled(false);

            if (user == null) {
                // Tambah Pengguna
                if (pass.isEmpty() || pass.length() < 6) {
                    SweetAlertUtils.show(this, SweetAlertUtils.AlertType.WARNING, "Peringatan", "Password baru minimal 6 karakter!", "OK", null);
                    btnSimpan.setText("Simpan Data");
                    btnSimpan.setEnabled(true);
                    return;
                }
                req.addProperty("p_password", pass);

                apiService.adminCreateUser(token, req).enqueue(new Callback<BaseResponse>() {
                    @Override
                    public void onResponse(Call<BaseResponse> call, Response<BaseResponse> response) {
                        dialog.dismiss();
                        if (response.isSuccessful()) {
                            SweetAlertUtils.show(AdminUsersActivity.this, SweetAlertUtils.AlertType.SUCCESS, "Berhasil", "Pengguna baru telah ditambahkan", "OK", null);
                            loadUsers();
                        } else {
                            SweetAlertUtils.show(AdminUsersActivity.this, SweetAlertUtils.AlertType.ERROR, "Gagal", "Gagal menambahkan pengguna", "OK", null);
                        }
                    }
                    @Override
                    public void onFailure(Call<BaseResponse> call, Throwable t) {
                        dialog.dismiss();
                        SweetAlertUtils.show(AdminUsersActivity.this, SweetAlertUtils.AlertType.ERROR, "Koneksi Error", t.getMessage(), "OK", null);
                    }
                });
            } else {
                // Edit Pengguna
                req.addProperty("p_user_id", user.getId());
                req.addProperty("p_password", ""); // Kosongkan password saat update

                apiService.adminUpdateUser(token, req).enqueue(new Callback<BaseResponse>() {
                    @Override
                    public void onResponse(Call<BaseResponse> call, Response<BaseResponse> response) {
                        dialog.dismiss();
                        if (response.isSuccessful()) {
                            SweetAlertUtils.show(AdminUsersActivity.this, SweetAlertUtils.AlertType.SUCCESS, "Berhasil", "Data pengguna telah diperbarui", "OK", null);
                            loadUsers();
                        } else {
                            SweetAlertUtils.show(AdminUsersActivity.this, SweetAlertUtils.AlertType.ERROR, "Gagal", "Gagal memperbarui pengguna", "OK", null);
                        }
                    }
                    @Override
                    public void onFailure(Call<BaseResponse> call, Throwable t) {
                        dialog.dismiss();
                        SweetAlertUtils.show(AdminUsersActivity.this, SweetAlertUtils.AlertType.ERROR, "Koneksi Error", t.getMessage(), "OK", null);
                    }
                });
            }
        });

        dialog.show();
    }

    private void confirmResetPassword(UserData user) {
        SweetAlertUtils.show(this, SweetAlertUtils.AlertType.INFO, "Reset Sandi", 
            "Anda yakin ingin mengatur ulang kata sandi " + user.getName() + " menjadi 'password123'?",
            "Ya, Reset", dialog -> {
                dialog.dismiss();
                JsonObject req = new JsonObject();
                req.addProperty("p_user_id", user.getId());
                req.addProperty("p_new_password", "password123");
                apiService.adminResetPassword("Bearer " + prefsManager.getToken(), req).enqueue(new Callback<BaseResponse>() {
                    @Override
                    public void onResponse(Call<BaseResponse> call, Response<BaseResponse> response) {
                        if (response.isSuccessful()) {
                            SweetAlertUtils.show(AdminUsersActivity.this, SweetAlertUtils.AlertType.SUCCESS, "Berhasil", "Sandi direset ke password123", "OK", null);
                        } else {
                            String errMsg = "Gagal mereset sandi";
                            try {
                                if (response.errorBody() != null) errMsg = response.errorBody().string();
                            } catch (Exception e) {}
                            SweetAlertUtils.show(AdminUsersActivity.this, SweetAlertUtils.AlertType.ERROR, "Gagal", errMsg, "OK", null);
                        }
                    }

                    @Override
                    public void onFailure(Call<BaseResponse> call, Throwable t) {
                        Toast.makeText(AdminUsersActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
            });
    }

    private void showResetDataConfirmation(UserData user) {
        SweetAlertUtils.show(this, SweetAlertUtils.AlertType.WARNING, "Reset Akademik", 
            "Yakin ingin menghapus seluruh data akademik " + user.getName() + "? Aksi ini tidak bisa dibatalkan!",
            "Ya, Bersihkan", dialog -> {
                dialog.dismiss();
                binding.swipeRefresh.setRefreshing(true);
                JsonObject request = new JsonObject();
                request.addProperty("p_user_id", user.getId());

                apiService.adminResetUser("Bearer " + prefsManager.getToken(), request).enqueue(new Callback<BaseResponse>() {
                    @Override
                    public void onResponse(Call<BaseResponse> call, Response<BaseResponse> response) {
                        binding.swipeRefresh.setRefreshing(false);
                        if (response.isSuccessful()) {
                            SweetAlertUtils.show(AdminUsersActivity.this, SweetAlertUtils.AlertType.SUCCESS, "Berhasil", "Data akademik telah dikosongkan", "OK", null);
                            loadUsers();
                        } else {
                            String errMsg = "Gagal membersihkan data";
                            try {
                                if (response.errorBody() != null) {
                                    errMsg = response.errorBody().string();
                                }
                            } catch (Exception e) {}
                            SweetAlertUtils.show(AdminUsersActivity.this, SweetAlertUtils.AlertType.ERROR, "Gagal", errMsg, "OK", null);
                        }
                    }

                    @Override
                    public void onFailure(Call<BaseResponse> call, Throwable t) {
                        binding.swipeRefresh.setRefreshing(false);
                        Toast.makeText(AdminUsersActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
            });
    }

    private void showGlobalResetDialog() {
        SweetAlertUtils.show(this, SweetAlertUtils.AlertType.WARNING, "⚠️ PERINGATAN BAHAYA", 
            "Anda yakin ingin mereset SELURUH data akademik secara global? Tindakan ini akan MENGHAPUS SEMUA proposal, dokumen, dan jadwal sidang. Aksi ini TIDAK BISA DIBATALKAN!",
            "YA, RESET SEMUANYA", dialog -> {
                dialog.dismiss();
                executeGlobalReset();
            });
    }
    
    private void executeGlobalReset() {
        binding.progressBar.setVisibility(View.VISIBLE);
        apiService.adminResetGlobal("Bearer " + prefsManager.getToken(), new com.google.gson.JsonObject()).enqueue(new Callback<BaseResponse>() {
            @Override
            public void onResponse(Call<BaseResponse> call, Response<BaseResponse> response) {
                binding.progressBar.setVisibility(View.GONE);
                if (response.isSuccessful()) {
                    SweetAlertUtils.show(AdminUsersActivity.this, SweetAlertUtils.AlertType.SUCCESS, "Berhasil!", "Reset Global berhasil dilakukan.", "OK", null);
                    loadUsers();
                } else {
                    String errMsg = "Gagal melakukan reset global.";
                    try {
                        if (response.errorBody() != null) errMsg = response.errorBody().string();
                    } catch (Exception e) {}
                    SweetAlertUtils.show(AdminUsersActivity.this, SweetAlertUtils.AlertType.ERROR, "Gagal", errMsg, "OK", null);
                }
            }

            @Override
            public void onFailure(Call<BaseResponse> call, Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
                SweetAlertUtils.show(AdminUsersActivity.this, SweetAlertUtils.AlertType.ERROR, "Error", t.getMessage(), "OK", null);
            }
        });
    }
}
