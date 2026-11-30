package org.turing.addressbook.ui.main;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.turing.addressbook.model.persona.Persona;
import org.turing.addressbook.persistence.IPersonaRepository;
import org.turing.addressbook.service.persona.IPersonaService;
import org.turing.addressbook.service.persona.PersonaService;
import org.turing.addressbook.testing.InMemoryPersonaRepository;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Logica dei bottoni Nuovo / Modifica / Elimina, verificata con una finestra finta (nessuna GUI). */
class MainPresenterTest {

    private static final Persona STEVE = new Persona("Steve", "Jobs", "via Cupertino 13", "0612344", 56);
    private static final Persona BILL = new Persona("Bill", "Gates", "via Redmond 10", "06688989", 60);
    private static final Persona BABBAGE = new Persona("Charles", "Babbage", "via del Mare 22", "0634233", 59);

    /** Finta finestra principale: le risposte dell'utente si preparano prima, le richieste si registrano. */
    static final class FakeView implements IMainView {
        int selectedIndex = -1;
        boolean confirmAnswer;
        final Deque<Optional<Persona>> editorAnswers = new ArrayDeque<>();
        final List<Persona> editorOpenedWith = new ArrayList<>();
        final List<String> warnings = new ArrayList<>();
        final List<String> errors = new ArrayList<>();
        final List<String> confirmations = new ArrayList<>();

        @Override
        public int getSelectedIndex() {
            return selectedIndex;
        }

        @Override
        public Optional<Persona> openEditor(Persona initial) {
            editorOpenedWith.add(initial);
            return editorAnswers.removeFirst(); // se il test non ha previsto l'editor, fallisce qui
        }

        @Override
        public void showWarning(String message) {
            warnings.add(message);
        }

        @Override
        public void showError(String message) {
            errors.add(message);
        }

        @Override
        public boolean confirm(String message) {
            confirmations.add(message);
            return confirmAnswer;
        }
    }

    private InMemoryPersonaRepository repository;
    private IPersonaService service;
    private FakeView view;
    private MainPresenter presenter;

    @BeforeEach
    void setUp() {
        repository = new InMemoryPersonaRepository();
        service = new PersonaService(repository);
        service.load();
        view = new FakeView();
        presenter = new MainPresenter(service, view);
    }

    private void addThroughNewButton(Persona p) {
        view.editorAnswers.add(Optional.of(p));
        presenter.create();
    }

    // --- Nuovo -------------------------------------------------------------------------------

    @Test
    void assignmentCase1_newPersonaIsAddedAndSaved() {
        addThroughNewButton(STEVE);

        assertEquals(List.of(Persona.empty()), view.editorOpenedWith, "l'editor deve aprirsi con tutti i campi vuoti");
        assertEquals(List.of(STEVE), service.getAll());
        assertEquals(List.of(STEVE), repository.getStored());
        assertTrue(view.warnings.isEmpty() && view.errors.isEmpty());
    }

    @Test
    void newCancelledAddsNothing() {
        view.editorAnswers.add(Optional.empty());

        presenter.create();

        assertEquals(0, service.size());
        assertEquals(0, repository.getSaveCount());
    }

    // --- Modifica ----------------------------------------------------------------------------

    @Test
    void assignmentCase2_editOpensEditorWithSelectedPersona() {
        addThroughNewButton(STEVE);
        addThroughNewButton(BILL);
        view.selectedIndex = 1;
        view.editorAnswers.add(Optional.empty());

        presenter.edit();

        assertEquals(BILL, view.editorOpenedWith.get(2));
    }

    @Test
    void editSavesChangesInPlace() {
        addThroughNewButton(STEVE);
        addThroughNewButton(BILL);
        Persona newBill = new Persona("Bill", "Gates", "via Seattle 1", "111", 61);
        view.selectedIndex = 1;
        view.editorAnswers.add(Optional.of(newBill));

        presenter.edit();

        assertEquals(List.of(STEVE, newBill), service.getAll());
        assertEquals(List.of(STEVE, newBill), repository.getStored());
    }

    @Test
    void editWithoutSelectionShowsAssignmentMessage() {
        addThroughNewButton(STEVE);

        presenter.edit();

        assertEquals(List.of("Per modificare è necessario prima selezionare una persona."), view.warnings);
        assertEquals(1, view.editorOpenedWith.size(), "l'editor non deve aprirsi");
    }

    @Test
    void editCancelledChangesNothing() {
        addThroughNewButton(STEVE);
        view.selectedIndex = 0;
        view.editorAnswers.add(Optional.empty());

        presenter.edit();

        assertEquals(List.of(STEVE), service.getAll());
        assertEquals(1, repository.getSaveCount());
    }

    // --- Elimina -----------------------------------------------------------------------------

    @Test
    void deleteWithoutSelectionShowsAssignmentMessage() {
        addThroughNewButton(STEVE);

        presenter.delete();

        assertEquals(List.of("Per eliminare è necessario prima selezionare una persona."), view.warnings);
        assertTrue(view.confirmations.isEmpty());
        assertEquals(1, service.size());
    }

    @Test
    void deleteAsksAssignmentConfirmationAndNoKeepsPersona() {
        addThroughNewButton(STEVE);
        addThroughNewButton(BILL);
        view.selectedIndex = 1;
        view.confirmAnswer = false;

        presenter.delete();

        assertEquals(List.of("Eliminare la persona Bill Gates?"), view.confirmations);
        assertEquals(List.of(STEVE, BILL), service.getAll());
        assertEquals(2, repository.getSaveCount());
    }

    @Test
    void deleteConfirmedRemovesFromListAndFile() {
        addThroughNewButton(STEVE);
        addThroughNewButton(BILL);
        view.selectedIndex = 0;
        view.confirmAnswer = true;

        presenter.delete();

        assertEquals(List.of("Eliminare la persona Steve Jobs?"), view.confirmations);
        assertEquals(List.of(BILL), service.getAll());
        assertEquals(List.of(BILL), repository.getStored());
    }

    @Test
    void assignmentCase3_deleteTheMiddleOneThenEditTheLast() {
        addThroughNewButton(STEVE);
        addThroughNewButton(BILL);
        addThroughNewButton(BABBAGE);

        view.selectedIndex = 1;
        view.confirmAnswer = true;
        presenter.delete();

        Persona editedBabbage = new Persona("Charles", "Babbage", "via Nuova 1", "333", 60);
        view.selectedIndex = 1;
        view.editorAnswers.add(Optional.of(editedBabbage));
        presenter.edit();

        assertEquals(List.of("Eliminare la persona Bill Gates?"), view.confirmations);
        assertEquals(BABBAGE, view.editorOpenedWith.get(3), "l'editor riceve i dati dell'ultima persona");
        assertEquals(List.of(STEVE, editedBabbage), service.getAll());
        assertEquals(List.of(STEVE, editedBabbage), repository.getStored());
    }

    // --- errori ------------------------------------------------------------------------------

    @Test
    void saveFailureOnNewIsShownAndNothingIsAdded() {
        repository.setFailOnSave(true);

        addThroughNewButton(STEVE);

        assertEquals(List.of(InMemoryPersonaRepository.SAVE_FAILURE), view.errors);
        assertEquals(0, service.size());
    }

    @Test
    void saveFailureOnEditIsShownAndNothingChanges() {
        addThroughNewButton(STEVE);
        repository.setFailOnSave(true);
        view.selectedIndex = 0;
        view.editorAnswers.add(Optional.of(BILL));

        presenter.edit();

        assertEquals(List.of(InMemoryPersonaRepository.SAVE_FAILURE), view.errors);
        assertEquals(List.of(STEVE), service.getAll());
    }

    @Test
    void saveFailureOnDeleteIsShownAndNothingIsRemoved() {
        addThroughNewButton(STEVE);
        repository.setFailOnSave(true);
        view.selectedIndex = 0;
        view.confirmAnswer = true;

        presenter.delete();

        assertEquals(List.of(InMemoryPersonaRepository.SAVE_FAILURE), view.errors);
        assertEquals(List.of(STEVE), service.getAll());
    }

    @Test
    void validationErrorFromServiceIsShown() {
        addThroughNewButton(new Persona("", "Rossi", "", "", 30));

        assertEquals(List.of("Il nome è obbligatorio."), view.errors);
        assertEquals(0, service.size());
    }

    @Test
    void unexpectedErrorsAreNotTurnedIntoMessages() {
        // Un bug non è un errore previsto: deve arrivare al gestore globale di App, non sparire in un messaggio.
        IPersonaRepository buggy = new IPersonaRepository() {
            @Override
            public List<Persona> loadAll() {
                return List.of();
            }

            @Override
            public void saveAll(List<Persona> personas) {
                throw new IllegalStateException("bug");
            }

            @Override
            public String describeLocation() {
                return "prova";
            }
        };
        MainPresenter withBug = new MainPresenter(new PersonaService(buggy), view);
        view.editorAnswers.add(Optional.of(STEVE));

        assertThrows(IllegalStateException.class, withBug::create);
        assertTrue(view.errors.isEmpty());
    }

    @Test
    void dependenciesAreRequired() {
        assertThrows(NullPointerException.class, () -> new MainPresenter(null, view));
        assertThrows(NullPointerException.class, () -> new MainPresenter(service, null));
    }
}
