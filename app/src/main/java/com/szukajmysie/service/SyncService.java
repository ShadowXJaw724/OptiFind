package com.szukajmysie.service;

import com.szukajmysie.model.Participant;

import java.util.List;

/**
 * Synchronizacja danych między urządzeniami zespołu przez WiFi
 * (połączenie z serwerem). Wysyła własny stan i odbiera stan innych
 * uczestników: pozycje, baterię, stan łącza, polecenia i odpowiedzi.
 */
public class SyncService {

    /**
     * Obserwator aktualizacji stanu innych uczestników.
     */
    public interface SyncListener {
        /**
         * Wywoływane po otrzymaniu zaktualizowanej listy uczestników.
         *
         * @param participants aktualny stan uczestników zespołu
         */
        void onParticipantsUpdated(List<Participant> participants);
    }

    /** Nawiązuje połączenie z serwerem/zespołem. */
    public void connect() {
        // TODO: połączenie przez WiFi (np. MQTT / REST / WebSocket)
    }

    /** Zamyka połączenie. */
    public void disconnect() {
        // TODO
    }

    /**
     * Wysyła aktualny stan lokalnego uczestnika do zespołu.
     *
     * @param self dane własnego uczestnika
     */
    public void publishState(Participant self) {
        // TODO: serializacja i wysłanie stanu
    }

    /**
     * Ustawia obserwatora aktualizacji.
     *
     * @param listener obserwator
     */
    public void setSyncListener(SyncListener listener) {
        // TODO
    }
}
