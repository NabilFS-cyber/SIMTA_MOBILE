package com.example.simta_mobile.data.model;

import com.google.gson.annotations.SerializedName;

public class KoorStatsResponse {
    private boolean success;
    private String message;
    private KoorStatsData data;

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public KoorStatsData getData() { return data; }
}
