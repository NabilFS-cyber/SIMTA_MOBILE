package com.example.simta_mobile.ui.mahasiswa;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.simta_mobile.R;
import com.example.simta_mobile.databinding.ActivityMhsNilaiBinding;
import com.example.simta_mobile.data.model.Grade;
import com.example.simta_mobile.network.ApiService;
import com.example.simta_mobile.network.RetrofitClient;
import com.example.simta_mobile.utils.SharedPrefsManager;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MhsNilaiActivity extends AppCompatActivity {
    private ActivityMhsNilaiBinding binding;
    private SharedPrefsManager prefsManager;
    private int proposalId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMhsNilaiBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        prefsManager = new SharedPrefsManager(this);
        proposalId = getIntent().getIntExtra("PROPOSAL_ID", -1);

        binding.toolbar.setNavigationOnClickListener(v -> finish());
        
        loadData();
    }

    private void loadData() {
        String token = prefsManager.getToken();
        if (token == null || proposalId == -1) return;

        binding.progressBar.setVisibility(View.VISIBLE);
        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        apiService.getAllGrades("Bearer " + token, "eq." + proposalId).enqueue(new Callback<com.example.simta_mobile.data.model.GradeListResponse>() {
            @Override
            public void onResponse(Call<com.example.simta_mobile.data.model.GradeListResponse> call, Response<com.example.simta_mobile.data.model.GradeListResponse> response) {
                binding.progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    updateUI(response.body().getData());
                } else {
                    Toast.makeText(MhsNilaiActivity.this, "Gagal memuat nilai", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<com.example.simta_mobile.data.model.GradeListResponse> call, Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(MhsNilaiActivity.this, "Network Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void updateUI(List<Grade> grades) {
        buildCardContent(binding.llSemproContent, "seminar_proposal", grades);
        buildCardContent(binding.llSemhasContent, "seminar_hasil", grades);
        buildCardContent(binding.llSidangContent, "ujian_ta", grades);
    }

    private void buildCardContent(LinearLayout container, String key, List<Grade> grades) {
        container.removeAllViews();

        Grade foundGrade = null;
        if (grades != null) {
            for (Grade g : grades) {
                if (key.equals(g.getJenisSidang())) {
                    foundGrade = g; break;
                }
            }
        }

        TextView tvContent = new TextView(this);
        tvContent.setTextSize(14f);
        
        if (foundGrade != null) {
            tvContent.setTextColor(getResources().getColor(R.color.black));
            String text = "Nilai Angka: " + foundGrade.getNilaiAngka() +
                          "\nNilai Huruf: " + foundGrade.getNilaiHuruf();
            if (foundGrade.getKomentar() != null && !foundGrade.getKomentar().isEmpty()) {
                text += "\n\nKomentar Dosen:\n\"" + foundGrade.getKomentar() + "\"";
            }
            tvContent.setText(text);
        } else {
            tvContent.setTextColor(getResources().getColor(R.color.gray_500));
            tvContent.setText("Belum dinilai.");
        }
        
        container.addView(tvContent);
    }
}
