package org.turing.addressbook.persistence.file;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.turing.addressbook.model.persona.Persona;
import org.turing.addressbook.persistence.IPersonaRepository;
import org.turing.addressbook.persistence.PersistenceException;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Persistenza in una cartella ({@code informazioni}) con un file per persona, {@code Persona1.txt},
 * {@code Persona2.txt}, ... Ogni file contiene una riga nel formato di {@link PersonaFormat}.
 * <p>
 * Il nome del file dipende solo dalla posizione nella rubrica, non da nome e cognome: così due
 * omonimi (anche identici in tutto) finiscono in file diversi senza dover cambiare il formato.
 */
@RequiredArgsConstructor
public final class FolderPersonaRepository implements IPersonaRepository {

    /** Solo {@code PersonaN.txt} con N senza zeri iniziali: gli altri file della cartella non si toccano. */
    private static final Pattern PERSONA_FILE = Pattern.compile("Persona([1-9]\\d{0,8})\\.txt");

    @NonNull
    private final File folder;

    /** File {@code PersonaN.txt} scartati perché malformati durante l'ultimo {@link #loadAll()}. */
    @Getter
    private int ignoredEntryCount;

    private static String fileName(int number) {
        return "Persona" + number + ".txt";
    }

    @Override
    public List<Persona> loadAll() {
        List<Persona> personas = new ArrayList<>();
        ignoredEntryCount = 0;
        if (!folder.exists()) {
            return personas; // come per il file unico: cartella assente = rubrica vuota
        }
        for (File file : personaFiles().values()) {
            List<String> lines = TextFiles.readLines(file).stream().filter(line -> !line.isBlank()).toList();
            if (lines.size() != 1) {
                ignoredEntryCount++; // vuoto, oppure più persone nello stesso file
                continue;
            }
            try {
                personas.add(PersonaFormat.parse(lines.get(0)));
            } catch (IllegalArgumentException malformedLine) {
                ignoredEntryCount++;
            }
        }
        return personas;
    }

    /**
     * Riscrive {@code Persona1.txt} ... {@code PersonaN.txt} con le N persone, poi elimina i file con
     * numero maggiore di N (rimasti dopo un'eliminazione). L'ordine conta: se qualcosa si interrompe
     * a metà, nel caso peggiore una persona risulta doppia, ma nessuna va persa.
     */
    @Override
    public void saveAll(List<Persona> personas) {
        createFolderIfMissing();
        for (int i = 0; i < personas.size(); i++) {
            TextFiles.writeAtomically(new File(folder, fileName(i + 1)), List.of(PersonaFormat.format(personas.get(i))));
        }
        for (File orphan : personaFiles().tailMap(personas.size() + 1).values()) {
            delete(orphan);
        }
    }

    @Override
    public String describeLocation() {
        return "Cartella: " + folder.getAbsolutePath();
    }

    @Override
    public Optional<String> getLoadWarning() {
        if (ignoredEntryCount == 0) {
            return Optional.empty();
        }
        return Optional.of(ignoredEntryCount == 1
                ? "1 file non valido nella cartella " + folder.getName() + " è stato ignorato."
                : ignoredEntryCount + " file non validi nella cartella " + folder.getName() + " sono stati ignorati.");
    }

    /** I file {@code PersonaN.txt} della cartella, ordinati per N (Persona2 prima di Persona10). */
    private SortedMap<Integer, File> personaFiles() {
        if (!folder.isDirectory()) {
            throw new PersistenceException(folder.getName() + " esiste ma non è una cartella.");
        }
        File[] files = folder.listFiles();
        if (files == null) {
            throw new PersistenceException("Impossibile leggere la cartella " + folder.getName() + ".");
        }
        SortedMap<Integer, File> byNumber = new TreeMap<>();
        for (File file : files) {
            Matcher matcher = PERSONA_FILE.matcher(file.getName());
            if (file.isFile() && matcher.matches()) {
                byNumber.put(Integer.parseInt(matcher.group(1)), file);
            }
        }
        return byNumber;
    }

    private void createFolderIfMissing() {
        if (folder.isDirectory()) {
            return;
        }
        if (folder.exists()) {
            throw new PersistenceException(folder.getName() + " esiste ma non è una cartella.");
        }
        if (!folder.mkdirs() && !folder.isDirectory()) {
            throw new PersistenceException("Impossibile creare la cartella " + folder.getAbsolutePath() + ".");
        }
    }

    private static void delete(File file) {
        try {
            Files.deleteIfExists(file.toPath());
        } catch (IOException e) {
            throw new PersistenceException("Impossibile eliminare " + file.getName() + ".", e);
        }
    }
}
