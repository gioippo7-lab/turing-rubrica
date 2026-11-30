package org.turing.addressbook.persistence;

import org.turing.addressbook.model.persona.Persona;

import java.util.List;
import java.util.Optional;

/**
 * Contratto dello strato di persistenza (pattern Repository): il resto dell'applicazione
 * non sa dove e come vengono salvate le persone.
 */
public interface IPersonaRepository {

    /**
     * Legge tutte le persone salvate, nell'ordine in cui sono state salvate.
     *
     * @return le persone; lista vuota se non è ancora stato salvato nulla
     * @throws PersistenceException se i dati esistono ma non si possono leggere
     */
    List<Persona> loadAll();

    /**
     * Sostituisce i dati salvati con l'intera lista passata, nello stesso ordine.
     *
     * @throws PersistenceException se il salvataggio non riesce; in tal caso i dati salvati
     *                              in precedenza restano intatti
     */
    void saveAll(List<Persona> personas);

    /** Dove sono i dati, da citare nei messaggi di errore (es. "Cartella: .../informazioni"). */
    String describeLocation();

    /**
     * Avviso da mostrare all'utente sull'ultimo {@link #loadAll()}, ad esempio quanti file
     * malformati sono stati ignorati.
     *
     * @return vuoto se tutto è stato letto (sempre vuoto per chi non scarta mai nulla)
     */
    default Optional<String> getLoadWarning() {
        return Optional.empty();
    }
}
