package com.szukajmysie.model;

/**
 * Typ odpowiedzi uczestnika na polecenie dowódcy.
 */
public enum ResponseType {
    /** Potwierdzenie przyjęcia polecenia. */
    PRZYJALEM,
    /** Uczestnik jest w drodze do celu. */
    W_DRODZE,
    /** Uczestnik nie może wykonać polecenia. */
    NIE_MOGE
}
