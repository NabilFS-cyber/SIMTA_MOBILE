package com.example.simta_mobile.data.model;

public class UpdateStatusRequest {
    private String status;
    private String keterangan;

    public UpdateStatusRequest(String status) {
        this.status = status;
    }

    public UpdateStatusRequest(String status, String keterangan) {
        this.status = status;
        this.keterangan = keterangan;
    }
}
