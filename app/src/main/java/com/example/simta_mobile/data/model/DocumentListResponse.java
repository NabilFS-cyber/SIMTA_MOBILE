package com.example.simta_mobile.data.model;

import java.util.List;

public class DocumentListResponse {
    private boolean success;
    private List<Document> data;

    public boolean isSuccess() { return success; }
    public List<Document> getData() { return data; }
}
