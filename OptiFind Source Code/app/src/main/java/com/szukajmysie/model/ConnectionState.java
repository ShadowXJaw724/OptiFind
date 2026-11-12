package com.szukajmysie.model;

/**
 * Stan łącza sieciowego uczestnika, wyznaczany na podstawie siły sygnału.
 */
public enum ConnectionState {
    /** Dobre połączenie. */
    ONLINE,
    /** Słaby sygnał, połączenie niestabilne. */
    SLABY_SYGNAL,
    /** Brak połączenia. */
    OFFLINE
}
