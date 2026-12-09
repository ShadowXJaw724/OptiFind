package com.szukajmysie.service;

import com.szukajmysie.model.Participant;

public interface SyncTransport {
    void connect();
    void disconnect();
    void publishState(Participant self);
    void setSyncListener(SyncService.SyncListener listener);
}
