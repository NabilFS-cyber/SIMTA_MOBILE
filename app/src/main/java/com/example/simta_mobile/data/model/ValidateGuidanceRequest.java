package com.example.simta_mobile.data.model;

public class ValidateGuidanceRequest {
    private String status_validasi;
    private String status_revisi;
    private String catatan_dosen;

    public ValidateGuidanceRequest(String status_validasi, String status_revisi, String catatan_dosen) {
        this.status_validasi = status_validasi;
        this.status_revisi = status_revisi;
        this.catatan_dosen = catatan_dosen;
    }
}
