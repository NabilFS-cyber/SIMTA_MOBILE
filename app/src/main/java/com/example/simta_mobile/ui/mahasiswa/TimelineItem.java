package com.example.simta_mobile.ui.mahasiswa;

public class TimelineItem {
    public String title;
    public String description;
    public String status; // completed, active, pending

    public TimelineItem(String title, String description, String status) {
        this.title = title;
        this.description = description;
        this.status = status;
    }
}

