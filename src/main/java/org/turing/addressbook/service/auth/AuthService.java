package org.turing.addressbook.service.auth;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.turing.addressbook.model.auth.Utente;
import org.turing.addressbook.persistence.IUtenteRepository;

import java.util.List;
import java.util.Optional;

/** Implementazione di {@link IAuthService}: utenti dal repository, password verificate con {@link PasswordHasher}. */
@RequiredArgsConstructor
public final class AuthService implements IAuthService {

    /** Credenziali del primo avvio, scritte nel README. */
    public static final String DEFAULT_USERNAME = "admin";
    public static final String DEFAULT_PASSWORD = "admin";

    @NonNull
    private final IUtenteRepository repository;
    @NonNull
    private final PasswordHasher hasher;

    @Override
    public boolean ensureDefaultUser() {
        if (!repository.loadAll().isEmpty()) {
            return false;
        }
        repository.saveAll(List.of(new Utente(DEFAULT_USERNAME, hasher.hash(DEFAULT_PASSWORD.toCharArray()))));
        return true;
    }

    @Override
    public Optional<Utente> authenticate(String username, char[] password) {
        if (username == null || username.isEmpty() || password == null || password.length == 0) {
            return Optional.empty();
        }
        // Si rilegge a ogni tentativo: se utenti.txt cambia, vale subito il contenuto nuovo.
        return repository.loadAll().stream()
                .filter(utente -> utente.username().equals(username))
                .findFirst()
                .filter(utente -> hasher.verify(password, utente.passwordHash()));
    }
}
