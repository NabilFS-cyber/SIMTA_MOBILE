package com.example.simta_mobile.data.model;
import java.util.List;

public class DosenListResponse {
    private boolean success;
    private List<Dosen> data;
    
    public boolean isSuccess() { return success; }
    public List<Dosen> getData() { return data; }
}
