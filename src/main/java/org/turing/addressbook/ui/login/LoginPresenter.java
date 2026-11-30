package org.turing.addressbook.ui.login;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.turing.addressbook.common.AppException;
import org.turing.addressbook.model.auth.Utente;
import org.turing.addressbook.service.auth.IAuthService;

import java.util.Arrays;
import java.util.Optional;

/** Logica del bottone LOGIN, senza Swing: si verifica con JUnit e una vista finta. */
@RequiredArgsConstructor
public final class LoginPresenter {

    /** Messaggio per username o password sbagliati. */
    public static final String LOGIN_FAILED = "Login errato";

    @NonNull
    private final IAuthService auth;
    @NonNull
    private final ILoginView view;

    private Utente authenticatedUser;

    /** L'utente che ha fatto login; vuoto finché il login non riesce. */
    public Optional<Utente> getAuthenticatedUser() {
        return Optional.ofNullable(authenticatedUser);
    }

    public void login() {
        char[] password = view.getPassword(); // char[], non String: si può cancellare dalla memoria
        try {
            authenticatedUser = auth.authenticate(view.getUsername().trim(), password).orElse(null);
        } catch (AppException e) { // es. utenti.txt illeggibile o database non raggiungibile
            view.showError(e.getMessage());
            return;
        } finally {
            Arrays.fill(password, '\0');
        }
        if (authenticatedUser == null) {
            view.clearPassword();
            view.showError(LOGIN_FAILED); // la finestra principale non si apre: si può riprovare
            return;
        }
        view.close();
    }
}
