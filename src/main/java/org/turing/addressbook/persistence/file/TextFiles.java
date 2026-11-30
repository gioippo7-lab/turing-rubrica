package org.turing.addressbook.persistence.file;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.turing.addressbook.persistence.PersistenceException;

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
 * Lettura e scrittura dei file di testo dei repository, con {@link Scanner}, {@link PrintStream}
 * e {@link File} come richiesto dalla traccia. Sempre in UTF-8, senza perdere dati in silenzio.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class TextFiles {

    private static final char BYTE_ORDER_MARK = '﻿';

    /**
     * Tutte le righe del file, comprese quelle vuote, senza l'eventuale BOM iniziale.
     *
     * @throws PersistenceException se il file non si può aprire o non è in UTF-8
     */
    static List<String> readLines(File file) {
        List<String> lines = new ArrayList<>();
        try (Scanner scanner = new Scanner(file, StandardCharsets.UTF_8)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (lines.isEmpty() && !line.isEmpty() && line.charAt(0) == BYTE_ORDER_MARK) {
                    line = line.substring(1); // file salvato con BOM (es. Blocco note di Windows)
                }
                lines.add(line);
            }
            // Scanner "inghiotte" gli errori di I/O e di codifica: vanno controllati esplicitamente,
            // altrimenti un file non UTF-8 verrebbe letto solo in parte senza avvisare.
            if (scanner.ioException() != null) {
                throw new PersistenceException(
                        "Impossibile leggere " + file.getName() + " (il file deve essere in UTF-8).",
                        scanner.ioException());
            }
        } catch (IOException e) {
            throw new PersistenceException("Impossibile aprire " + file.getName() + ".", e);
        }
        return lines;
    }

    /**
     * Sostituisce il contenuto del file con le righe date. Scrive prima su {@code nome.tmp} e poi
     * lo sposta al posto del file in un'unica operazione: un'interruzione non lascia un file a metà.
     *
     * @throws PersistenceException se la scrittura o la sostituzione falliscono
     */
    static void writeAtomically(File file, List<String> lines) {
        File temporary = new File(file.getAbsoluteFile().getParentFile(), file.getName() + ".tmp");
        try {
            write(lines, temporary);
            replaceAtomically(temporary, file);
        } finally {
            // Dopo una sostituzione riuscita il temporaneo non esiste più; dopo un errore va tolto.
            temporary.delete();
        }
    }

    private static void write(List<String> lines, File target) {
        try (PrintStream out = new PrintStream(target, StandardCharsets.UTF_8)) {
            for (String line : lines) {
                out.println(line);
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
