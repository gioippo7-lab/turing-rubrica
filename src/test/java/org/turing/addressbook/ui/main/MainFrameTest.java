package org.turing.addressbook.ui.main;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.turing.addressbook.model.persona.Persona;
import org.turing.addressbook.service.persona.IPersonaService;
import org.turing.addressbook.service.persona.PersonaService;
import org.turing.addressbook.testing.InMemoryPersonaRepository;
import org.turing.addressbook.testing.ToolbarChecks;
import org.turing.addressbook.ui.editor.PersonaEditorDialog;

import javax.swing.Action;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

/**
 * Smoke test della finestra principale (costruita ma non mostrata). I bottoni non vengono
 * premuti: la loro logica è in MainPresenterTest. Il doppio click sulla tabella invece si
 * simula con eventi del mouse, perché è codice della vista.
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

    private interface FrameCheck {
        void accept(MainFrame frame, JTable table) throws Exception;
    }

    /**
     * Per i test del mouse: il click può aprire un dialogo modale, che bloccherebbe l'EDT dentro
     * invokeAndWait. Per questo il controllo gira sul thread del test, la finestra si crea sull'EDT
     * e alla fine si chiudono tutti i dialoghi rimasti aperti.
     */
    private static void withFrameForMouseTest(IPersonaService service, FrameCheck check) throws Exception {
        MainFrame[] frame = new MainFrame[1];
        SwingUtilities.invokeAndWait(() -> frame[0] = new MainFrame(service));
        try {
            check.accept(frame[0], find(frame[0].getContentPane(), "personaTable", JTable.class));
        } finally {
            SwingUtilities.invokeAndWait(() -> {
                for (Window window : Window.getWindows()) {
                    window.dispose();
                }
            });
        }
    }

    private static Point centerOfRow(JTable table, int row) {
        Rectangle cell = table.getCellRect(row, 0, true);
        return new Point(cell.x + cell.width / 2, cell.y + cell.height / 2);
    }

    /** invokeLater e non invokeAndWait: un dialogo modale aperto dal click non deve bloccare il test. */
    private static void clickOnTable(JTable table, Point point, int clickCount) {
        SwingUtilities.invokeLater(() -> {
            long now = System.currentTimeMillis();
            table.dispatchEvent(new MouseEvent(table, MouseEvent.MOUSE_PRESSED, now,
                    InputEvent.BUTTON1_DOWN_MASK, point.x, point.y, clickCount, false, MouseEvent.BUTTON1));
            table.dispatchEvent(new MouseEvent(table, MouseEvent.MOUSE_RELEASED, now, 0,
                    point.x, point.y, clickCount, false, MouseEvent.BUTTON1));
            table.dispatchEvent(new MouseEvent(table, MouseEvent.MOUSE_CLICKED, now, 0,
                    point.x, point.y, clickCount, false, MouseEvent.BUTTON1));
        });
    }

    /** Il primo dialogo visibile del tipo indicato, o null se entro un secondo non compare. */
    private static <T extends JDialog> T awaitDialog(Class<T> type) throws Exception {
        for (int attempt = 0; attempt < 20; attempt++) {
            SwingUtilities.invokeAndWait(() -> { }); // lascia elaborare all'EDT gli eventi in coda
            for (Window window : Window.getWindows()) {
                if (type.isInstance(window) && window.isShowing()) {
                    return type.cast(window);
                }
            }
            Thread.sleep(50);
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
    void buttonsAreInAToolbarAtTheTopInsteadOfTheBottom() throws Exception {
        withFrame(serviceWith(), frame -> {
            JToolBar toolbar = ToolbarChecks.assertOnlyToolbarButtons(frame.getContentPane(),
                    "Nuovo", "Modifica", "Elimina");
            assertEquals("mainToolbar", toolbar.getName());
        });
    }

    @Test
    void keyboardShortcutsRunTheSameActionsAsTheButtons() throws Exception {
        withFrame(serviceWith(), frame -> {
            int menu = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx(); // Ctrl, Cmd su macOS
            assertSame(buttonAction(frame, "newButton"), actionFor(frame, KeyStroke.getKeyStroke(KeyEvent.VK_N, menu)));
            assertSame(buttonAction(frame, "editButton"), actionFor(frame, KeyStroke.getKeyStroke(KeyEvent.VK_E, menu)));
            assertSame(buttonAction(frame, "deleteButton"), actionFor(frame, KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0)));
        });
    }

    @Test
    void toolbarNewButtonOpensAnEmptyEditor() throws Exception {
        withFrameForMouseTest(serviceWith(), (frame, table) -> {
            JButton newButton = find(frame.getContentPane(), "newButton", JButton.class);
            SwingUtilities.invokeLater(newButton::doClick); // l'editor è modale

            PersonaEditorDialog editor = awaitDialog(PersonaEditorDialog.class);
            assertNotNull(editor, "Nuovo deve aprire l'editor");
            String[] firstName = new String[1];
            SwingUtilities.invokeAndWait(() ->
                    firstName[0] = find(editor.getContentPane(), "firstNameField", JTextField.class).getText());
            assertEquals("", firstName[0]);
        });
    }

    @Test
    void toolbarEditButtonWithoutSelectionShowsTheWarning() throws Exception {
        withFrameForMouseTest(serviceWith(new Persona("A", "Uno", "", "1", 1)), (frame, table) -> {
            JButton editButton = find(frame.getContentPane(), "editButton", JButton.class);
            SwingUtilities.invokeLater(editButton::doClick); // l'avviso è modale

            JDialog warning = awaitDialog(JDialog.class);
            assertNotNull(warning, "manca l'avviso di selezione");
            JOptionPane pane = assertInstanceOf(JOptionPane.class, warning.getContentPane().getComponent(0));
            assertEquals(MainPresenter.EDIT_WITHOUT_SELECTION, pane.getMessage());
        });
    }

    private static Action buttonAction(MainFrame frame, String name) {
        Action action = find(frame.getContentPane(), name, JButton.class).getAction();
        assertNotNull(action, name + " deve usare una Action");
        return action;
    }

    private static Action actionFor(MainFrame frame, KeyStroke keyStroke) {
        Object key = frame.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).get(keyStroke);
        assertNotNull(key, "scorciatoia non registrata: " + keyStroke);
        return frame.getRootPane().getActionMap().get(key);
    }

    @Test
    void tableRowsAreTallerThanTheirText() throws Exception {
        withFrame(serviceWith(), frame -> {
            JTable table = find(frame.getContentPane(), "personaTable", JTable.class);
            int textHeight = table.getFontMetrics(table.getFont()).getHeight();
            assertEquals(textHeight + MainFrame.ROW_PADDING, table.getRowHeight());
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
    void doubleClickOnRowOpensEditorWithThatPersona() throws Exception {
        withFrameForMouseTest(serviceWith(new Persona("A", "Uno", "", "1", 1), new Persona("B", "Due", "", "2", 2)),
                (frame, table) -> {
                    clickOnTable(table, centerOfRow(table, 1), 2);

                    PersonaEditorDialog editor = awaitDialog(PersonaEditorDialog.class);
                    assertNotNull(editor, "il doppio click deve aprire l'editor");
                    String[] firstName = new String[1];
                    int[] selected = new int[1];
                    SwingUtilities.invokeAndWait(() -> {
                        firstName[0] = find(editor.getContentPane(), "firstNameField", JTextField.class).getText();
                        selected[0] = frame.getSelectedIndex();
                    });
                    assertEquals("B", firstName[0], "l'editor deve mostrare la persona della riga cliccata");
                    assertEquals(1, selected[0], "la riga cliccata deve risultare selezionata");
                });
    }

    @Test
    void singleClickDoesNotOpenTheEditor() throws Exception {
        withFrameForMouseTest(serviceWith(new Persona("A", "Uno", "", "1", 1)), (frame, table) -> {
            clickOnTable(table, centerOfRow(table, 0), 1);
            assertNull(awaitDialog(JDialog.class), "un click singolo non deve aprire finestre");
        });
    }

    @Test
    void doubleClickBelowTheRowsDoesNothing() throws Exception {
        withFrameForMouseTest(serviceWith(new Persona("A", "Uno", "", "1", 1)), (frame, table) -> {
            Point belowRows = new Point(10, table.getRowHeight() * table.getRowCount() + 10);
            assertTrue(table.getHeight() > belowRows.y, "la tabella deve riempire la finestra");

            clickOnTable(table, belowRows, 2);
            assertNull(awaitDialog(JDialog.class), "né editor né avviso di selezione mancante");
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
