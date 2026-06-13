package com.example.simta_mobile.data.model;
import java.util.List;

public class ProposalListResponse {
    private boolean success;
    private List<Proposal> data;
    
    public boolean isSuccess() { return success; }
    public List<Proposal> getData() { return data; }
}
