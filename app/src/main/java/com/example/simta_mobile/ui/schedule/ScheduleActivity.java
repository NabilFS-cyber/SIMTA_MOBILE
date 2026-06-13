package com.example.simta_mobile.ui.schedule;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.simta_mobile.R;
import com.example.simta_mobile.data.model.GradeListResponse;
import com.example.simta_mobile.databinding.ActivityScheduleBinding;
import com.example.simta_mobile.data.model.MonitoringResponse;
import com.example.simta_mobile.data.model.Schedule;
import com.example.simta_mobile.network.ApiService;
import com.example.simta_mobile.network.RetrofitClient;
import com.example.simta_mobile.utils.SharedPrefsManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ScheduleActivity extends AppCompatActivity {
    private ActivityScheduleBinding binding;
    private SharedPrefsManager prefsManager;
    private int proposalId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityScheduleBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        prefsManager = new SharedPrefsManager(this);
        proposalId = getIntent().getIntExtra("PROPOSAL_ID", -1);

        binding.toolbar.setNavigationOnClickListener(v -> finish());
        
        loadData();
    }

    private void loadData() {
        String token = prefsManager.getToken();
        String mhsId = prefsManager.getUserId();

        if (token == null || mhsId == null) return;

        binding.progressBar.setVisibility(View.VISIBLE);
        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        
        apiService.getMonitoring("Bearer " + token, new java.util.HashMap<>()).enqueue(new Callback<MonitoringResponse>() {
            @Override
            public void onResponse(Call<MonitoringResponse> call, Response<MonitoringResponse> response) {
                binding.progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    MonitoringResponse.MonitoringData data = response.body().getData();
                    apiService.getAllGrades("Bearer " + token, "eq." + proposalId).enqueue(new Callback<GradeListResponse>() {
                        @Override
                        public void onResponse(Call<GradeListResponse> call, Response<GradeListResponse> gradeResponse) {
                            java.util.Map<String, com.example.simta_mobile.data.model.Grade> gradeMap = new java.util.HashMap<>();
                            if (gradeResponse.isSuccessful() && gradeResponse.body() != null && gradeResponse.body().isSuccess()) {
                                if (gradeResponse.body().getData() != null) {
                                    for (com.example.simta_mobile.data.model.Grade g : gradeResponse.body().getData()) {
                                        gradeMap.put(g.getJenisSidang(), g);
                                    }
                                }
                            }
                            updateUI(data, gradeMap);
                        }

                        @Override
                        public void onFailure(Call<GradeListResponse> call, Throwable t) {
                            updateUI(data, new java.util.HashMap<>());
                        }
                    });
                } else {
                    Toast.makeText(ScheduleActivity.this, "Gagal memuat tahapan", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<MonitoringResponse> call, Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(ScheduleActivity.this, "Network Error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateUI(MonitoringResponse.MonitoringData data, java.util.Map<String, com.example.simta_mobile.data.model.Grade> gradeMap) {
        buildCardContent(binding.llSemproContent, "seminar_proposal", data, gradeMap);
        buildCardContent(binding.llSemhasContent, "seminar_hasil", data, gradeMap);
        buildCardContent(binding.llSidangContent, "ujian_ta", data, gradeMap);
    }

    private void buildCardContent(LinearLayout container, String key, MonitoringResponse.MonitoringData data, java.util.Map<String, com.example.simta_mobile.data.model.Grade> gradeMap) {
        container.removeAllViews();

        // Cari Jadwal
        Schedule sch = null;
        if (data.getInfoUjian() != null) {
            for (Schedule s : data.getInfoUjian()) {
                if (key.equals(s.getJenisSidang())) {
                    sch = s; break;
                }
            }
        }

        if (sch != null) {
            // Sudah terjadwal
            TextView tvSch = new TextView(this);
            String content = "Tanggal: " + sch.getTanggal() + "\nWaktu: " + sch.getWaktu() + "\nRuang: " + sch.getRuang();
            
            tvSch.setText(content);
            tvSch.setTextColor(getResources().getColor(R.color.black));
            container.setBackgroundResource(R.drawable.bg_rounded_gray);
            container.addView(tvSch);
        } else {
            // Belum terjadwal
            boolean isLayak = false;
            if ("seminar_proposal".equals(key)) {
                isLayak = "layak".equals(data.getStatusSempro());
            } else if ("seminar_hasil".equals(key)) {
                isLayak = "layak".equals(data.getStatusSemhas());
            } else if ("ujian_ta".equals(key)) {
                isLayak = "layak".equals(data.getStatusSidang());
            }

            TextView tvStatus = new TextView(this);
            if (isLayak) {
                tvStatus.setText("Status: Layak\n(Menunggu Jadwal dari Koordinator)");
                tvStatus.setTextColor(getResources().getColor(R.color.emerald_700));
            } else {
                tvStatus.setText("Status: Belum Layak");
                tvStatus.setTextColor(getResources().getColor(R.color.gray_500));
            }
            container.addView(tvStatus);
        }
    }
}


