package com.szukajmysie.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Uczestnik zespołu – „aktywny węzeł” składający się z trzech warstw danych:
 * lokalizacja (GPS), kompetencje (umiejętności/języki) oraz inwentarz (zasoby).
 * Przechowuje też stan techniczny: baterię, stan łącza i promień widzialności.
 */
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

    /**
     * Tworzy uczestnika z podstawowymi danymi; rolą domyślną jest {@link Role#UCZESTNIK}.
     *
     * @param id   unikalny identyfikator uczestnika
     * @param name nazwa wyświetlana
     */
    public Participant(String id, String name) {
        this.id = id;
        this.name = name;
        this.role = Role.UCZESTNIK;
    }

    /** @return unikalny identyfikator uczestnika */
    public String getId() { return id; }

    /** @return nazwa wyświetlana */
    public String getName() { return name; }

    /** @return identyfikator zespołu (null = brak) */
    public String getTeamId() { return teamId; }

    /** Ustawia identyfikator zespołu (null = wypisanie z zespołu). */
    public void setTeamId(String teamId) { this.teamId = teamId; }

    /** @return rola uczestnika w zespole */
    public Role getRole() { return role; }

    /**
     * Ustawia rolę uczestnika (np. awans na zastępcę).
     *
     * @param role nowa rola
     */
    public void setRole(Role role) { this.role = role; }

    /** @return ostatnia znana pozycja geograficzna */
    public GeoPosition getPosition() { return position; }

    /**
     * Aktualizuje pozycję uczestnika (wywoływane po odczycie z GPS).
     *
     * @param position nowa pozycja
     */
    public void setPosition(GeoPosition position) { this.position = position; }

    /** @return poziom baterii w procentach (0–100) */
    public int getBatteryLevel() { return batteryLevel; }

    /**
     * Ustawia poziom baterii.
     *
     * @param batteryLevel poziom w procentach (0–100)
     */
    public void setBatteryLevel(int batteryLevel) { this.batteryLevel = batteryLevel; }

    /** @return aktualny stan łącza */
    public ConnectionState getConnectionState() { return connectionState; }

    /**
     * Ustawia stan łącza.
     *
     * @param connectionState nowy stan
     */
    public void setConnectionState(ConnectionState connectionState) {
        this.connectionState = connectionState;
    }

    /** @return lista umiejętności/zawodów (soft skills) */
    public List<String> getSkills() { return skills; }

    /** @return lista znanych języków */
    public List<String> getLanguages() { return languages; }

    /** @return lista posiadanych zasobów */
    public List<Resource> getResources() { return resources; }

    /** @return promień widzialności w metrach */
    public double getVisibilityRadius() { return visibilityRadius; }

    /**
     * Ustawia promień widzialności (okrąg wokół uczestnika).
     *
     * @param visibilityRadius promień w metrach
     */
    public void setVisibilityRadius(double visibilityRadius) {
        this.visibilityRadius = visibilityRadius;
    }
}
