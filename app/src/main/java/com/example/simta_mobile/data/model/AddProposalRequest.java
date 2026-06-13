package com.example.simta_mobile.data.model;

public class AddProposalRequest {
    private String mhs_id;
    private String judul;
    private String deskripsi;
    private String file_path;

    private String dsn_id;
    private String status;

    public AddProposalRequest(String mhs_id, String judul, String deskripsi, String file_path, String dsn_id) {
        this.mhs_id = mhs_id;
        this.judul = judul;
        this.deskripsi = deskripsi;
        this.file_path = file_path;
        this.dsn_id = dsn_id;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
