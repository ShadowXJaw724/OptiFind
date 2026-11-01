package com.szukajmysie.model;

/**
 * Zasób/wyposażenie posiadane przez uczestnika
 * (np. namiot, nosze, kuchenka polowa).
 */
public class Resource {

    private String name;
    private ResourceType type;

    /**
     * Tworzy zasób.
     *
     * @param name nazwa zasobu (np. "nosze")
     * @param type kategoria zasobu
     */
    public Resource(String name, ResourceType type) {
        this.name = name;
        this.type = type;
    }

    /** @return nazwa zasobu */
    public String getName() { return name; }

    /** @return kategoria zasobu */
    public ResourceType getType() { return type; }
}
