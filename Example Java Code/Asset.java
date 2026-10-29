package com.example.szukajmysie.data.model;

public class Asset {
    private String id;
    private String name;
    private AssetCategory category;
    private double weightKg;
    private boolean isAvailable;

    public Asset(String id, String name, AssetCategory category, double weightKg, boolean isAvailable) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.weightKg = weightKg;
        this.isAvailable = isAvailable;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public AssetCategory getCategory() { return category; }
    public double getWeightKg() { return weightKg; }
    public boolean isAvailable() { return isAvailable; }
}
