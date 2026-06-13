package com.example.simta_mobile.data.model;

public class AddScheduleRequest {
    private int proposal_id;
    private String tanggal;
    private String waktu;
    private String ruang;
    private String jenis_sidang;

    public AddScheduleRequest(int proposal_id, String tanggal, String waktu, String ruang, String jenis_sidang) {
        this.proposal_id = proposal_id;
        this.tanggal = tanggal;
        this.waktu = waktu;
        this.ruang = ruang;
        this.jenis_sidang = jenis_sidang;
    }
}
