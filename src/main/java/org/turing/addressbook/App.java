package org.turing.addressbook;

import org.turing.addressbook.persistence.FileUtenteRepository;
import org.turing.addressbook.persistence.FolderPersonaRepository;
import org.turing.addressbook.persistence.PersistenceException;
import org.turing.addressbook.service.AuthService;
import org.turing.addressbook.service.IAuthService;
import org.turing.addressbook.service.IPersonaService;
import org.turing.addressbook.service.PasswordHasher;
import org.turing.addressbook.service.PersonaService;
import org.turing.addressbook.ui.LoginDialog;
import org.turing.addressbook.ui.MainFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import java.io.File;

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

        // Estensione 2: la finestra di login è l'unica mostrata all'avvio.
        File usersFile = AppPaths.usersFile().toFile();
        IAuthService auth = new AuthService(new FileUtenteRepository(usersFile), new PasswordHasher());
        try {
            auth.ensureDefaultUser(); // primo avvio: crea admin / admin
        } catch (PersistenceException e) {
            exitWithError(e.getMessage() + "\n\nFile: " + usersFile.getAbsolutePath()
                    + "\nLa rubrica non è stata aperta.");
            return;
        }
        LoginDialog login = new LoginDialog(auth);
        login.setVisible(true); // modale: ritorna quando il login riesce o la finestra viene chiusa
        if (login.getAuthenticatedUser().isEmpty()) {
            System.exit(0); // chiusa senza login: la finestra principale non si apre
            return;
        }

        // Estensione 1: un file per persona nella cartella "informazioni". Per tornare al file
        // unico informazioni.txt basta: new FilePersonaRepository(AppPaths.dataFile().toFile()).
        File dataFolder = AppPaths.dataFolder().toFile();
        FolderPersonaRepository repository = new FolderPersonaRepository(dataFolder);
        IPersonaService service = new PersonaService(repository);
        try {
            service.load(); // caricamento invisibile all'utente; cartella assente = rubrica vuota
        } catch (PersistenceException e) {
            // Non si apre la finestra: il primo salvataggio sovrascriverebbe i dati illeggibili.
            exitWithError(e.getMessage() + "\n\nCartella: " + dataFolder.getAbsolutePath()
                    + "\nLa rubrica non è stata aperta per non sovrascrivere i dati.");
            return;
        }

        MainFrame frame = new MainFrame(service);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        int ignored = repository.getIgnoredFileCount();
        if (ignored > 0) {
            JOptionPane.showMessageDialog(frame, ignoredFilesMessage(ignored, dataFolder.getName()),
                    MainFrame.TITLE, JOptionPane.WARNING_MESSAGE);
        }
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
