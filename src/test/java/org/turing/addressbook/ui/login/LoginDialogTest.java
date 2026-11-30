package org.turing.addressbook.ui.login;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.turing.addressbook.model.auth.Utente;
import org.turing.addressbook.service.auth.AuthService;
import org.turing.addressbook.service.auth.IAuthService;
import org.turing.addressbook.service.auth.PasswordHasher;
import org.turing.addressbook.testing.InMemoryUtenteRepository;
import org.turing.addressbook.testing.ToolbarChecks;

import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JToolBar;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dialog;
import java.awt.GraphicsEnvironment;
import java.awt.Window;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

/** La finestra di login vera: campi, bottone LOGIN e collegamento al presenter. */
class LoginDialogTest {

    private IAuthService auth;

    @BeforeAll
    static void requiresDisplay() {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Test GUI saltato: ambiente headless");
    }

    @BeforeEach
    void setUp() {
        PasswordHasher hasher = new PasswordHasher(PasswordHasher.MIN_COST);
        auth = new AuthService(new InMemoryUtenteRepository(new Utente("admin", hasher.hash("admin".toCharArray()))),
                hasher);
    }

    private static <T> T onEdt(Supplier<T> action) throws Exception {
        AtomicReference<T> result = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> result.set(action.get()));
        return result.get();
    }

    private static List<String> labels(Container container) {
        List<String> texts = new ArrayList<>();
        for (Component child : container.getComponents()) {
            if (child instanceof JLabel label && !label.getText().isEmpty()) {
                texts.add(label.getText());
            }
            if (child instanceof Container nested) {
                texts.addAll(labels(nested));
            }
        }
        return texts;
    }

    @Test
    void hasUserAndPasswordFieldsAndLoginButton() throws Exception {
        LoginDialog dialog = onEdt(() -> new LoginDialog(auth));
        try {
            assertEquals("Login - Rubrica", dialog.getTitle());
            assertEquals(Dialog.ModalityType.APPLICATION_MODAL, dialog.getModalityType());
            assertEquals(List.of("Utente:", "Password:"), labels(dialog.getContentPane()));
            assertEquals("usernameField", dialog.getUsernameField().getName());
            assertInstanceOf(JPasswordField.class, dialog.getPasswordField(), "la password non si vede mentre si scrive");
            assertEquals("LOGIN", dialog.getLoginButton().getText());
            assertSame(dialog.getLoginButton(), dialog.getRootPane().getDefaultButton(), "Invio = LOGIN");
            assertFalse(dialog.getAuthenticatedUser().isPresent());
        } finally {
            onEdt(() -> { dialog.dispose(); return null; });
        }
    }

    @Test
    void loginButtonIsInAToolbarAtTheTop() throws Exception {
        LoginDialog dialog = onEdt(() -> new LoginDialog(auth));
        try {
            JToolBar toolbar = ToolbarChecks.assertOnlyToolbarButtons(dialog.getContentPane(), "LOGIN");
            assertEquals("loginToolbar", toolbar.getName());
            assertSame(toolbar, dialog.getLoginButton().getParent());
        } finally {
            onEdt(() -> { dialog.dispose(); return null; });
        }
    }

    @Test
    void rightCredentialsCloseTheDialogWithTheUser() throws Exception {
        LoginDialog dialog = onEdt(() -> {
            LoginDialog d = new LoginDialog(auth);
            d.getUsernameField().setText("admin");
            d.getPasswordField().setText("admin");
            d.getLoginButton().doClick();
            return d;
        });

        assertEquals("admin", dialog.getAuthenticatedUser().orElseThrow().username());
        assertFalse(dialog.isDisplayable(), "il login riuscito chiude la finestra");
    }

    @Test
    void wrongCredentialsShowLoginErratoAndKeepTheDialog() throws Exception {
        LoginDialog dialog = onEdt(() -> new LoginDialog(auth));
        try {
            // invokeLater: il messaggio è modale e bloccherebbe invokeAndWait.
            SwingUtilities.invokeLater(() -> {
                dialog.getUsernameField().setText("admin");
                dialog.getPasswordField().setText("sbagliata");
                dialog.getLoginButton().doClick();
            });

            JOptionPane message = awaitMessage();
            assertNotNull(message, "manca il messaggio di errore");
            assertEquals("Login errato", message.getMessage());
            onEdt(() -> {
                SwingUtilities.getWindowAncestor(message).dispose();
                return null;
            });

            assertTrue(onEdt(dialog::isDisplayable), "la finestra di login resta aperta per riprovare");
            assertEquals("", onEdt(() -> new String(dialog.getPasswordField().getPassword())));
            assertFalse(dialog.getAuthenticatedUser().isPresent());
        } finally {
            onEdt(() -> {
                for (Window window : Window.getWindows()) {
                    window.dispose();
                }
                return null;
            });
        }
    }

    private static JOptionPane awaitMessage() throws Exception {
        for (int attempt = 0; attempt < 40; attempt++) {
            JOptionPane found = onEdt(() -> {
                for (Window window : Window.getWindows()) {
                    if (window instanceof JDialog d && d.isShowing()
                            && d.getContentPane().getComponentCount() > 0
                            && d.getContentPane().getComponent(0) instanceof JOptionPane pane) {
                        return pane;
                    }
                }
                return null;
            });
            if (found != null) {
                return found;
            }
            Thread.sleep(50);
        }
        return null;
    }
}
