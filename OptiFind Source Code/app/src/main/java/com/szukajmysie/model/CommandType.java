package com.szukajmysie.model;

/**
 * Rodzaj polecenia wydawanego przez dowódcę.
 */
public enum CommandType {
    /** Wezwanie na zbiórkę (zwykle z punktem spotkania). */
    ZBIORKA,
    /** Polecenie ruszenia w drogę. */
    RUSZAJCIE,
    /** Polecenie zatrzymania się. */
    STOP,
    /** Ogólny komunikat/ostrzeżenie. */
    UWAGA
}
