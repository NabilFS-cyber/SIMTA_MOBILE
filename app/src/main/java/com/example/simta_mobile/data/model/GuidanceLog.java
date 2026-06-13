package com.example.simta_mobile.data.model;

public class GuidanceLog {
    private int id;
    private int proposal_id;
    private String tanggal;
    private String catatan;
    private String status_validasi;
    private String status_revisi;
    private String catatan_dosen;
    private String file_lampiran;

    public int getId() { return id; }
    public String getTanggal() { return tanggal; }
    public String getCatatan() { return catatan; }
    public String getStatusValidasi() { return status_validasi; }
    public String getStatusRevisi() { return status_revisi; }
    public String getCatatanDosen() { return catatan_dosen; }
    public String getFileLampiran() { return file_lampiran; }
}
