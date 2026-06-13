package com.example.simta_mobile.data.model;

public class VerifyDocumentRequest {
    private String status;
    private String catatan_dosen;

    public VerifyDocumentRequest(String status) {
        this.status = status;
        this.catatan_dosen = null;
    }

    public VerifyDocumentRequest(String status, String catatan_dosen) {
        this.status = status;
        this.catatan_dosen = catatan_dosen;
    }
}
