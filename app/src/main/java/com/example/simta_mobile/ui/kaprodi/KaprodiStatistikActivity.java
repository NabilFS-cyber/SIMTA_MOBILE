package com.example.simta_mobile.ui.kaprodi;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.simta_mobile.databinding.ActivityKaprodiStatistikBinding;
import com.example.simta_mobile.utils.SharedPrefsManager;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.interfaces.datasets.IBarDataSet;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class KaprodiStatistikActivity extends AppCompatActivity {
    private ActivityKaprodiStatistikBinding binding;
    private KaprodiDashboardViewModel viewModel;
    private SharedPrefsManager prefsManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityKaprodiStatistikBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        if (binding.toolbar != null) {
            binding.toolbar.setNavigationOnClickListener(v -> finish());
        }

        prefsManager = new SharedPrefsManager(this);
        viewModel = new ViewModelProvider(this).get(KaprodiDashboardViewModel.class);

        setupObservers();

        String token = prefsManager.getToken();
        if (token != null) {
            viewModel.loadStats(token);
        }
    }

    private void setupObservers() {
        viewModel.getIsLoading().observe(this, isLoading -> {
            if (binding.progressBar != null) binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        });

        viewModel.getErrorMessage().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getStats().observe(this, stats -> {
            if (stats != null) {
                // Isi 3 kartu teratas
                if (binding.tvStatMhsAktif != null) binding.tvStatMhsAktif.setText(String.valueOf(stats.getMahasiswaAktif()));
                if (binding.tvStatProposal != null) binding.tvStatProposal.setText(String.valueOf(stats.getProposalDisetujui()));
                if (binding.tvStatLulus != null) binding.tvStatLulus.setText(String.valueOf(stats.getLulus()));

                // Inisialisasi Grafik
                setupChart(
                    stats.getMahasiswaAktif(), 
                    stats.getProposalDisetujui(), 
                    stats.getSeminar(), 
                    stats.getUjian(), 
                    stats.getLulus()
                );
            }
        });
    }

    private void setupChart(int aktif, int proposal, int seminar, int ujian, int lulus) {
        if (binding.barChart == null) return;

        ArrayList<BarEntry> entries1 = new ArrayList<>();
        entries1.add(new BarEntry(0f, aktif));
        
        ArrayList<BarEntry> entries2 = new ArrayList<>();
        entries2.add(new BarEntry(1f, proposal));
        
        ArrayList<BarEntry> entries3 = new ArrayList<>();
        entries3.add(new BarEntry(2f, seminar));
        
        ArrayList<BarEntry> entries4 = new ArrayList<>();
        entries4.add(new BarEntry(3f, ujian));
        
        ArrayList<BarEntry> entries5 = new ArrayList<>();
        entries5.add(new BarEntry(4f, lulus));

        BarDataSet set1 = new BarDataSet(entries1, "Mahasiswa Aktif");
        set1.setColor(Color.parseColor("#10B981")); // Emerald 500

        BarDataSet set2 = new BarDataSet(entries2, "Proposal Disetujui");
        set2.setColor(Color.parseColor("#059669")); // Emerald 600

        BarDataSet set3 = new BarDataSet(entries3, "Seminar");
        set3.setColor(Color.parseColor("#3B82F6")); // Blue 500

        BarDataSet set4 = new BarDataSet(entries4, "Sidang");
        set4.setColor(Color.parseColor("#F59E0B")); // Amber 500

        BarDataSet set5 = new BarDataSet(entries5, "Lulus");
        set5.setColor(Color.parseColor("#8B5CF6")); // Violet 500

        set1.setValueTextSize(12f);
        set2.setValueTextSize(12f);
        set3.setValueTextSize(12f);
        set4.setValueTextSize(12f);
        set5.setValueTextSize(12f);

        List<IBarDataSet> dataSets = new ArrayList<>();
        dataSets.add(set1);
        dataSets.add(set2);
        dataSets.add(set3);
        dataSets.add(set4);
        dataSets.add(set5);

        BarData data = new BarData(dataSets);
        data.setBarWidth(0.6f);

        binding.barChart.setData(data);

        // Konfigurasi Sumbu X
        XAxis xAxis = binding.barChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        String[] labels = {"Mhs Aktif", "Proposal", "Seminar", "Sidang", "Lulus"};
        xAxis.setValueFormatter(new IndexAxisValueFormatter(Arrays.asList(labels)));
        xAxis.setGranularity(1f);
        xAxis.setLabelCount(5);

        // Adjust Legend and Offsets
        com.github.mikephil.charting.components.Legend legend = binding.barChart.getLegend();
        legend.setVerticalAlignment(com.github.mikephil.charting.components.Legend.LegendVerticalAlignment.BOTTOM);
        legend.setHorizontalAlignment(com.github.mikephil.charting.components.Legend.LegendHorizontalAlignment.CENTER);
        legend.setOrientation(com.github.mikephil.charting.components.Legend.LegendOrientation.HORIZONTAL);
        legend.setDrawInside(false);
        legend.setYOffset(10f);
        legend.setWordWrapEnabled(true);

        binding.barChart.setExtraBottomOffset(20f); // Add extra space at the bottom for legend

        binding.barChart.getAxisLeft().setAxisMinimum(0f);
        binding.barChart.getAxisLeft().setGranularity(1f); // To prevent decimals
        binding.barChart.getAxisRight().setEnabled(false);
        binding.barChart.getDescription().setEnabled(false);
        binding.barChart.animateY(1000);
        binding.barChart.invalidate(); // Refresh chart
    }
}


