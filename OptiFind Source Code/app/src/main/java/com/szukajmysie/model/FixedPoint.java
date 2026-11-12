package com.szukajmysie.model;

/**
 * Punkt stały nanoszony na mapę – obiekt nieruchomy, np. karetka,
 * autokar lub wyznaczony punkt spotkania.
 */
public class FixedPoint {

    private String id;
    private GeoPosition position;
    private FixedPointType type;
    private String label;

    /**
     * Tworzy punkt stały.
     *
     * @param id       identyfikator punktu
     * @param position położenie na mapie
     * @param type     typ punktu
     * @param label    opis wyświetlany przy ikonie
     */
    public FixedPoint(String id, GeoPosition position, FixedPointType type, String label) {
        this.id = id;
        this.position = position;
        this.type = type;
        this.label = label;
    }

    /** @return identyfikator punktu */
    public String getId() { return id; }

    /** @return położenie na mapie */
    public GeoPosition getPosition() { return position; }

    /** @return typ punktu stałego */
    public FixedPointType getType() { return type; }

    /** @return opis wyświetlany przy ikonie */
    public String getLabel() { return label; }
}
