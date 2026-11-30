package org.turing.addressbook.service.persona;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.turing.addressbook.model.persona.Persona;
import org.turing.addressbook.persistence.IPersonaRepository;
import org.turing.addressbook.persistence.PersistenceException;
import org.turing.addressbook.model.persona.PersonaValidator;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Implementazione di {@link IPersonaService}: possiede la lista delle persone, la tiene
 * allineata al repository dopo ogni modifica e avvisa chi osserva, ad esempio la tabella.
 * <p>
 * Regola chiave: prima si salva, poi si aggiorna la memoria. Se il salvataggio fallisce la
 * {@link PersistenceException} arriva al chiamante e lista in memoria e dati salvati restano coerenti.
 * <p>
 * Non è thread-safe: va usato da un solo thread (in pratica l'EDT di Swing).
 */
@RequiredArgsConstructor
public final class PersonaService implements IPersonaService {

    @NonNull
    private final IPersonaRepository repository;

    // La traccia cita Vector "ad esempio": se richiesto basta sostituire con new Vector<>().
    private final List<Persona> personas = new ArrayList<>();
    private final List<Runnable> changeListeners = new CopyOnWriteArrayList<>();

    @Override
    public void load() {
        List<Persona> loaded = repository.loadAll();
        personas.clear();
        loaded.forEach(p -> personas.add(p.copy()));
        notifyListeners();
    }

    @Override
    public Persona get(int index) {
        return personas.get(index).copy();
    }

    @Override
    public List<Persona> getAll() {
        return personas.stream().map(Persona::copy).toList();
    }

    @Override
    public void add(@NonNull Persona persona) {
        validate(persona);
        List<Persona> updated = new ArrayList<>(personas);
        updated.add(persona.copy());
        saveAndApply(updated);
    }

    @Override
    public void update(int index, @NonNull Persona persona) {
        Objects.checkIndex(index, personas.size());
        validate(persona);
        List<Persona> updated = new ArrayList<>(personas);
        updated.set(index, persona.copy());
        saveAndApply(updated);
    }

    @Override
    public void delete(int index) {
        Objects.checkIndex(index, personas.size());
        List<Persona> updated = new ArrayList<>(personas);
        updated.remove(index);
        saveAndApply(updated);
    }

    @Override
    public int size() {
        return personas.size();
    }

    @Override
    public void addChangeListener(@NonNull Runnable listener) {
        changeListeners.add(listener);
    }

    private void saveAndApply(List<Persona> updated) {
        repository.saveAll(List.copyOf(updated)); // se lancia, la memoria non è stata toccata
        personas.clear();
        personas.addAll(updated);
        notifyListeners();
    }

    private static void validate(Persona persona) {
        List<String> errors = PersonaValidator.validate(persona);
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }

    private void notifyListeners() {
        changeListeners.forEach(Runnable::run);
    }
}
