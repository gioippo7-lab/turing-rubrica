package org.turing.addressbook;

import org.turing.addressbook.persistence.jdbc.DatabaseConfig;
import org.turing.addressbook.persistence.file.FileUtenteRepository;
import org.turing.addressbook.persistence.file.FolderPersonaRepository;
import org.turing.addressbook.persistence.IPersonaRepository;
import org.turing.addressbook.persistence.IUtenteRepository;
import org.turing.addressbook.persistence.jdbc.JdbcPersonaRepository;
import org.turing.addressbook.persistence.jdbc.JdbcUtenteRepository;
import org.turing.addressbook.persistence.PersistenceException;
import org.turing.addressbook.persistence.StorageType;
import org.turing.addressbook.service.auth.AuthService;
import org.turing.addressbook.service.auth.IAuthService;
import org.turing.addressbook.service.persona.IPersonaService;
import org.turing.addressbook.service.auth.PasswordHasher;
import org.turing.addressbook.service.persona.PersonaService;
import org.turing.addressbook.ui.login.LoginDialog;
import org.turing.addressbook.ui.main.MainFrame;
import org.turing.addressbook.ui.startup.StorageChooser;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import java.util.Optional;

/**
 * Punto di ingresso e "composition root" dell'applicazione: è l'unico posto
 * in cui si creano gli oggetti dei vari strati e li si collega tra loro
 * (dependency injection manuale via costruttore, niente Singleton).
 */
public final class App {

    private App() {
    }

    public static void main(String[] args) {
        // Con il doppio click su Rubrica.jar non c'è una console: gli errori
        // imprevisti vanno mostrati all'utente, altrimenti sparirebbero nel nulla.
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> showUnexpectedError(error));

        // Tutto il codice Swing gira sull'Event Dispatch Thread (EDT).
        SwingUtilities.invokeLater(App::start);
    }

    private static void start() {
        setUpLookAndFeel();
        useItalianDialogButtons();

        // Prima finestra: da dove leggere e dove salvare persone e utenti.
        Optional<StorageType> choice = StorageChooser.ask();
        if (choice.isEmpty()) {
            System.exit(0); // chiusa senza scegliere
            return;
        }
        Storage storage;
        try {
            storage = createStorage(choice.get());
        } catch (PersistenceException e) { // es. credenziali_database.properties mancante
            exitWithError(e.getMessage() + "\nLa rubrica non è stata aperta.");
            return;
        }

        // Estensione 2: la finestra di login, mostrata da sola dopo la scelta.
        IAuthService auth = new AuthService(storage.users(), new PasswordHasher());
        try {
            auth.ensureDefaultUser(); // nessun utente ancora: crea admin / admin
        } catch (PersistenceException e) {
            exitWithError(e.getMessage() + "\n\n" + storage.usersLocation() + "\nLa rubrica non è stata aperta.");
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
            exitWithError(e.getMessage() + "\n\n" + storage.personasLocation()
                    + "\nLa rubrica non è stata aperta per non sovrascrivere i dati.");
            return;
        }

        MainFrame frame = new MainFrame(service);
        frame.setTitle(MainFrame.TITLE + " - " + choice.get().getLabel());
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        if (storage.personas() instanceof FolderPersonaRepository folder && folder.getIgnoredFileCount() > 0) {
            JOptionPane.showMessageDialog(frame,
                    ignoredFilesMessage(folder.getIgnoredFileCount(), AppPaths.DATA_FOLDER_NAME),
                    MainFrame.TITLE, JOptionPane.WARNING_MESSAGE);
        }
    }

    /**
     * Factory method (pattern Strategy): l'unico punto che sceglie le implementazioni concrete
     * dei repository. Il resto dell'applicazione vede solo le interfacce.
     *
     * @throws PersistenceException se le credenziali del database mancano o non sono valide
     */
    static Storage createStorage(StorageType type) {
        return switch (type) {
            case FOLDER -> new Storage(
                    new FileUtenteRepository(AppPaths.usersFile().toFile()),
                    new FolderPersonaRepository(AppPaths.dataFolder().toFile()),
                    "File: " + AppPaths.usersFile().toAbsolutePath(),
                    "Cartella: " + AppPaths.dataFolder().toAbsolutePath());
            case DATABASE -> {
                DatabaseConfig config = DatabaseConfig.read(AppPaths.databaseCredentialsFile());
                String location = "Database: " + config.describe();
                yield new Storage(new JdbcUtenteRepository(config), new JdbcPersonaRepository(config),
                        location, location);
            }
        };
    }

    /** I due repository scelti e dove si trovano i dati, da citare nei messaggi di errore. */
    record Storage(IUtenteRepository users, IPersonaRepository personas,
                   String usersLocation, String personasLocation) {
    }

    static String ignoredFilesMessage(int count, String folderName) {
        return count == 1
                ? "1 file non valido nella cartella " + folderName + " è stato ignorato."
                : count + " file non validi nella cartella " + folderName + " sono stati ignorati.";
    }

    private static void exitWithError(String message) {
        JOptionPane.showMessageDialog(null, message, MainFrame.TITLE, JOptionPane.ERROR_MESSAGE);
        System.exit(1);
    }

    private static void setUpLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ReflectiveOperationException | UnsupportedLookAndFeelException e) {
            // Il look and feel di default di Swing va benissimo: si prosegue.
        }
    }

    /** "Sì/No/Annulla" anche se il sistema operativo è in un'altra lingua. */
    private static void useItalianDialogButtons() {
        UIManager.put("OptionPane.yesButtonText", "Sì");
        UIManager.put("OptionPane.noButtonText", "No");
        UIManager.put("OptionPane.cancelButtonText", "Annulla");
        UIManager.put("OptionPane.okButtonText", "OK");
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
