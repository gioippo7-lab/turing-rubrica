package org.turing.addressbook.persistence.file;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.turing.addressbook.model.persona.Persona;
import org.turing.addressbook.persistence.IPersonaRepository;

import java.io.File;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * Persistenza su un unico file di testo ({@code informazioni.txt}), una persona per riga,
 * con {@link Scanner}, {@link PrintStream} e {@link File} come richiesto dalla traccia.
 * L'applicazione usa {@link FolderPersonaRepository} (estensione 1); questa implementazione
 * resta disponibile come alternativa.
 */
@RequiredArgsConstructor
public final class FilePersonaRepository implements IPersonaRepository {

    @NonNull
    private final File file;

    /** Righe scartate perché malformate durante l'ultimo {@link #loadAll()}. */
    @Getter
    private int ignoredEntryCount;

    @Override
    public List<Persona> loadAll() {
        List<Persona> personas = new ArrayList<>();
        ignoredEntryCount = 0;
        if (!file.exists()) {
            return personas; // requisito: se il file non esiste non succede nulla
        }
        for (String line : TextFiles.readLines(file)) {
            if (line.isBlank()) {
                continue;
            }
            try {
                personas.add(PersonaFormat.parse(line));
            } catch (IllegalArgumentException malformedLine) {
                ignoredEntryCount++;
            }
        }
        return personas;
    }

    @Override
    public void saveAll(List<Persona> personas) {
        TextFiles.writeAtomically(file, personas.stream().map(PersonaFormat::format).toList());
    }

    @Override
    public String describeLocation() {
        return "File: " + file.getAbsolutePath();
    }

    @Override
    public Optional<String> getLoadWarning() {
        if (ignoredEntryCount == 0) {
            return Optional.empty();
        }
        return Optional.of(ignoredEntryCount == 1
                ? "1 riga non valida in " + file.getName() + " è stata ignorata."
                : ignoredEntryCount + " righe non valide in " + file.getName() + " sono state ignorate.");
    }
}
