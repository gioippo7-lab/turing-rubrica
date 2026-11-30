package org.turing.addressbook.testing;

import lombok.Getter;
import lombok.Setter;
import org.turing.addressbook.model.auth.Utente;
import org.turing.addressbook.persistence.IUtenteRepository;
import org.turing.addressbook.persistence.PersistenceException;

import java.util.List;

/** Test double di {@link IUtenteRepository}: utenti in memoria e, a richiesta, errore di lettura. */
public final class InMemoryUtenteRepository implements IUtenteRepository {

    public static final String LOAD_FAILURE = "Lettura simulata di utenti.txt non riuscita.";

    @Getter
    private List<Utente> stored;
    @Getter
    private int saveCount;
    @Setter
    private boolean failOnLoad;

    public InMemoryUtenteRepository(Utente... initial) {
        stored = List.of(initial);
    }

    @Override
    public String describeLocation() {
        return "Memoria";
    }

    @Override
    public List<Utente> loadAll() {
        if (failOnLoad) {
            throw new PersistenceException(LOAD_FAILURE);
        }
        return stored;
    }

    @Override
    public void saveAll(List<Utente> utenti) {
        stored = List.copyOf(utenti);
        saveCount++;
    }
}
