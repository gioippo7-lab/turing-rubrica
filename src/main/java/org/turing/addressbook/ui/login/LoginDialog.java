package org.turing.addressbook.ui.login;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NonNull;
import org.kordamp.ikonli.materialdesign2.MaterialDesignL;
import org.turing.addressbook.model.auth.Utente;
import org.turing.addressbook.service.auth.IAuthService;
import org.turing.addressbook.ui.common.Toolbars;
import org.turing.addressbook.ui.main.MainFrame;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.util.Optional;

/**
 * Estensione 2: la finestra di login, l'unica mostrata all'avvio, con i campi Utente e Password
 * e il bottone LOGIN, nella toolbar in alto come in tutte le finestre (estensione 3).
 * È modale: {@code setVisible(true)} ritorna quando il login riesce
 * (e la finestra si chiude) oppure quando l'utente la chiude. Invio = LOGIN, Esc = chiudi.
 */
public final class LoginDialog extends JDialog implements ILoginView {

    static final String TITLE = "Login - " + MainFrame.TITLE;

    @Getter(AccessLevel.PACKAGE)
    private final JTextField usernameField = new JTextField(15);
    @Getter(AccessLevel.PACKAGE)
    private final JPasswordField passwordField = new JPasswordField(15);
    @Getter(AccessLevel.PACKAGE)
    private final JButton loginButton =
            Toolbars.button("loginButton", Toolbars.action("LOGIN", MaterialDesignL.LOGIN, Toolbars.BLUE, this::login));

    private final transient LoginPresenter presenter;

    public LoginDialog(@NonNull IAuthService auth) {
        // Owner null (come Window): finestra indipendente, con la sua voce nella barra delle applicazioni.
        super((Window) null, TITLE, ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        presenter = new LoginPresenter(auth, this);

        usernameField.setName("usernameField");
        passwordField.setName("passwordField");

        getRootPane().setDefaultButton(loginButton);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);

        add(Toolbars.toolbar("loginToolbar", loginButton), BorderLayout.NORTH);
        add(createForm(), BorderLayout.CENTER);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    /** L'utente che ha fatto login; vuoto se la finestra è stata chiusa senza riuscirci. */
    public Optional<Utente> getAuthenticatedUser() {
        return presenter.getAuthenticatedUser();
    }

    @Override
    public String getUsername() {
        return usernameField.getText();
    }

    @Override
    public char[] getPassword() {
        return passwordField.getPassword();
    }

    @Override
    public void clearPassword() {
        passwordField.setText("");
        passwordField.requestFocusInWindow();
    }

    @Override
    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, TITLE, JOptionPane.ERROR_MESSAGE);
    }

    @Override
    public void close() {
        dispose();
    }

    /** La verifica bcrypt dura circa un quarto di secondo: intanto si mostra il cursore di attesa. */
    private void login() {
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            presenter.login();
        } finally {
            setCursor(Cursor.getDefaultCursor());
        }
    }

    private JPanel createForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.LINE_START;

        c.gridx = 0;
        c.gridy = 0;
        form.add(new JLabel("Utente:"), c);
        c.gridy = 1;
        form.add(new JLabel("Password:"), c);

        c.gridx = 1;
        c.gridy = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        form.add(usernameField, c);
        c.gridy = 1;
        form.add(passwordField, c);
        return form;
    }
}
