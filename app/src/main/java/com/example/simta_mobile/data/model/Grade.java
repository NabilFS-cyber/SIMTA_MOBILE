package com.example.simta_mobile.data.model;

import com.google.gson.annotations.SerializedName;

public class Grade {
    @SerializedName("id")
    private Integer id;

    @SerializedName("proposal_id")
    private Integer proposalId;

    @SerializedName("jenis_sidang")
    private String jenisSidang;

    @SerializedName("nilai_angka")
    private Double nilaiAngka;

    @SerializedName("nilai_huruf")
    private String nilaiHuruf;

    @SerializedName("komentar")
    private String komentar;

    public Integer getId() { return id; }
    public Integer getProposalId() { return proposalId; }
    public String getJenisSidang() { return jenisSidang; }
    public Double getNilaiAngka() { return nilaiAngka; }
    public String getNilaiHuruf() { return nilaiHuruf; }
    public String getKomentar() { return komentar; }
}
