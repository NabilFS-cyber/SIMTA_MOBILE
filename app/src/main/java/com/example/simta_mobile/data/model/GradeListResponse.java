package com.example.simta_mobile.data.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class GradeListResponse {
    @SerializedName("success")
    private boolean success;
    
    @SerializedName("data")
    private List<Grade> data;
    
    public boolean isSuccess() { return success; }
    public List<Grade> getData() { return data; }
}
