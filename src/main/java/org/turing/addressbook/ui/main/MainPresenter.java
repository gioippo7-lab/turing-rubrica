package org.turing.addressbook.ui.main;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.turing.addressbook.model.persona.Persona;
import org.turing.addressbook.persistence.PersistenceException;
import org.turing.addressbook.service.persona.IPersonaService;
import org.turing.addressbook.service.persona.ValidationException;

/**
 * Logica dei bottoni Nuovo / Modifica / Elimina. Non usa Swing: parla con la finestra solo
 * tramite {@link IMainView}, quindi si verifica con JUnit e una finestra finta.
 */
@RequiredArgsConstructor
public final class MainPresenter {

    static final String EDIT_WITHOUT_SELECTION = "Per modificare è necessario prima selezionare una persona.";
    static final String DELETE_WITHOUT_SELECTION = "Per eliminare è necessario prima selezionare una persona.";

    @NonNull
    private final IPersonaService service;
    @NonNull
    private final IMainView view;

    /** Nuovo: editor con tutti i campi vuoti; con Salva la persona viene aggiunta e salvata. */
    public void create() {
        view.openEditor(Persona.empty()).ifPresent(p -> run(() -> service.add(p)));
    }

    /** Modifica: richiede una selezione; l'editor si apre con i dati della persona selezionata. */
    public void edit() {
        int index = view.getSelectedIndex();
        if (index < 0) {
            view.showWarning(EDIT_WITHOUT_SELECTION);
            return;
        }
        view.openEditor(service.get(index)).ifPresent(p -> run(() -> service.update(index, p)));
    }

    /** Elimina: richiede una selezione e una conferma; con No non succede nulla. */
    public void delete() {
        int index = view.getSelectedIndex();
        if (index < 0) {
            view.showWarning(DELETE_WITHOUT_SELECTION);
            return;
        }
        Persona p = service.get(index);
        if (view.confirm("Eliminare la persona " + p.getNome() + " " + p.getCognome() + "?")) {
            run(() -> service.delete(index));
        }
    }

    /** Gli errori previsti diventano un messaggio all'utente; la rubrica resta com'era. */
    private void run(Runnable operation) {
        try {
            operation.run();
        } catch (ValidationException | PersistenceException e) {
            view.showError(e.getMessage());
        }
    }
}
