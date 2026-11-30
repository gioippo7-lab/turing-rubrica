package org.turing.addressbook.ui.login;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.turing.addressbook.model.auth.Utente;
import org.turing.addressbook.service.auth.AuthService;
import org.turing.addressbook.service.auth.IAuthService;
import org.turing.addressbook.service.auth.PasswordHasher;
import org.turing.addressbook.testing.InMemoryUtenteRepository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Logica del bottone LOGIN, verificata con una finestra finta (nessuna GUI). */
class LoginPresenterTest {

    /** Finta finestra di login: i campi si impostano nel test, le richieste si registrano. */
    static final class FakeLoginView implements ILoginView {
        String username = "";
        String password = "";
        final List<char[]> passwordsHandedOut = new ArrayList<>();
        final List<String> errors = new ArrayList<>();
        int passwordClears;
        boolean closed;

        @Override
        public String getUsername() {
            return username;
        }

        @Override
        public char[] getPassword() {
            char[] copy = password.toCharArray(); // come JPasswordField: un array nuovo a ogni chiamata
            passwordsHandedOut.add(copy);
            return copy;
        }

        @Override
        public void clearPassword() {
            password = "";
            passwordClears++;
        }

        @Override
        public void showError(String message) {
            errors.add(message);
        }

        @Override
        public void close() {
            closed = true;
        }
    }

    private InMemoryUtenteRepository repository;
    private FakeLoginView view;
    private LoginPresenter presenter;

    @BeforeEach
    void setUp() {
        PasswordHasher hasher = new PasswordHasher(PasswordHasher.MIN_COST);
        repository = new InMemoryUtenteRepository();
        IAuthService auth = new AuthService(repository, hasher);
        auth.ensureDefaultUser(); // admin / admin
        view = new FakeLoginView();
        presenter = new LoginPresenter(auth, view);
    }

    private void typeAndLogin(String username, String password) {
        view.username = username;
        view.password = password;
        presenter.login();
    }

    @Test
    void rightCredentialsCloseTheLoginAndGiveTheUser() {
        typeAndLogin("admin", "admin");

        assertTrue(view.closed);
        assertTrue(view.errors.isEmpty());
        assertEquals("admin", presenter.getAuthenticatedUser().orElseThrow().username());
    }

    @Test
    void wrongCredentialsShowTheAssignmentMessageAndKeepTheLoginOpen() {
        typeAndLogin("admin", "sbagliata");

        assertEquals(List.of("Login errato"), view.errors);
        assertFalse(view.closed, "la finestra principale non si deve aprire");
        assertEquals(Optional.empty(), presenter.getAuthenticatedUser());
        assertEquals(1, view.passwordClears, "la password sbagliata viene cancellata");
    }

    @Test
    void unknownUserAndEmptyFieldsAreAlsoLoginErrato() {
        typeAndLogin("mario", "admin");
        typeAndLogin("", "");

        assertEquals(List.of("Login errato", "Login errato"), view.errors);
        assertFalse(view.closed);
    }

    @Test
    void canRetryAfterAFailure() {
        typeAndLogin("admin", "sbagliata");
        typeAndLogin("admin", "admin");

        assertTrue(view.closed);
        assertTrue(presenter.getAuthenticatedUser().isPresent());
    }

    @Test
    void usernameIsTrimmedButPasswordIsNot() {
        typeAndLogin("  admin ", "admin");
        assertTrue(view.closed, "gli spazi attorno allo username si ignorano");

        setUp();
        typeAndLogin("admin", " admin");
        assertFalse(view.closed, "la password si usa così com'è");
    }

    @Test
    void passwordArrayIsWipedAfterEveryAttempt() {
        typeAndLogin("admin", "sbagliata");
        typeAndLogin("admin", "admin");

        assertEquals(2, view.passwordsHandedOut.size());
        for (char[] password : view.passwordsHandedOut) {
            assertArrayEquals(new char[password.length], password, "la password non deve restare in memoria");
        }
    }

    @Test
    void unreadableUsersFileShowsTheErrorAndKeepsTheLoginOpen() {
        repository.setFailOnLoad(true);

        typeAndLogin("admin", "admin");

        assertEquals(List.of(InMemoryUtenteRepository.LOAD_FAILURE), view.errors);
        assertFalse(view.closed);
        assertTrue(view.passwordsHandedOut.stream().allMatch(p -> Arrays.equals(p, new char[p.length])),
                "la password va azzerata anche quando c'è un errore");
    }

    @Test
    void unexpectedErrorsAreNotTurnedIntoMessagesButThePasswordIsStillWiped() {
        // Un bug non è un errore previsto: deve arrivare al gestore globale di App.
        IAuthService buggy = new IAuthService() {
            @Override
            public boolean ensureDefaultUser() {
                return false;
            }

            @Override
            public Optional<Utente> authenticate(String username, char[] password) {
                throw new IllegalStateException("bug");
            }
        };
        LoginPresenter withBug = new LoginPresenter(buggy, view);
        view.username = "admin";
        view.password = "admin";

        assertThrows(IllegalStateException.class, withBug::login);
        assertTrue(view.errors.isEmpty());
        assertTrue(view.passwordsHandedOut.stream().allMatch(p -> Arrays.equals(p, new char[p.length])));
    }

    @Test
    void noUserBeforeLoggingIn() {
        assertEquals(Optional.<Utente>empty(), presenter.getAuthenticatedUser());
    }

    @Test
    void dependenciesAreRequired() {
        IAuthService auth = new AuthService(repository, new PasswordHasher(PasswordHasher.MIN_COST));
        assertThrows(NullPointerException.class, () -> new LoginPresenter(null, view));
        assertThrows(NullPointerException.class, () -> new LoginPresenter(auth, null));
    }
}
