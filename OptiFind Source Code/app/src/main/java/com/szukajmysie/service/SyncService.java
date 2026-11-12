package com.szukajmysie.service;

import com.szukajmysie.model.Participant;

import java.util.List;

/**
 * Synchronizacja danych między urządzeniami zespołu.
 */
public class SyncService {

    public interface SyncListener {
        void onParticipantsUpdated(List<Participant> participants);
    }

    public void connect() {
    }

    public void disconnect() {
    }

    public void publishState(Participant self) {
    }

    public void setSyncListener(SyncListener listener) {
    }
}