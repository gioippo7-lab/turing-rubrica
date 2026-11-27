package org.turing.addressbook.ui;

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
    static void requiresDisplay() {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Test GUI saltato: ambiente headless");
    }

    @Test
    void hasTitleGreetingAndThreeButtons() throws Exception {
        List<String> names = new ArrayList<>();
        String[] title = new String[1];

        // Creazione e ispezione dei componenti Swing sempre sull'EDT.
        SwingUtilities.invokeAndWait(() -> {
            MainFrame frame = new MainFrame();
            title[0] = frame.getTitle();
            collectNames(frame.getContentPane(), names);
            frame.dispose();
        });

        assertEquals(MainFrame.TITLE, title[0]);
        assertTrue(names.contains("greetingLabel"), "manca l'etichetta di saluto");
        assertTrue(names.contains("newButton"), "manca il bottone Nuovo");
        assertTrue(names.contains("editButton"), "manca il bottone Modifica");
        assertTrue(names.contains("deleteButton"), "manca il bottone Elimina");
    }

    private static void collectNames(Container container, List<String> names) {
        for (Component child : container.getComponents()) {
            if (child.getName() != null) {
                names.add(child.getName());
            }
            if (child instanceof Container nested) {
                collectNames(nested, names);
            }
        }
    }
}
