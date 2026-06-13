package com.example.simta_mobile.data.model;

import com.google.gson.annotations.SerializedName;

public class DosenStatsResponse {
    @SerializedName("success")
    private boolean success;

    @SerializedName("data")
    private DosenStatsData data;

    public boolean isSuccess() {
        return success;
    }

    public DosenStatsData getData() {
        return data;
    }
}
