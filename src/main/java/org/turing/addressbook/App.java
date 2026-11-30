package org.turing.addressbook;

import org.turing.addressbook.bootstrap.AppPaths;
import org.turing.addressbook.bootstrap.Storage;
import org.turing.addressbook.bootstrap.UiDefaults;
import org.turing.addressbook.common.AppException;
import org.turing.addressbook.persistence.PersistenceException;
import org.turing.addressbook.service.auth.AuthService;
import org.turing.addressbook.service.auth.IAuthService;
import org.turing.addressbook.service.auth.PasswordHasher;
import org.turing.addressbook.service.persona.IPersonaService;
import org.turing.addressbook.service.persona.PersonaService;
import org.turing.addressbook.ui.login.LoginDialog;
import org.turing.addressbook.ui.main.MainFrame;
import org.turing.addressbook.ui.startup.StorageChooser;
import org.turing.addressbook.ui.startup.StorageType;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.util.Optional;

/**
 * Punto di ingresso e "composition root" dell'applicazione: stabilisce l'ordine dell'avvio
 * (scelta dei dati, login, finestra principale) e collega tra loro gli oggetti dei vari strati
 * (dependency injection manuale via costruttore, niente Singleton). Le implementazioni concrete
 * dei repository le sceglie {@link Storage}.
 */
public final class App {

    private App() {
    }

    public static void main(String[] args) {
        // Con il doppio click su Rubrica.jar non c'è una console: gli errori
        // imprevisti vanno mostrati all'utente, altrimenti sparirebbero nel nulla.
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> showUnexpectedError(error));

        // Tutto il codice Swing gira sull'Event Dispatch Thread (EDT).
        SwingUtilities.invokeLater(() -> start(AppPaths.nextToJar()));
    }

    private static void start(AppPaths paths) {
        UiDefaults.install();

        // Prima finestra: da dove leggere e dove salvare persone e utenti.
        Optional<StorageType> choice = StorageChooser.ask();
        if (choice.isEmpty()) {
            System.exit(0); // chiusa senza scegliere
            return;
        }
        Storage storage;
        try {
            storage = Storage.of(choice.get(), paths);
        } catch (PersistenceException e) { // es. credenziali_database.properties mancante
            exitWithError(e.getMessage() + "\nLa rubrica non è stata aperta.");
            return;
        }

        // Login: la finestra principale si apre solo dopo un accesso riuscito.
        IAuthService auth = new AuthService(storage.users(), new PasswordHasher());
        try {
            auth.checkUsersExist(); // utenti.txt mancante o senza utenti, database irraggiungibile...
        } catch (AppException e) {
            exitWithError(e.getMessage() + "\n\n" + storage.users().describeLocation()
                    + "\nLa rubrica non è stata aperta.");
            return;
        }
        LoginDialog login = new LoginDialog(auth);
        login.setVisible(true); // modale: ritorna quando il login riesce o la finestra viene chiusa
        if (login.getAuthenticatedUser().isEmpty()) {
            System.exit(0); // chiusa senza login: la finestra principale non si apre
            return;
        }

        IPersonaService service = new PersonaService(storage.personas());
        try {
            service.load(); // caricamento invisibile all'utente; nessun dato = rubrica vuota
        } catch (PersistenceException e) {
            // Non si apre la finestra: il primo salvataggio sovrascriverebbe i dati illeggibili.
            exitWithError(e.getMessage() + "\n\n" + storage.personas().describeLocation()
                    + "\nLa rubrica non è stata aperta per non sovrascrivere i dati.");
            return;
        }

        MainFrame frame = new MainFrame(service);
        frame.setTitle(MainFrame.TITLE + " - " + choice.get().getLabel());
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        storage.personas().getLoadWarning().ifPresent(warning ->
                JOptionPane.showMessageDialog(frame, warning, MainFrame.TITLE, JOptionPane.WARNING_MESSAGE));
    }

    private static void exitWithError(String message) {
        JOptionPane.showMessageDialog(null, message, MainFrame.TITLE, JOptionPane.ERROR_MESSAGE);
        System.exit(1);
    }

    private static void showUnexpectedError(Throwable error) {
        error.printStackTrace();
        SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(
                null,
                "Si è verificato un errore imprevisto:\n" + error,
                MainFrame.TITLE,
                JOptionPane.ERROR_MESSAGE));
    }
}
