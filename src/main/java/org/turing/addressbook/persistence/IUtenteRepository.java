package org.turing.addressbook.persistence;

import org.turing.addressbook.model.auth.Utente;

import java.util.List;

/** Estensione 2: dove sono salvati gli utenti che possono accedere (pattern Repository). */
public interface IUtenteRepository {

    /** Tutti gli utenti salvati; lista vuota se non ce n'è ancora nessuno. */
    List<Utente> loadAll();

    /** Sostituisce gli utenti salvati con quelli passati. */
    void saveAll(List<Utente> utenti);

    /** Dove sono gli utenti, da citare nei messaggi di errore (es. "File: .../utenti.txt"). */
    String describeLocation();
}
