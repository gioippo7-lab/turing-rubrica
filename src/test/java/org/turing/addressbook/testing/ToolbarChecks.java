package org.turing.addressbook.testing;

import javax.swing.AbstractButton;
import javax.swing.JButton;
import javax.swing.JToolBar;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

/** Controlli comuni dell'estensione 3 sulle finestre: i bottoni stanno solo nella toolbar in alto. */
public final class ToolbarChecks {

    private ToolbarChecks() {
    }

    /**
     * Verifica che la finestra abbia in alto una toolbar fissa con esattamente questi bottoni
     * (testo e icona), che in basso non ci sia più la pulsantiera e che non ci siano altri bottoni.
     *
     * @return la toolbar
     */
    public static JToolBar assertOnlyToolbarButtons(Container contentPane, String... texts) {
        BorderLayout layout = assertInstanceOf(BorderLayout.class, contentPane.getLayout());
        JToolBar toolbar = assertInstanceOf(JToolBar.class, layout.getLayoutComponent(BorderLayout.NORTH),
                "in alto ci deve essere la toolbar");
        assertNull(layout.getLayoutComponent(BorderLayout.SOUTH), "la pulsantiera in basso non c'è più");
        assertFalse(toolbar.isFloatable());

        List<String> toolbarTexts = new ArrayList<>();
        for (Component child : toolbar.getComponents()) {
            if (child instanceof JButton button) {
                toolbarTexts.add(button.getText());
                assertNotNull(button.getIcon(), "il bottone " + button.getText() + " deve avere un'icona");
            }
        }
        assertEquals(List.of(texts), toolbarTexts);
        assertEquals(texts.length, buttons(contentPane).size(), "nessun bottone fuori dalla toolbar");
        return toolbar;
    }

    /** I bottoni con un testo: le frecce delle scrollbar sono JButton anche loro, ma senza testo. */
    private static List<AbstractButton> buttons(Container container) {
        List<AbstractButton> found = new ArrayList<>();
        for (Component child : container.getComponents()) {
            if (child instanceof JButton button && button.getText() != null && !button.getText().isEmpty()) {
                found.add(button);
            }
            if (child instanceof Container nested) {
                found.addAll(buttons(nested));
            }
        }
        return found;
    }
}
