package com.example.simta_mobile.ui.mahasiswa.dashboard;

public class StepItem {
    private String name;
    private boolean isCompleted;

    public StepItem(String name, boolean isCompleted) {
        this.name = name;
        this.isCompleted = isCompleted;
    }

    public String getName() {
        return name;
    }

    public boolean isCompleted() {
        return isCompleted;
    }
}

