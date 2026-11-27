package org.turing.rubrica;

import org.turing.rubrica.ui.MainFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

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
        Thread.setDefaultUncaughtExceptionHandler((thread, errore) -> mostraErroreImprevisto(errore));

        // Tutto il codice Swing gira sull'Event Dispatch Thread (EDT).
        SwingUtilities.invokeLater(App::avvia);
    }

    private static void avvia() {
        impostaLookAndFeel();

        // Iterazioni successive: qui si collegano gli strati, ad esempio
        //   FilePersonaRepository repository = new FilePersonaRepository(AppPaths.fileDati().toFile());
        //   RubricaService service = new RubricaService(repository);
        //   service.carica();
        //   MainFrame frame = new MainFrame(service);
        MainFrame frame = new MainFrame();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static void impostaLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ReflectiveOperationException | UnsupportedLookAndFeelException e) {
            // Il look and feel di default di Swing va benissimo: si prosegue.
        }
    }

    private static void mostraErroreImprevisto(Throwable errore) {
        errore.printStackTrace();
        SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(
                null,
                "Si è verificato un errore imprevisto:\n" + errore,
                MainFrame.TITOLO,
                JOptionPane.ERROR_MESSAGE));
    }
}
