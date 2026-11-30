package org.turing.addressbook.service.persona;

import org.turing.addressbook.model.persona.Persona;
import org.turing.addressbook.persistence.PersistenceException;

import java.util.List;

/**
 * Operazioni della rubrica viste dall'interfaccia grafica: elenco delle persone,
 * creazione, modifica ed eliminazione, con salvataggio dopo ogni modifica.
 * <p>
 * Le persone sono immutabili: chi le riceve non può alterare la rubrica, solo chiedere
 * di sostituirle con {@link #update(int, Persona)}.
 * Chi si registra con {@link #addChangeListener(Runnable)} viene avvisato dopo ogni
 * caricamento o modifica riuscita (pattern Observer).
 */
public interface IPersonaService {

    /**
     * Sostituisce l'elenco con i dati salvati.
     *
     * @throws PersistenceException se i dati non si possono leggere; l'elenco resta invariato
     */
    void load();

    /**
     * Aggiunge una persona in fondo alla rubrica e salva.
     *
     * @throws ValidationException  se i dati non sono validi (nulla viene salvato)
     * @throws PersistenceException se il salvataggio non riesce (la rubrica resta invariata)
     */
    void add(Persona persona);

    /**
     * Sostituisce la persona in posizione {@code index} e salva.
     *
     * @throws IndexOutOfBoundsException se l'indice non esiste
     * @throws ValidationException       se i dati non sono validi (nulla viene salvato)
     * @throws PersistenceException      se il salvataggio non riesce (la rubrica resta invariata)
     */
    void update(int index, Persona persona);

    /**
     * Elimina la persona in posizione {@code index} e salva.
     *
     * @throws IndexOutOfBoundsException se l'indice non esiste
     * @throws PersistenceException      se il salvataggio non riesce (la rubrica resta invariata)
     */
    void delete(int index);

    /**
     * @return la persona in posizione {@code index}
     * @throws IndexOutOfBoundsException se l'indice non esiste
     */
    Persona get(int index);

    /** @return il numero di persone in rubrica */
    int size();

    /** @return le persone, nell'ordine della rubrica, in una lista non modificabile */
    List<Persona> getAll();

    /** Registra chi va avvisato dopo ogni caricamento o modifica riuscita. */
    void addChangeListener(Runnable listener);
}
