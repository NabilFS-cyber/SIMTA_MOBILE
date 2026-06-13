package com.example.simta_mobile.data.model;

public class Schedule {
    @com.google.gson.annotations.SerializedName("id")
    private int id;
    
    @com.google.gson.annotations.SerializedName("proposal_id")
    private int proposalId;
    
    @com.google.gson.annotations.SerializedName("tanggal")
    private String tanggal;
    
    @com.google.gson.annotations.SerializedName("waktu")
    private String waktu;
    
    @com.google.gson.annotations.SerializedName("ruang")
    private String ruang;
    
    @com.google.gson.annotations.SerializedName("jenis_sidang")
    private String jenisSidang;
    
    @com.google.gson.annotations.SerializedName("proposals")
    private Proposal proposal;

    public int getId() { return id; }
    public int getProposalId() { return proposalId; }
    public String getTanggal() { return tanggal; }
    public String getWaktu() { return waktu; }
    public String getRuang() { return ruang; }
    public String getJenisSidang() { return jenisSidang; }
    public Proposal getProposal() { return proposal; }
}
