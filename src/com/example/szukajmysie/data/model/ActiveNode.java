package com.example.szukajmysie.data.model;

import java.util.List;
import java.util.UUID;

public class ActiveNode {
    private UUID id;
    private String name;
    private NodeRole role;
    private LocationState locationState;
    private List<Asset> inventory;
    private List<Capability> capabilities;
    private int batteryLevel;

    public ActiveNode(String name, NodeRole role, LocationState locationState, List<Asset> inventory, List<Capability> capabilities, int batteryLevel) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.role = role;
        this.locationState = locationState;
        this.inventory = inventory;
        this.capabilities = capabilities;
        this.batteryLevel = batteryLevel;
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public NodeRole getRole() { return role; }
    public LocationState getLocationState() { return locationState; }
    public List<Asset> getInventory() { return inventory; }
    public List<Capability> getCapabilities() { return capabilities; }
    public int getBatteryLevel() { return batteryLevel; }
}
