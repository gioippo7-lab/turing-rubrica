package org.turing.addressbook.persistence.file;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.turing.addressbook.model.auth.Utente;
import org.turing.addressbook.persistence.IUtenteRepository;
import org.turing.addressbook.persistence.PersistenceException;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Estensione 2: gli utenti in {@code utenti.txt}, una riga {@code username;hash} per utente.
 * <p>
 * A differenza della rubrica, una riga malformata è un errore e non viene saltata: se il file
 * si rovinasse e venisse letto come vuoto, all'avvio si ricreerebbe l'utente admin/admin.
 */
@RequiredArgsConstructor
public final class FileUtenteRepository implements IUtenteRepository {

    private static final String SEPARATOR = ";";

    @NonNull
    private final File file;

    @Override
    public List<Utente> loadAll() {
        List<Utente> utenti = new ArrayList<>();
        if (!file.exists()) {
            return utenti;
        }
        List<String> lines = TextFiles.readLines(file);
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isBlank()) {
                continue;
            }
            String[] fields = line.split(SEPARATOR, -1);
            if (fields.length != 2 || fields[0].isBlank() || fields[1].isBlank()) {
                throw new PersistenceException("La riga " + (i + 1) + " di " + file.getName() + " non è valida.");
            }
            utenti.add(new Utente(fields[0].trim(), fields[1].trim()));
        }
        return utenti;
    }

    @Override
    public void saveAll(List<Utente> utenti) {
        List<String> lines = new ArrayList<>();
        for (Utente utente : utenti) {
            if (utente.username().isBlank() || !utente.username().matches("[^;\\r\\n]+")) {
                throw new IllegalArgumentException("Username non valido: " + utente.username());
            }
            lines.add(utente.username() + SEPARATOR + utente.passwordHash());
        }
        TextFiles.writeAtomically(file, lines);
    }

    @Override
    public String describeLocation() {
        return "File: " + file.getAbsolutePath();
    }
}
