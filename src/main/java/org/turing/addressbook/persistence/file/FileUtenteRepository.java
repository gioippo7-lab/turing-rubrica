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
 * Gli utenti del login in {@code utenti.txt}, una riga {@code username;hash} per utente.
 * <p>
 * Il file arriva con il pacchetto di distribuzione (con l'utente iniziale) e l'applicazione
 * non lo crea mai: se manca è un errore. A differenza della rubrica, anche una riga malformata è
 * un errore e non viene saltata, così un file rovinato non viene letto con meno utenti del dovuto.
 */
@RequiredArgsConstructor
public final class FileUtenteRepository implements IUtenteRepository {

    private static final String SEPARATOR = ";";

    @NonNull
    private final File file;

    @Override
    public List<Utente> loadAll() {
        if (!file.isFile()) {
            throw new PersistenceException("Manca il file " + file.getName()
                    + ": deve trovarsi nella stessa cartella di Rubrica.jar.");
        }
        List<Utente> utenti = new ArrayList<>();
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
