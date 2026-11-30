package org.turing.addressbook.service.persona;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.turing.addressbook.model.persona.Persona;
import org.turing.addressbook.persistence.PersistenceException;
import org.turing.addressbook.testing.InMemoryPersonaRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PersonaServiceTest {

    private static final Persona STEVE = new Persona("Steve", "Jobs", "via Cupertino 13", "0612344", 56);
    private static final Persona BILL = new Persona("Bill", "Gates", "via Redmond 10", "06688989", 60);
    private static final Persona BABBAGE = new Persona("Charles", "Babbage", "via del Mare 22", "0634233", 59);
    private static final Persona INVALID = new Persona("", "Rossi", "via;Roma", "", 200);

    private InMemoryPersonaRepository repository;
    private IPersonaService service; // i test usano solo il contratto
    private int notifications;

    @BeforeEach
    void setUp() {
        repository = new InMemoryPersonaRepository();
        service = new PersonaService(repository);
        service.addChangeListener(() -> notifications++);
    }

    /** Service già caricato con le persone date; il contatore degli avvisi riparte da zero. */
    private void startWith(Persona... personas) {
        repository = new InMemoryPersonaRepository(personas);
        service = new PersonaService(repository);
        service.load();
        service.addChangeListener(() -> notifications++);
        notifications = 0;
    }

    // --- caricamento -------------------------------------------------------------------------

    @Test
    void startsEmpty() {
        assertEquals(0, service.size());
        assertTrue(service.getAll().isEmpty());
    }

    @Test
    void loadFillsListAndNotifies() {
        repository = new InMemoryPersonaRepository(STEVE, BILL);
        service = new PersonaService(repository);
        service.addChangeListener(() -> notifications++);

        service.load();

        assertEquals(List.of(STEVE, BILL), service.getAll());
        assertEquals(1, notifications);
        assertEquals(0, repository.getSaveCount());
    }

    @Test
    void loadFromEmptyRepositoryGivesEmptyAddressBook() {
        service.load();

        assertEquals(0, service.size());
        assertEquals(1, notifications);
    }

    @Test
    void failedLoadKeepsCurrentList() {
        startWith(STEVE);
        repository.setFailOnLoad(true);

        PersistenceException e = assertThrows(PersistenceException.class, () -> service.load());

        assertEquals(InMemoryPersonaRepository.LOAD_FAILURE, e.getMessage());
        assertEquals(List.of(STEVE), service.getAll());
        assertEquals(0, notifications);
    }

    // --- aggiunta ----------------------------------------------------------------------------

    @Test
    void addAppendsSavesWholeListAndNotifies() {
        startWith(STEVE);

        service.add(BILL);

        assertEquals(List.of(STEVE, BILL), service.getAll());
        assertEquals(List.of(List.of(STEVE, BILL)), repository.getSaves());
        assertEquals(1, notifications);
    }

    @Test
    void invalidPersonaIsNeitherAddedNorSaved() {
        startWith(STEVE);

        ValidationException e = assertThrows(ValidationException.class, () -> service.add(INVALID));

        assertEquals(List.of(
                "Il nome è obbligatorio.",
                "Il campo Indirizzo non può contenere il carattere ';' né andare a capo.",
                "L'età deve essere un numero intero compreso tra 0 e 150."), e.getErrors());
        assertEquals(String.join("\n", e.getErrors()), e.getMessage());
        assertEquals(List.of(STEVE), service.getAll());
        assertEquals(0, repository.getSaveCount());
        assertEquals(0, notifications);
    }

    @Test
    void failedSaveOnAddLeavesListUnchanged() {
        startWith(STEVE);
        repository.setFailOnSave(true);

        PersistenceException e = assertThrows(PersistenceException.class, () -> service.add(BILL));

        assertEquals(InMemoryPersonaRepository.SAVE_FAILURE, e.getMessage());
        assertEquals(List.of(STEVE), service.getAll());
        assertEquals(List.of(STEVE), repository.getStored());
        assertEquals(0, notifications);
    }

    @Test
    void changingPersonaAfterAddDoesNotAlterAddressBook() {
        Persona input = BILL.copy();
        service.add(input);

        input.setTelefono("000");

        assertEquals("06688989", service.get(0).getTelefono());
    }

    @Test
    void nullPersonaIsAProgrammingError() {
        assertThrows(NullPointerException.class, () -> service.add(null));
        assertThrows(NullPointerException.class, () -> service.update(0, null));
        assertEquals(0, repository.getSaveCount());
    }

    // --- modifica ----------------------------------------------------------------------------

    @Test
    void replaceUpdatesOnlyThatPositionSavesAndNotifies() {
        startWith(STEVE, BILL, BABBAGE);
        Persona newBill = new Persona("Bill", "Gates", "via Seattle 1", "111", 61);

        service.update(1, newBill);

        assertEquals(List.of(STEVE, newBill, BABBAGE), service.getAll());
        assertEquals(List.of(List.of(STEVE, newBill, BABBAGE)), repository.getSaves());
        assertEquals(1, notifications);
    }

    @Test
    void invalidReplacementIsRejected() {
        startWith(STEVE);

        assertThrows(ValidationException.class, () -> service.update(0, INVALID));

        assertEquals(List.of(STEVE), service.getAll());
        assertEquals(0, repository.getSaveCount());
        assertEquals(0, notifications);
    }

    @Test
    void failedSaveOnUpdateLeavesListUnchanged() {
        startWith(STEVE);
        repository.setFailOnSave(true);

        assertThrows(PersistenceException.class, () -> service.update(0, BILL));

        assertEquals(List.of(STEVE), service.getAll());
        assertEquals(0, notifications);
    }

    // --- eliminazione ------------------------------------------------------------------------

    @Test
    void deleteRemovesSavesAndNotifies() {
        startWith(STEVE, BILL, BABBAGE);

        service.delete(1);

        assertEquals(List.of(STEVE, BABBAGE), service.getAll());
        assertEquals(List.of(List.of(STEVE, BABBAGE)), repository.getSaves());
        assertEquals(1, notifications);
    }

    @Test
    void deletingLastPersonaSavesEmptyList() {
        startWith(STEVE);

        service.delete(0);

        assertEquals(0, service.size());
        assertEquals(List.of(List.of()), repository.getSaves());
    }

    @Test
    void failedSaveOnDeleteLeavesListUnchanged() {
        startWith(STEVE, BILL);
        repository.setFailOnSave(true);

        assertThrows(PersistenceException.class, () -> service.delete(0));

        assertEquals(List.of(STEVE, BILL), service.getAll());
        assertEquals(0, notifications);
    }

    // --- indici ------------------------------------------------------------------------------

    @Test
    void indexOutOfRangeIsRejectedWithoutSaving() {
        startWith(STEVE);

        assertThrows(IndexOutOfBoundsException.class, () -> service.get(1));
        assertThrows(IndexOutOfBoundsException.class, () -> service.get(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> service.update(1, BILL));
        assertThrows(IndexOutOfBoundsException.class, () -> service.delete(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> service.delete(1));

        assertEquals(0, repository.getSaveCount());
        assertEquals(0, notifications);
    }

    // --- incapsulamento ----------------------------------------------------------------------

    @Test
    void getReturnsACopy() {
        startWith(STEVE);

        Persona p = service.get(0);
        assertEquals(STEVE, p);
        assertNotSame(service.get(0), p);

        p.setNome("Modificato");
        assertEquals("Steve", service.get(0).getNome());
    }

    @Test
    void getPersonasCannotBeUsedToChangeTheAddressBook() {
        startWith(STEVE);

        List<Persona> personas = service.getAll();
        assertThrows(UnsupportedOperationException.class, () -> personas.add(BILL));
        assertThrows(UnsupportedOperationException.class, () -> personas.remove(0));

        personas.get(0).setNome("Modificato");
        assertEquals("Steve", service.get(0).getNome());
    }

    @Test
    void everyListenerIsNotified() {
        int[] second = {0};
        service.addChangeListener(() -> second[0]++);

        service.add(STEVE);

        assertEquals(1, notifications);
        assertEquals(1, second[0]);
    }

    @Test
    void repositoryIsRequired() {
        assertThrows(NullPointerException.class, () -> new PersonaService(null));
    }

    // --- caso di test 3 della traccia --------------------------------------------------------

    @Test
    void assignmentCase3_deleteTheMiddleOneThenEditTheLast() {
        Persona a = new Persona("A", "Uno", "", "1", 1);
        Persona b = new Persona("B", "Due", "", "2", 2);
        Persona c = new Persona("C", "Tre", "", "3", 3);
        service.add(a);
        service.add(b);
        service.add(c);

        service.delete(1);
        Persona editedC = new Persona("C", "Tre", "via Nuova", "333", 33);
        service.update(1, editedC);

        assertEquals(List.of(a, editedC), service.getAll());
        assertEquals(List.of(a, editedC), repository.getStored());
        assertEquals(5, repository.getSaveCount());
        assertEquals(5, notifications);
    }
}
