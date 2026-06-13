package com.example.simta_mobile.data.model;

public class ProposalResponse {
    private boolean success;
    private String message;
    private Proposal data;

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public Proposal getData() { return data; }
}
