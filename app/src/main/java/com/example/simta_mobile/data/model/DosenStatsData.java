package com.example.simta_mobile.data.model;

import com.google.gson.annotations.SerializedName;

public class DosenStatsData {
    @SerializedName("mahasiswa_bimbingan")
    private int mahasiswaBimbingan;

    @SerializedName("proposal_baru")
    private int proposalBaru;

    @SerializedName("menunggu_validasi")
    private int menungguValidasi;

    @SerializedName("layak_seminar_proposal")
    private int layakSeminarProposal;

    @SerializedName("layak_seminar_hasil")
    private int layakSeminarHasil;

    @SerializedName("layak_sidang")
    private int layakSidang;

    @SerializedName("selesai")
    private int selesai;

    public int getMahasiswaBimbingan() { return mahasiswaBimbingan; }
    public int getProposalBaru() { return proposalBaru; }
    public int getMenungguValidasi() { return menungguValidasi; }
    public int getLayakSeminarProposal() { return layakSeminarProposal; }
    public int getLayakSeminarHasil() { return layakSeminarHasil; }
    public int getLayakSidang() { return layakSidang; }
    public int getSelesai() { return selesai; }
}
