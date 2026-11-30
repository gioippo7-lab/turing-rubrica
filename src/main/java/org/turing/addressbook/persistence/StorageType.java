package org.turing.addressbook.persistence;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Dove l'applicazione legge e salva persone e utenti, scelto all'avvio. */
@Getter
@RequiredArgsConstructor
public enum StorageType {

    /** Estensioni 1 e 2: cartella {@code informazioni} (un file per persona) e {@code utenti.txt}. */
    FOLDER("Cartella"),

    /** Estensione 5: tabelle {@code persone} e {@code utenti} di MySQL. */
    DATABASE("Database");

    /** Nome mostrato all'utente. */
    private final String label;
}
