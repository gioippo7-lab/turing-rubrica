package org.turing.addressbook.ui.startup;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Dove l'applicazione legge e salva persone e utenti, scelto all'avvio. */
@Getter
@RequiredArgsConstructor
public enum StorageType {

    /** Cartella {@code informazioni} (un file per persona) e file {@code utenti.txt}. */
    FOLDER("Cartella"),

    /** Tabelle {@code persone} e {@code utenti} di MySQL. */
    DATABASE("Database");

    /** Nome mostrato all'utente. */
    private final String label;
}
