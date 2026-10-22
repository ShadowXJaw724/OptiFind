package com.example.szukajmysie.data.model;

public class Capability {
    private int id;
    private String name;
    private CapabilityType type;
    private boolean isVerified;

    public Capability(int id, String name, CapabilityType type, boolean isVerified) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.isVerified = isVerified;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public CapabilityType getType() { return type; }
    public boolean isVerified() { return isVerified; }
}
