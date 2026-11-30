package org.turing.addressbook.ui.main;

import org.turing.addressbook.model.persona.Persona;

import java.util.Optional;

/**
 * Ciò che {@link MainPresenter} chiede alla finestra principale (MVP "Passive View").
 * La finestra vera è {@link MainFrame}; nei test se ne usa una finta, senza GUI.
 */
public interface IMainView {

    /** @return l'indice nella rubrica della persona selezionata, oppure -1 se non c'è selezione */
    int getSelectedIndex();

    /**
     * Apre l'editor modale sopra la finestra principale.
     *
     * @return la persona confermata con Salva, vuoto se l'utente ha annullato
     */
    Optional<Persona> openEditor(Persona initial);

    /** Avviso per un'azione non possibile (es. nessuna persona selezionata). */
    void showWarning(String message);

    /** Errore di un'operazione (es. salvataggio non riuscito). */
    void showError(String message);

    /** @return true se l'utente risponde Sì */
    boolean confirm(String message);
}
