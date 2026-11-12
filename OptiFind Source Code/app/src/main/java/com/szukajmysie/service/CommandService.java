package com.szukajmysie.service;

import com.szukajmysie.model.Command;
import com.szukajmysie.model.CommandResponse;
import com.szukajmysie.model.GeoPosition;

/**
 * Obsługuje polecenia dowódcy i odpowiedzi uczestników zespołu.
 */
public class CommandService {

    /**
     * Wysyła polecenie do wybranych uczestników lub całego zespołu.
     *
     * @param command polecenie do wysłania
     */
    public void sendCommand(Command command) {
    }

    /**
     * Rejestruje odpowiedź uczestnika na polecenie.
     *
     * @param response odpowiedź uczestnika
     */
    public void respondToCommand(CommandResponse response) {
    }

    /**
     * Ustawia wspólny punkt spotkania widoczny dla całego zespołu.
     *
     * @param position położenie punktu spotkania
     */
    public void setMeetingPoint(GeoPosition position) {
    }
}