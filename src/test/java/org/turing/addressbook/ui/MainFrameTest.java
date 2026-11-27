package org.turing.addressbook.ui;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.turing.addressbook.model.Persona;
import org.turing.addressbook.service.IPersonaService;
import org.turing.addressbook.service.PersonaService;
import org.turing.addressbook.testing.InMemoryPersonaRepository;

import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

/**
 * Smoke test della finestra principale (costruita ma non mostrata). I bottoni non vengono
 * premuti perché aprirebbero finestre modali: la loro logica è in MainPresenterTest.
 * Su una macchina senza display viene saltato invece di fallire.
 */
class MainFrameTest {

    @BeforeAll
    static void requiresDisplay() {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Test GUI saltato: ambiente headless");
    }

    private static IPersonaService serviceWith(Persona... personas) {
        IPersonaService service = new PersonaService(new InMemoryPersonaRepository(personas));
        service.load();
        return service;
    }

    /** Crea la finestra sull'EDT, la passa al controllo e la chiude. */
    private static void withFrame(IPersonaService service, Consumer<MainFrame> check) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            MainFrame frame = new MainFrame(service);
            try {
                check.accept(frame);
            } finally {
                frame.dispose();
            }
        });
    }

    private static <T extends Component> T find(Container container, String name, Class<T> type) {
        for (Component child : container.getComponents()) {
            if (name.equals(child.getName())) {
                return type.cast(child);
            }
            if (child instanceof Container nested) {
                T found = find(nested, name, type);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static List<String> names(Container container) {
        List<String> names = new ArrayList<>();
        for (Component child : container.getComponents()) {
            if (child.getName() != null) {
                names.add(child.getName());
            }
            if (child instanceof Container nested) {
                names.addAll(names(nested));
            }
        }
        return names;
    }

    @Test
    void hasTitleTableAndThreeButtons() throws Exception {
        withFrame(serviceWith(), frame -> {
            List<String> names = names(frame.getContentPane());
            assertEquals(MainFrame.TITLE, frame.getTitle());
            assertTrue(names.contains("personaTable"), "manca la tabella");
            assertTrue(names.contains("newButton"), "manca il bottone Nuovo");
            assertTrue(names.contains("editButton"), "manca il bottone Modifica");
            assertTrue(names.contains("deleteButton"), "manca il bottone Elimina");
        });
    }

    @Test
    void tableShowsOneRowPerPersonaWithThreeColumns() throws Exception {
        withFrame(serviceWith(new Persona("Steve", "Jobs", "via Cupertino 13", "0612344", 56),
                new Persona("Bill", "Gates", "via Redmond 10", "06688989", 60)), frame -> {
            JTable table = find(frame.getContentPane(), "personaTable", JTable.class);
            assertEquals(2, table.getRowCount());
            assertEquals(3, table.getColumnCount());
            assertEquals("Nome", table.getColumnName(0));
            assertEquals("Cognome", table.getColumnName(1));
            assertEquals("Telefono", table.getColumnName(2));
            assertEquals("Gates", table.getValueAt(1, 1));
            assertEquals(ListSelectionModel.SINGLE_SELECTION, table.getSelectionModel().getSelectionMode());
        });
    }

    @Test
    void selectedIndexFollowsTheTableSelection() throws Exception {
        withFrame(serviceWith(new Persona("A", "Uno", "", "1", 1), new Persona("B", "Due", "", "2", 2)), frame -> {
            JTable table = find(frame.getContentPane(), "personaTable", JTable.class);
            assertEquals(-1, frame.getSelectedIndex(), "nessuna riga selezionata all'avvio");

            table.setRowSelectionInterval(1, 1);
            assertEquals(1, frame.getSelectedIndex());

            table.clearSelection();
            assertEquals(-1, frame.getSelectedIndex());
        });
    }

    @Test
    void tableRefreshesWhenTheServiceChanges() throws Exception {
        IPersonaService service = serviceWith();
        withFrame(service, frame -> {
            JTable table = find(frame.getContentPane(), "personaTable", JTable.class);
            service.add(new Persona("Ada", "Lovelace", "", "123", 36));
            assertEquals(1, table.getRowCount());
            assertEquals("Lovelace", table.getValueAt(0, 1));
        });
    }
}
