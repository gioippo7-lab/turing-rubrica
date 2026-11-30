package org.turing.addressbook.service.auth;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.turing.addressbook.model.auth.Utente;
import org.turing.addressbook.persistence.PersistenceException;
import org.turing.addressbook.testing.InMemoryUtenteRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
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

    // --- utente iniziale ---------------------------------------------------------------------

    @Test
    void createsAdminAdminWhenThereAreNoUsers() {
        assertTrue(auth.ensureDefaultUser());

        assertEquals(1, repository.getStored().size());
        Utente admin = repository.getStored().get(0);
        assertEquals("admin", admin.username());
        assertNotEquals("admin", admin.passwordHash(), "mai la password in chiaro");
        assertTrue(hasher.verify("admin".toCharArray(), admin.passwordHash()));
        assertTrue(auth.authenticate("admin", "admin".toCharArray()).isPresent());
    }

    @Test
    void doesNotTouchExistingUsers() {
        Utente mario = user("mario", "segreta");
        repository.saveAll(List.of(mario));

        assertFalse(auth.ensureDefaultUser());

        assertEquals(List.of(mario), repository.getStored());
        assertEquals(1, repository.getSaveCount(), "nessun nuovo salvataggio");
        assertTrue(auth.authenticate("admin", "admin".toCharArray()).isEmpty(), "admin/admin non esiste più");
    }

    @Test
    void defaultCredentialsAreDocumentedConstants() {
        assertEquals("admin", AuthService.DEFAULT_USERNAME);
        assertEquals("admin", AuthService.DEFAULT_PASSWORD);
    }

    @Test
    void unreadableUsersFileIsAnErrorNotAReset() {
        repository.setFailOnLoad(true);

        assertThrows(PersistenceException.class, () -> auth.ensureDefaultUser());
        assertEquals(0, repository.getSaveCount(), "admin/admin non va ricreato sopra un file illeggibile");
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
