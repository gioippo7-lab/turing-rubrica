package org.turing.addressbook.persistence;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.turing.addressbook.model.Persona;

import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Persistenza su un unico file di testo ({@code informazioni.txt}), una persona per riga,
 * con {@link Scanner}, {@link PrintStream} e {@link File} come richiesto dalla traccia.
 */
@RequiredArgsConstructor
public final class FilePersonaRepository implements IPersonaRepository {

    private static final char BYTE_ORDER_MARK = '\uFEFF';

    @NonNull
    private final File file;

    /** Righe scartate perché malformate durante l'ultimo {@link #loadAll()}. */
    @Getter
    private int ignoredLineCount;

    @Override
    public List<Persona> loadAll() {
        List<Persona> personas = new ArrayList<>();
        ignoredLineCount = 0;
        if (!file.exists()) {
            return personas; // requisito: se il file non esiste non succede nulla
        }
        try (Scanner scanner = new Scanner(file, StandardCharsets.UTF_8)) {
            boolean firstLine = true;
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (firstLine && !line.isEmpty() && line.charAt(0) == BYTE_ORDER_MARK) {
                    line = line.substring(1); // file salvato con BOM (es. Blocco note di Windows)
                }
                firstLine = false;
                if (line.isBlank()) {
                    continue;
                }
                try {
                    personas.add(PersonaFormat.parse(line));
                } catch (IllegalArgumentException malformedLine) {
                    ignoredLineCount++;
                }
            }
            // Scanner "inghiotte" gli errori di I/O e di codifica: vanno controllati esplicitamente,
            // altrimenti un file non UTF-8 verrebbe caricato solo in parte senza avvisare.
            if (scanner.ioException() != null) {
                throw new PersistenceException(
                        "Impossibile leggere " + file.getName() + " (il file deve essere in UTF-8).",
                        scanner.ioException());
            }
        } catch (IOException e) {
            throw new PersistenceException("Impossibile aprire " + file.getName() + ".", e);
        }
        return personas;
    }

    @Override
    public void saveAll(List<Persona> personas) {
        File directory = file.getAbsoluteFile().getParentFile();
        File temporary = new File(directory, file.getName() + ".tmp");
        try {
            write(personas, temporary);
            replaceAtomically(temporary, file);
        } finally {
            // Dopo una sostituzione riuscita il temporaneo non esiste più; dopo un errore va tolto.
            temporary.delete();
        }
    }

    /** Scrive su un file a parte: se qualcosa va storto, informazioni.txt resta com'era. */
    private static void write(List<Persona> personas, File target) {
        try (PrintStream out = new PrintStream(target, StandardCharsets.UTF_8)) {
            for (Persona p : personas) {
                out.println(PersonaFormat.format(p));
            }
            // PrintStream non lancia IOException: l'errore si scopre solo con checkError().
            if (out.checkError()) {
                throw new PersistenceException("Errore durante la scrittura di " + target.getName() + ".");
            }
        } catch (IOException e) {
            throw new PersistenceException("Impossibile scrivere nella cartella " + target.getParent() + ".", e);
        }
    }

    private static void replaceAtomically(File source, File destination) {
        try {
            try {
                Files.move(source.toPath(), destination.toPath(),
                        StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(source.toPath(), destination.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new PersistenceException("Impossibile aggiornare " + destination.getName() + ".", e);
        }
    }
}
