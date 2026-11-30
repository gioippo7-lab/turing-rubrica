package org.turing.addressbook.ui.main;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.turing.addressbook.model.persona.Persona;
import org.turing.addressbook.service.persona.IPersonaService;
import org.turing.addressbook.service.persona.PersonaService;
import org.turing.addressbook.testing.InMemoryPersonaRepository;

import javax.swing.SwingUtilities;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PersonaTableModelTest {

    private static final Persona STEVE = new Persona("Steve", "Jobs", "via Cupertino 13", "0612344", 56);
    private static final Persona BILL = new Persona("Bill", "Gates", "via Redmond 10", "06688989", 60);

    private IPersonaService service;
    private PersonaTableModel model;
    private final List<Boolean> eventsOnEdt = new ArrayList<>();

    @BeforeEach
    void setUp() throws Exception {
        service = new PersonaService(new InMemoryPersonaRepository(STEVE, BILL));
        service.load();
        SwingUtilities.invokeAndWait(() -> {
            model = new PersonaTableModel(service);
            model.addTableModelListener(e -> eventsOnEdt.add(SwingUtilities.isEventDispatchThread()));
        });
    }

    /** Esegue sull'EDT e attende, come fanno i listener dei bottoni. */
    private static void onEdt(Runnable action) throws Exception {
        SwingUtilities.invokeAndWait(action);
    }

    @Test
    void showsOnlyNameSurnameAndPhoneColumns() {
        assertEquals(3, model.getColumnCount());
        assertEquals("Nome", model.getColumnName(0));
        assertEquals("Cognome", model.getColumnName(1));
        assertEquals("Telefono", model.getColumnName(2));
        assertEquals(String.class, model.getColumnClass(2));
    }

    @Test
    void oneRowPerPersonaWithItsValues() {
        assertEquals(2, model.getRowCount());
        assertEquals("Steve", model.getValueAt(0, 0));
        assertEquals("Jobs", model.getValueAt(0, 1));
        assertEquals("0612344", model.getValueAt(0, 2));
        assertEquals("Bill", model.getValueAt(1, 0));
        assertEquals("Gates", model.getValueAt(1, 1));
        assertEquals("06688989", model.getValueAt(1, 2));
    }

    @Test
    void cellsAreReadOnly() {
        assertFalse(model.isCellEditable(0, 0));
    }

    @Test
    void unknownColumnIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> model.getValueAt(0, 3));
    }

    @Test
    void refreshesAfterEveryChangeOfTheService() throws Exception {
        onEdt(() -> service.add(new Persona("Ada", "Lovelace", "", "123", 36)));
        assertEquals(3, model.getRowCount());
        assertEquals("Lovelace", model.getValueAt(2, 1));

        onEdt(() -> service.delete(0));
        assertEquals(2, model.getRowCount());
        assertEquals("Bill", model.getValueAt(0, 0));

        assertEquals(List.of(true, true), eventsOnEdt);
    }

    @Test
    void changeFromAnotherThreadIsDeliveredOnTheEdt() throws Exception {
        service.add(new Persona("Ada", "Lovelace", "", "123", 36)); // thread del test, non EDT

        onEdt(() -> { }); // attende che l'EDT abbia eseguito l'aggiornamento accodato
        assertEquals(List.of(true), eventsOnEdt);
        assertEquals(3, model.getRowCount());
    }

    @Test
    void serviceIsRequired() {
        assertThrows(NullPointerException.class, () -> new PersonaTableModel(null));
    }

    @Test
    void emptyAddressBookHasNoRows() {
        IPersonaService empty = new PersonaService(new InMemoryPersonaRepository());
        assertTrue(new PersonaTableModel(empty).getRowCount() == 0);
    }
}
