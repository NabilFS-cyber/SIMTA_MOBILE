package com.example.simta_mobile.data.model;

public class Dosen {
    private String id;
    private String name;
    private String nim_nip;
    
    public String getId() { return id; }
    public String getName() { return name; }
    public String getNimNip() { return nim_nip; }
    
    public Dosen() {}
    public Dosen(String id, String name) { this.id = id; this.name = name; }
    
    @Override
    public String toString() { return name; }
}
