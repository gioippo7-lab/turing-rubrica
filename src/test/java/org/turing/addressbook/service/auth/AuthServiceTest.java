package org.turing.addressbook.service.auth;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.turing.addressbook.common.AppException;
import org.turing.addressbook.model.auth.Utente;
import org.turing.addressbook.persistence.PersistenceException;
import org.turing.addressbook.testing.InMemoryUtenteRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthServiceTest {

    private final PasswordHasher hasher = new PasswordHasher(PasswordHasher.MIN_COST);
    private InMemoryUtenteRepository repository;
    private IAuthService auth;

    @BeforeEach
    void setUp() {
        repository = new InMemoryUtenteRepository();
        auth = new AuthService(repository, hasher);
    }

    private Utente user(String username, String password) {
        return new Utente(username, hasher.hash(password.toCharArray()));
    }

    // --- controllo prima del login -----------------------------------------------------------

    @Test
    void withoutUsersTheCheckFailsAndNothingIsCreated() {
        AppException e = assertThrows(AppException.class, auth::checkUsersExist);

        assertEquals(AuthService.NO_USERS, e.getMessage());
        assertEquals(0, repository.getSaveCount(), "l'applicazione non crea mai utenti");
        assertTrue(auth.authenticate("admin", "admin".toCharArray()).isEmpty(), "nessun admin/admin implicito");
    }

    @Test
    void withUsersTheCheckPassesAndChangesNothing() {
        Utente mario = user("mario", "segreta");
        repository.saveAll(List.of(mario));

        auth.checkUsersExist();

        assertEquals(List.of(mario), repository.getStored());
        assertEquals(1, repository.getSaveCount(), "nessun nuovo salvataggio");
    }

    @Test
    void unreadableUsersAreAPersistenceError() {
        repository.setFailOnLoad(true);

        assertThrows(PersistenceException.class, auth::checkUsersExist);
        assertEquals(0, repository.getSaveCount());
    }

    // --- autenticazione ----------------------------------------------------------------------

    @Test
    void rightCredentialsGiveTheUser() {
        Utente mario = user("mario", "segreta");
        repository.saveAll(List.of(user("admin", "admin"), mario));

        assertEquals(Optional.of(mario), auth.authenticate("mario", "segreta".toCharArray()));
    }

    @Test
    void wrongPasswordUnknownUserOrEmptyFieldsGiveNothing() {
        repository.saveAll(List.of(user("mario", "segreta")));

        assertTrue(auth.authenticate("mario", "sbagliata".toCharArray()).isEmpty());
        assertTrue(auth.authenticate("luigi", "segreta".toCharArray()).isEmpty());
        assertTrue(auth.authenticate("", "segreta".toCharArray()).isEmpty());
        assertTrue(auth.authenticate("mario", new char[0]).isEmpty());
        assertTrue(auth.authenticate(null, "segreta".toCharArray()).isEmpty());
        assertTrue(auth.authenticate("mario", null).isEmpty());
    }

    @Test
    void usernameIsCaseSensitive() {
        repository.saveAll(List.of(user("mario", "segreta")));

        assertTrue(auth.authenticate("Mario", "segreta".toCharArray()).isEmpty());
    }

    @Test
    void readsTheUsersAgainAtEveryLogin() {
        assertTrue(auth.authenticate("mario", "segreta".toCharArray()).isEmpty());

        repository.saveAll(List.of(user("mario", "segreta")));

        assertTrue(auth.authenticate("mario", "segreta".toCharArray()).isPresent());
    }

    @Test
    void dependenciesAreRequired() {
        assertThrows(NullPointerException.class, () -> new AuthService(null, hasher));
        assertThrows(NullPointerException.class, () -> new AuthService(repository, null));
    }
}
