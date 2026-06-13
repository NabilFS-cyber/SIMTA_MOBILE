package com.example.simta_mobile.data.model;

public class DocumentRecordRequest {
    private int proposal_id;
    private String file_path;
    private String jenis_dokumen;
    private int versi;

    public DocumentRecordRequest(int proposal_id, String file_path, String jenis_dokumen, int versi) {
        this.proposal_id = proposal_id;
        this.file_path = file_path;
        this.jenis_dokumen = jenis_dokumen;
        this.versi = versi;
    }
}
