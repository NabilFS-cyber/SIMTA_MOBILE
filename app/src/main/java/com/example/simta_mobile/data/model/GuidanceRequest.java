package com.example.simta_mobile.data.model;

public class GuidanceRequest {
    private int proposal_id;
    private String tanggal;
    private String catatan;
    private String file_lampiran;

    public GuidanceRequest(int proposal_id, String tanggal, String catatan, String file_lampiran) {
        this.proposal_id = proposal_id;
        this.tanggal = tanggal;
        this.catatan = catatan;
        this.file_lampiran = file_lampiran;
    }
}
