package com.example.simta_mobile.data.model;
import java.util.List;

public class GuidanceResponse {
    private boolean success;
    private List<GuidanceLog> data;

    public boolean isSuccess() { return success; }
    public List<GuidanceLog> getData() { return data; }
}
