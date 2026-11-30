package org.turing.addressbook.service.auth;

import org.turing.addressbook.model.auth.Utente;

import java.util.Optional;

/** Estensione 2: accesso alla rubrica con username e password. */
public interface IAuthService {

    /**
     * Se non esiste ancora nessun utente crea quello iniziale (admin / admin).
     *
     * @return true se l'ha creato
     * @throws org.turing.addressbook.persistence.PersistenceException se gli utenti non si possono leggere
     */
    boolean ensureDefaultUser();

    /**
     * @return l'utente, se username e password sono giusti; vuoto in tutti gli altri casi
     *         (anche con campi vuoti o null)
     * @throws org.turing.addressbook.persistence.PersistenceException se gli utenti non si possono leggere
     */
    Optional<Utente> authenticate(String username, char[] password);
}
