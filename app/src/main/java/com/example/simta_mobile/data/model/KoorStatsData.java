package com.example.simta_mobile.data.model;

import com.google.gson.annotations.SerializedName;

public class KoorStatsData {
    @SerializedName("total_mhs")
    private int totalMhs;

    @SerializedName("proposal_masuk")
    private int proposalMasuk;
    
    @SerializedName("jadwal_sidang_aktif")
    private int jadwalSidangAktif;
    
    @SerializedName("dokumen_menunggu_verifikasi")
    private int dokumenMenungguVerifikasi;
    
    @SerializedName("mahasiswa_bimbingan")
    private int mahasiswaBimbingan;

    @SerializedName("layak_sidang")
    private int layakSidang;

    @SerializedName("selesai")
    private int selesai;

    public int getTotalMhs() { return totalMhs; }
    public int getProposalMasuk() { return proposalMasuk; }
    public int getJadwalSidangAktif() { return jadwalSidangAktif; }
    public int getDokumenMenungguVerifikasi() { return dokumenMenungguVerifikasi; }
    public int getMahasiswaBimbingan() { return mahasiswaBimbingan; }
    public int getLayakSidang() { return layakSidang; }
    public int getSelesai() { return selesai; }
}
