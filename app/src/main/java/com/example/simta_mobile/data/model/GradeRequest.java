package com.example.simta_mobile.data.model;

public class GradeRequest {
    private int proposal_id;
    private String jenis_sidang;
    private double nilai_angka;
    private String nilai_huruf;
    private String komentar;

    public GradeRequest(int proposal_id, String jenis_sidang, double nilai_angka, String nilai_huruf, String komentar) {
        this.proposal_id = proposal_id;
        this.jenis_sidang = jenis_sidang;
        this.nilai_angka = nilai_angka;
        this.nilai_huruf = nilai_huruf;
        this.komentar = komentar;
    }
}
