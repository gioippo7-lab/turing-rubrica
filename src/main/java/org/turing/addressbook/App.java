package org.turing.addressbook;

import org.turing.addressbook.ui.MainFrame;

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
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> showUnexpectedError(error));

        // Tutto il codice Swing gira sull'Event Dispatch Thread (EDT).
        SwingUtilities.invokeLater(App::start);
    }

    private static void start() {
        setUpLookAndFeel();

        // Iterazioni successive: qui si creano repository e service,
        // si caricano i dati e si passa il service alla MainFrame.
        MainFrame frame = new MainFrame();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static void setUpLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ReflectiveOperationException | UnsupportedLookAndFeelException e) {
            // Il look and feel di default di Swing va benissimo: si prosegue.
        }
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
