package service;

import com.szukajmysie.model.GeoPosition;

/**
 * Usługa lokalizacji – łączy odczyt z modułu GPS z resztą aplikacji
 * i powiadamia o zmianach pozycji uczestnika.
 */
public class LocationService {

    /**
     * Obserwator zmian pozycji.
     */
    public interface PositionListener {
        /**
         * Wywoływane po otrzymaniu nowej pozycji.
         *
         * @param position nowa pozycja
         */
        void onPositionChanged(GeoPosition position);
    }

    /** Rozpoczyna śledzenie pozycji. */
    public void startTracking() {
        // TODO: uruchomić GpsSource i przekazywać pozycje do listenera
    }

    /** Zatrzymuje śledzenie pozycji. */
    public void stopTracking() {
        // TODO
    }

    /**
     * Zwraca ostatnią znaną pozycję.
     *
     * @return pozycja lub {@code null}, gdy jeszcze nieznana
     */
    public GeoPosition getCurrentPosition() {
        // TODO
        return null;
    }

    /**
     * Ustawia obserwatora zmian pozycji.
     *
     * @param listener obserwator
     */
    public void setPositionListener(PositionListener listener) {
        // TODO
    }
}
