package com.szukajmysie.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Zespół – grupa uczestników wymieniających między sobą dane.
 * Zawiera listę uczestników oraz punktów stałych naniesionych na mapę.
 */
public class Team {

    private String id;
    private String name;
    private final List<Participant> participants = new ArrayList<>();
    private final List<FixedPoint> fixedPoints = new ArrayList<>();

    /**
     * Tworzy zespół.
     *
     * @param id   identyfikator zespołu
     * @param name nazwa zespołu
     */
    public Team(String id, String name) {
        this.id = id;
        this.name = name;
    }

    /** @return identyfikator zespołu */
    public String getId() { return id; }

    /** @return nazwa zespołu */
    public String getName() { return name; }

    /** @return lista uczestników zespołu */
    public List<Participant> getParticipants() { return participants; }

    /** @return lista punktów stałych zespołu */
    public List<FixedPoint> getFixedPoints() { return fixedPoints; }
}
