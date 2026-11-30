package org.turing.addressbook.service.auth;

import org.turing.addressbook.model.auth.Utente;

import java.util.Optional;

/** Accesso alla rubrica con username e password. */
public interface IAuthService {

    /**
     * Controlla, prima del login, che ci sia almeno un utente. Gli utenti non vengono mai creati
     * dall'applicazione: arrivano con il pacchetto di distribuzione ({@code utenti.txt}) o da
     * {@code schema_database.sql}.
     *
     * @throws org.turing.addressbook.common.AppException se non c'è nessun utente
     * @throws org.turing.addressbook.persistence.PersistenceException se gli utenti non si possono leggere
     *                                                                 (es. {@code utenti.txt} mancante)
     */
    void checkUsersExist();

    /**
     * @return l'utente, se username e password sono giusti; vuoto in tutti gli altri casi
     *         (anche con campi vuoti o null)
     * @throws org.turing.addressbook.persistence.PersistenceException se gli utenti non si possono leggere
     */
    Optional<Utente> authenticate(String username, char[] password);
}
