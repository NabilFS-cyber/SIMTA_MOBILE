package com.example.simta_mobile.data.model;
import java.util.List;

public class ScheduleResponse {
    private boolean success;
    private List<Schedule> data;
    public boolean isSuccess() { return success; }
    public List<Schedule> getData() { return data; }
}
