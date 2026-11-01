package com.szukajmysie.data;
import com.szukajmysie.model.Participant;
import java.util.List;

/**
 * Repozytorium uczestników – abstrakcja nad bazą danych.
 * Pozwala podmienić implementację (lokalna SQLite/Room albo
 * centralny serwer synchronizowany przez WiFi) bez zmian w logice aplikacji.
 */
public interface ParticipantRepository {

    /**
     * Zapisuje lub aktualizuje uczestnika.
     *
     * @param participant dane uczestnika
     */
    void save(Participant participant);

    /**
     * Pobiera uczestnika po identyfikatorze.
     *
     * @param id identyfikator uczestnika
     * @return uczestnik lub {@code null}, gdy nie istnieje
     */
    Participant findById(String id);

    /**
     * Zwraca wszystkich uczestników danego zespołu.
     *
     * @param teamId identyfikator zespołu
     * @return lista uczestników
     */
    List<Participant> findByTeam(String teamId);

    /**
     * Usuwa uczestnika.
     *
     * @param id identyfikator uczestnika
     */
    void delete(String id);
}
