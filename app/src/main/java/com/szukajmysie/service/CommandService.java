package service;

import com.szukajmysie.model.Command;
import com.szukajmysie.model.CommandResponse;
import com.szukajmysie.model.GeoPosition;

/**
 * Obsługuje polecenia dowódcy i odpowiedzi uczestników.
 * Wysyłanie poleceń oraz ustawianie punktu spotkania wymaga roli
 * dowódcy lub zastępcy (weryfikacja uprawnień w implementacji).
 */
public class CommandService {

    /**
     * Wysyła polecenie do wybranych uczestników lub całego zespołu.
     *
     * @param command polecenie do wysłania
     * @throws SecurityException gdy nadawca nie ma uprawnień dowódcy
     */
    public void sendCommand(Command command) {
        // TODO: sprawdzić rolę nadawcy, zapisać i rozesłać polecenie
    }

    /**
     * Rejestruje odpowiedź uczestnika na polecenie.
     *
     * @param response odpowiedź uczestnika
     */
    public void respondToCommand(CommandResponse response) {
        // TODO: zapisać i przekazać odpowiedź dowódcy
    }

    /**
     * Ustawia wspólny punkt spotkania widoczny dla całego zespołu.
     *
     * @param position położenie punktu spotkania
     * @throws SecurityException gdy wywołujący nie ma uprawnień dowódcy
     */
    public void setMeetingPoint(GeoPosition position) {
        // TODO: utworzyć FixedPoint typu PUNKT_SPOTKANIA i rozesłać
    }
}
