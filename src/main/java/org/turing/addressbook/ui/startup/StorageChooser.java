package org.turing.addressbook.ui.startup;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.turing.addressbook.persistence.StorageType;
import org.turing.addressbook.ui.main.MainFrame;

import javax.swing.JOptionPane;
import java.util.Optional;

/**
 * La prima finestra mostrata all'avvio: chiede se leggere e salvare i dati nella cartella
 * (estensioni 1 e 2) o nel database MySQL (estensione 5). La scelta vale fino alla chiusura.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class StorageChooser {

    static final String TITLE = "Origine dati - " + MainFrame.TITLE;
    static final String MESSAGE = """
            Dove si trovano i dati della rubrica?

            Cartella: la cartella informazioni e il file utenti.txt accanto a Rubrica.jar.
            Database: MySQL, con i dati di accesso di credenziali_database.properties.""";

    private static final StorageType[] OPTIONS = StorageType.values();

    /** Mostra la scelta (modale). @return il tipo scelto; vuoto se la finestra viene chiusa */
    public static Optional<StorageType> ask() {
        String[] labels = new String[OPTIONS.length];
        for (int i = 0; i < OPTIONS.length; i++) {
            labels[i] = OPTIONS[i].getLabel();
        }
        int answer = JOptionPane.showOptionDialog(null, MESSAGE, TITLE, JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE, null, labels, labels[0]);
        return fromAnswer(answer);
    }

    /** Il valore restituito da {@code showOptionDialog} è l'indice del bottone, o -1 se chiusa. */
    static Optional<StorageType> fromAnswer(int answer) {
        return answer >= 0 && answer < OPTIONS.length ? Optional.of(OPTIONS[answer]) : Optional.empty();
    }
}
