package com.example.simta_mobile.data.model;

public class Proposal {
    private int id;
    @com.google.gson.annotations.SerializedName("mhs_id")
    private String mhs_id;
    @com.google.gson.annotations.SerializedName("dsn_id")
    private String dsn_id;
    private String judul;
    private String deskripsi;
    private String status;
    private Mhs mhs;
    private Dsn dsn;
    @com.google.gson.annotations.SerializedName("status_sempro")
    private String status_sempro;
    @com.google.gson.annotations.SerializedName("status_semhas")
    private String status_semhas;
    @com.google.gson.annotations.SerializedName("status_sidang")
    private String status_sidang;
    
    @com.google.gson.annotations.SerializedName("file_path")
    private String file_path;

    public int getId() { return id; }
    public String getMhsId() { return mhs_id; }
    public String getDsnId() { return dsn_id; }
    public String getJudul() { return judul; }
    public String getDeskripsi() { return deskripsi; }
    public String getStatus() { return status; }
    public String getNamaDosen() { return dsn != null ? dsn.name : "Belum ditentukan"; }
    public String getNamaMhs() { return mhs != null ? mhs.name : "Unknown"; }
    public String getNimNip() { return mhs != null ? mhs.nim_nip : "-"; }
    public String getStatusSempro() { return status_sempro; }
    public String getStatusSemhas() { return status_semhas; }
    public String getStatusSidang() { return status_sidang; }
    public String getFilePath() { return file_path; }
    
    private String keterangan;
    public String getKeterangan() { return keterangan; }

    public static class Mhs {
        public String name;
        public String nim_nip;
    }
    public static class Dsn {
        public String name;
    }
}
