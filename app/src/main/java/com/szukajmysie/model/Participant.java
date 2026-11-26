package com.szukajmysie.model;

import java.util.ArrayList;
import java.util.List;

public class Participant {

    private String id;
    private String name;
    private String teamId;
    private Role role;
    private GeoPosition position;
    private int batteryLevel;
    private ConnectionState connectionState;
    private final List<String> skills = new ArrayList<>();
    private final List<String> languages = new ArrayList<>();
    private final List<Resource> resources = new ArrayList<>();
    private double visibilityRadius;

    public Participant(String id, String name) {
        this.id = id;
        this.name = name;
        this.role = Role.UCZESTNIK;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getTeamId() { return teamId; }
    public void setTeamId(String teamId) { this.teamId = teamId; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public GeoPosition getPosition() { return position; }
    public void setPosition(GeoPosition position) { this.position = position; }
    public int getBatteryLevel() { return batteryLevel; }
    public void setBatteryLevel(int batteryLevel) { this.batteryLevel = batteryLevel; }
    public ConnectionState getConnectionState() { return connectionState; }
    public void setConnectionState(ConnectionState connectionState) { this.connectionState = connectionState; }
    public List<String> getSkills() { return skills; }
    public List<String> getLanguages() { return languages; }
    public List<Resource> getResources() { return resources; }
    public double getVisibilityRadius() { return visibilityRadius; }
    public void setVisibilityRadius(double visibilityRadius) { this.visibilityRadius = visibilityRadius; }
}
