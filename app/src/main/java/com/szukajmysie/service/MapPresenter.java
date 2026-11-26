package com.szukajmysie.service;

import com.szukajmysie.model.FixedPoint;
import com.szukajmysie.model.Participant;

import java.util.List;

/**
 * Odpowiada za warstwę mapy: nanoszenie uczestników i punktów stałych,
 * rysowanie okręgu widzialności oraz dobór ikon wg roli, baterii i zasobów.
 */
public class MapPresenter {

    /**
     * Wyświetla uczestników na mapie.
     *
     * @param participants lista uczestników do naniesienia
     */
    public void showParticipants(List<Participant> participants) {
        // TODO: dla każdego uczestnika dodać marker z ikoną z resolveIcon(...)
    }

    /**
     * Wyświetla punkty stałe na mapie.
     *
     * @param points lista punktów stałych
     */
    public void showFixedPoints(List<FixedPoint> points) {
        // TODO: naniesienie markerów punktów stałych
    }

    /**
     * Rysuje okrąg widzialności wokół uczestnika.
     *
     * @param participant uczestnik, dla którego rysowany jest okrąg
     */
    public void drawVisibilityCircle(Participant participant) {
        // TODO: narysować okrąg o promieniu participant.getVisibilityRadius()
    }

    /**
     * Dobiera zasób ikony reprezentującej uczestnika na mapie
     * na podstawie jego roli, poziomu baterii i posiadanych zasobów.
     *
     * @param participant uczestnik
     * @return identyfikator zasobu ikony (np. R.drawable.*)
     */
    public int resolveIcon(Participant participant) {
        // TODO: logika wyboru ikony
        return 0;
    }
}
