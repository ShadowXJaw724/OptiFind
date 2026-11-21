package com.szukajmysie.service;

import android.graphics.Color;

import com.szukajmysie.model.FixedPoint;
import com.szukajmysie.model.GeoPosition;
import com.szukajmysie.model.Participant;

import java.util.ArrayList;
import java.util.List;

/**
 * Odpowiada za warstwę mapy: nanoszenie uczestników i punktów stałych.
 */
public class MapPresenter {

    private List<Participant> participants = new ArrayList<>();
    private List<FixedPoint> fixedPoints = new ArrayList<>();
    private GeoPosition centerPosition;

    public void showParticipants(List<Participant> participants) {
        if (participants != null) {
            this.participants = participants;
        }
    }

    public void showFixedPoints(List<FixedPoint> points) {
        if (points != null) {
            this.fixedPoints = points;
        }
    }

    public void setCenterPosition(GeoPosition center) {
        this.centerPosition = center;
    }

    public void drawVisibilityCircle(Participant participant) {
        // Logika rysowania okręgu widzialności
    }

    public int resolveIcon(Participant participant) {
        if (participant != null && participant.getRole() != null) {
            switch (participant.getRole()) {
                case DOWODCA:
                    return Color.parseColor("#E53935"); // Czerwony
                case ZASTEPCA:
                    return Color.parseColor("#1E88E5"); // Niebieski
                case UCZESTNIK:
                default:
                    return Color.parseColor("#43A047"); // Zielony
            }
        }
        return Color.parseColor("#757575");
    }

    public List<Participant> getParticipants() {
        return participants;
    }

    public List<FixedPoint> getFixedPoints() {
        return fixedPoints;
    }

    public GeoPosition getCenterPosition() {
        return centerPosition;
    }
}
