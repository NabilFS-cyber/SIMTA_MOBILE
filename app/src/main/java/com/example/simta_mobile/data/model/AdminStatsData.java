package com.example.simta_mobile.data.model;

import com.google.gson.annotations.SerializedName;

public class AdminStatsData {
    @SerializedName("dokumen_pending")
    private int dokumenPending;
    @SerializedName("jadwal_sidang_hari_ini")
    private int jadwalSidangHariIni;
    @SerializedName("total_users_aktif")
    private int totalUsersAktif;

    public int getDokumenPending() { return dokumenPending; }
    public int getJadwalSidangHariIni() { return jadwalSidangHariIni; }
    public int getTotalUsersAktif() { return totalUsersAktif; }
}
