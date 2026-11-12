package com.szukajmysie.model;

/**
 * Odpowiedź uczestnika na otrzymane polecenie
 * (np. potwierdzenie przyjęcia, informacja „w drodze”, odmowa).
 */
public class CommandResponse {

    private String commandId;
    private String participantId;
    private ResponseType response;
    private long timestamp;

    /**
     * Tworzy odpowiedź na polecenie.
     *
     * @param commandId     identyfikator polecenia, którego dotyczy
     * @param participantId identyfikator odpowiadającego uczestnika
     * @param response      rodzaj odpowiedzi
     */
    public CommandResponse(String commandId, String participantId, ResponseType response) {
        this.commandId = commandId;
        this.participantId = participantId;
        this.response = response;
    }

    /** @return identyfikator polecenia */
    public String getCommandId() { return commandId; }

    /** @return identyfikator odpowiadającego uczestnika */
    public String getParticipantId() { return participantId; }

    /** @return rodzaj odpowiedzi */
    public ResponseType getResponse() { return response; }

    /** @return czas udzielenia odpowiedzi (epoch millis) */
    public long getTimestamp() { return timestamp; }

    /**
     * Ustawia czas udzielenia odpowiedzi.
     *
     * @param timestamp epoch millis
     */
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
