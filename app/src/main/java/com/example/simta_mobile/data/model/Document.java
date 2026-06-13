package com.example.simta_mobile.data.model;

public class Document {
    private int id;
    private int proposal_id;
    private String file_path;
    private String tanggal_upload;
    @com.google.gson.annotations.SerializedName("status")
    private String status;
    private String judul;
    private String mahasiswa;
    private String jenis_dokumen;
    private String catatan_dosen;
    private int versi;

    public int getId() { return id; }
    public int getProposalId() { return proposal_id; }
    public String getFilePath() { return file_path; }
    public String getTanggalUpload() { return tanggal_upload; }
    public String getStatus() { return status; }
    public String getJenisDokumen() { return jenis_dokumen; }
    public String getCatatanDosen() { return catatan_dosen; }
    public int getVersi() { return versi; }

    public Proposals getProposals() { return proposals; }

    private Proposals proposals;

    public static class Proposals {
        private String judul;
        private Mhs mhs;

        public String getJudul() { return judul; }
        public Mhs getMhs() { return mhs; }
    }

    public static class Mhs {
        private String name;

        public String getName() { return name; }
    }

    public String getJudul() { 
        return proposals != null ? proposals.getJudul() : ""; 
    }
    
    public String getMahasiswa() { 
        return (proposals != null && proposals.getMhs() != null) ? proposals.getMhs().getName() : ""; 
    }
}
