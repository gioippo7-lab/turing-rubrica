package org.turing.addressbook.testing;

import lombok.Setter;
import org.turing.addressbook.model.persona.Persona;
import org.turing.addressbook.persistence.PersistenceException;
import org.turing.addressbook.persistence.IPersonaRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * Test double di {@link IPersonaRepository}: tiene i dati in memoria, registra ogni salvataggio
 * e, a richiesta, simula un errore di lettura o di scrittura (disco pieno, file bloccato...).
 * Conserva liste non modificabili, così i test vedono esattamente cosa è stato "scritto".
 */
public final class InMemoryPersonaRepository implements IPersonaRepository {

    public static final String LOAD_FAILURE = "Lettura simulata non riuscita.";
    public static final String SAVE_FAILURE = "Salvataggio simulato non riuscito.";

    private List<Persona> stored;
    private final List<List<Persona>> saves = new ArrayList<>();

    @Setter
    private boolean failOnLoad;
    @Setter
    private boolean failOnSave;

    public InMemoryPersonaRepository(Persona... initial) {
        stored = List.of(initial);
    }

    @Override
    public String describeLocation() {
        return "Memoria";
    }

    @Override
    public List<Persona> loadAll() {
        if (failOnLoad) {
            throw new PersistenceException(LOAD_FAILURE);
        }
        return new ArrayList<>(stored);
    }

    @Override
    public void saveAll(List<Persona> personas) {
        if (failOnSave) {
            throw new PersistenceException(SAVE_FAILURE);
        }
        stored = List.copyOf(personas);
        saves.add(stored);
    }

    /** Contenuto attuale, come se fosse il file su disco. */
    public List<Persona> getStored() {
        return stored;
    }

    /** Ogni lista passata a {@link #saveAll}, in ordine. */
    public List<List<Persona>> getSaves() {
        return List.copyOf(saves);
    }

    public int getSaveCount() {
        return saves.size();
    }
}
