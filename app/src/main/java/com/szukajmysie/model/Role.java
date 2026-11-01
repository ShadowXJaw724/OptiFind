package com.szukajmysie.model;

/**
 * Rola uczestnika w zespole, decyduje o uprawnieniach.
 * <ul>
 *   <li>{@link #DOWODCA} – kierownik akcji; może wydawać polecenia,
 *       ustawiać punkt spotkania i przekazywać dowodzenie.</li>
 *   <li>{@link #ZASTEPCA} – może przejąć uprawnienia dowódcy.</li>
 *   <li>{@link #UCZESTNIK} – odbiera polecenia i może na nie odpowiadać.</li>
 * </ul>
 */
public enum Role {
    /** Kierownik akcji / przewodnik z pełnymi uprawnieniami. */
    DOWODCA,
    /** Zastępca dowódcy, może przejąć dowodzenie. */
    ZASTEPCA,
    /** Zwykły uczestnik zespołu. */
    UCZESTNIK
}
