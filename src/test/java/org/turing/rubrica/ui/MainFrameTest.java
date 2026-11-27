package org.turing.rubrica.ui;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

/**
 * Smoke test della finestra principale. Su una macchina senza display
 * (CI senza Xvfb) viene saltato invece di fallire.
 */
class MainFrameTest {

    @BeforeAll
    static void richiedeUnDisplay() {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Test GUI saltato: ambiente headless");
    }

    @Test
    void haTitoloSalutoETreBottoni() throws Exception {
        List<String> nomi = new ArrayList<>();
        String[] titolo = new String[1];

        // Creazione e ispezione dei componenti Swing sempre sull'EDT.
        SwingUtilities.invokeAndWait(() -> {
            MainFrame frame = new MainFrame();
            titolo[0] = frame.getTitle();
            raccogliNomi(frame.getContentPane(), nomi);
            frame.dispose();
        });

        assertEquals(MainFrame.TITOLO, titolo[0]);
        assertTrue(nomi.contains("salutoLabel"), "manca l'etichetta di saluto");
        assertTrue(nomi.contains("nuovoButton"), "manca il bottone Nuovo");
        assertTrue(nomi.contains("modificaButton"), "manca il bottone Modifica");
        assertTrue(nomi.contains("eliminaButton"), "manca il bottone Elimina");
    }

    private static void raccogliNomi(Container contenitore, List<String> nomi) {
        for (Component figlio : contenitore.getComponents()) {
            if (figlio.getName() != null) {
                nomi.add(figlio.getName());
            }
            if (figlio instanceof Container sotto) {
                raccogliNomi(sotto, nomi);
            }
        }
    }
}
