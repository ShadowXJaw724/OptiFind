package com.szukajmysie.service;

import com.szukajmysie.model.Participant;

import java.util.List;

public class SyncService {

    public interface SyncListener {
        void onParticipantsUpdated(List<Participant> participants);
    }

    private final SyncTransport transport;

    public SyncService() {
        this(null);
    }

    public SyncService(SyncTransport transport) {
        this.transport = transport;
    }

    public void connect() {
        if (transport != null) transport.connect();
    }

    public void disconnect() {
        if (transport != null) transport.disconnect();
    }

    public void publishState(Participant self) {
        if (transport != null) transport.publishState(self);
    }

    public void setSyncListener(SyncListener listener) {
        if (transport != null) transport.setSyncListener(listener);
    }
}
