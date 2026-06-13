package com.example.simta_mobile.data.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class MonitoringResponse {
    private boolean success;
    private MonitoringData data;

    public boolean isSuccess() { return success; }
    public MonitoringData getData() { return data; }

    public static class MonitoringData {
        private Integer proposal_id;
        private String judul_ta;
        private String deskripsi;
        private String nama_dosen;
        private String status_sempro;
        private String status_semhas;
        private String status_sidang;
        private StatusKeseluruhan status_keseluruhan;
        private int statistik_bimbingan;
        private int bimbingan_divalidasi;
        private int bimbingan_acc;
        private List<Schedule> info_ujian;
        private String nilai_akhir;
        private Document dokumen_terakhir;

        public Integer getProposalId() { return proposal_id; }
        public String getJudulTa() { return judul_ta; }
        public String getDeskripsi() { return deskripsi; }
        public String getNamaDosen() { return nama_dosen; }
        public String getStatusSempro() { return status_sempro; }
        public String getStatusSemhas() { return status_semhas; }
        public String getStatusSidang() { return status_sidang; }
        public StatusKeseluruhan getStatusKeseluruhan() { return status_keseluruhan; }
        public int getStatistikBimbingan() { return statistik_bimbingan; }
        public int getBimbinganDivalidasi() { return bimbingan_divalidasi; }
        public int getBimbinganAcc() { return bimbingan_acc; }
        public List<Schedule> getInfoUjian() { return info_ujian; }
        public String getNilaiAkhir() { return nilai_akhir; }
        public Document getDokumenTerakhir() { return dokumen_terakhir; }
    }

    public static class StatusKeseluruhan {
        private String proposal;
        private String dokumen_akhir;

        public String getProposal() { return proposal; }
        public String getDokumenAkhir() { return dokumen_akhir; }
    }
}
