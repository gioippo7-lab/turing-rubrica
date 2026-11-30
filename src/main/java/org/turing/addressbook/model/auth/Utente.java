package org.turing.addressbook.model.auth;

import java.util.Objects;

/**
 * Estensione 2: un utente che può accedere alla rubrica. La traccia chiede username e password;
 * la password non viene mai conservata in chiaro, ma solo come hash (vedi {@code PasswordHasher}).
 *
 * @param username     nome con cui l'utente accede
 * @param passwordHash hash bcrypt della password, nel formato {@code $2b$costo$sale+hash}
 */
public record Utente(String username, String passwordHash) {

    public Utente {
        Objects.requireNonNull(username, "username");
        Objects.requireNonNull(passwordHash, "passwordHash");
    }

    /** Senza l'hash: non deve finire nei log né nei messaggi di errore. */
    @Override
    public String toString() {
        return "Utente(username=" + username + ")";
    }
}
