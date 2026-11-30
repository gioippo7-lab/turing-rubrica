package org.turing.addressbook.ui.login;

/**
 * Ciò che {@link LoginPresenter} chiede alla finestra di login
 * (MVP Passive View, come {@link org.turing.addressbook.ui.main.IMainView}).
 */
public interface ILoginView {

    String getUsername();

    /** Un array nuovo a ogni chiamata, che il presenter azzera dopo l'uso (come {@code JPasswordField}). */
    char[] getPassword();

    void clearPassword();

    void showError(String message);

    /** Chiude la finestra di login: l'applicazione prosegue con la finestra principale. */
    void close();
}
