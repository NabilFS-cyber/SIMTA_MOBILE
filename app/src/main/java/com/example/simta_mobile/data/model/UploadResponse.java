package com.example.simta_mobile.data.model;

public class UploadResponse {
    private boolean success;
    private String message;
    private String file_path;
    
    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public String getFilePath() { return file_path; }
}
