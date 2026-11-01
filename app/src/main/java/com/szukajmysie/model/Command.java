package com.szukajmysie.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Polecenie wydawane przez dowódcę do wybranych uczestników lub całego zespołu.
 * Może zawierać punkt docelowy (np. miejsce zbiórki).
 */
public class Command {

    private String id;
    private String fromId;
    private final List<String> toIds = new ArrayList<>();
    private String text;
    private CommandType type;
    private GeoPosition targetPoint;
    private long timestamp;

    /**
     * Tworzy polecenie.
     *
     * @param id     identyfikator polecenia
     * @param fromId identyfikator nadawcy (dowódcy)
     * @param type   rodzaj polecenia
     */
    public Command(String id, String fromId, CommandType type) {
        this.id = id;
        this.fromId = fromId;
        this.type = type;
    }

    /** @return identyfikator polecenia */
    public String getId() { return id; }

    /** @return identyfikator nadawcy */
    public String getFromId() { return fromId; }

    /** @return lista odbiorców; pusta oznacza wysłanie do całego zespołu */
    public List<String> getToIds() { return toIds; }

    /** @return treść polecenia */
    public String getText() { return text; }

    /**
     * Ustawia treść polecenia.
     *
     * @param text tekst komunikatu
     */
    public void setText(String text) { this.text = text; }

    /** @return rodzaj polecenia */
    public CommandType getType() { return type; }

    /** @return punkt docelowy (np. miejsce zbiórki) lub {@code null} */
    public GeoPosition getTargetPoint() { return targetPoint; }

    /**
     * Ustawia punkt docelowy polecenia.
     *
     * @param targetPoint pozycja celu
     */
    public void setTargetPoint(GeoPosition targetPoint) { this.targetPoint = targetPoint; }

    /** @return czas wysłania polecenia (epoch millis) */
    public long getTimestamp() { return timestamp; }

    /**
     * Ustawia czas wysłania polecenia.
     *
     * @param timestamp epoch millis
     */
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
