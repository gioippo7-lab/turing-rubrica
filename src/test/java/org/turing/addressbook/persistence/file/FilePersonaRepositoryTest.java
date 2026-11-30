package org.turing.addressbook.persistence.file;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.turing.addressbook.model.persona.Persona;
import org.turing.addressbook.persistence.IPersonaRepository;
import org.turing.addressbook.persistence.PersistenceException;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FilePersonaRepositoryTest {

    private static final Persona STEVE = new Persona("Steve", "Jobs", "via Cupertino 13", "0612344", 56);
    private static final Persona BILL = new Persona("Bill", "Gates", "via Redmond 10", "06688989", 60);
    private static final Persona BABBAGE = new Persona("Charles", "Babbage", "via del Mare 22", "0634233", 59);

    @TempDir
    Path directory;

    private Path dataFile;
    private FilePersonaRepository repository;

    @BeforeEach
    void setUp() {
        dataFile = directory.resolve("informazioni.txt");
        repository = new FilePersonaRepository(dataFile.toFile());
    }

    private List<String> filesInDirectory() throws IOException {
        try (Stream<Path> files = Files.list(directory)) {
            return files.map(p -> p.getFileName().toString()).sorted().toList();
        }
    }

    // --- caricamento -------------------------------------------------------------------------

    @Test
    void missingFileGivesEmptyListWithoutCreatingIt() {
        assertTrue(repository.loadAll().isEmpty());
        assertEquals(0, repository.getIgnoredEntryCount());
        assertFalse(Files.exists(dataFile));
    }

    @Test
    void loadsAssignmentExampleLines() throws IOException {
        Files.writeString(dataFile, """
                Steve;Jobs;via Cupertino 13;0612344;56
                Bill;Gates;via Redmond 10;06688989;60
                Charles;Babbage;via del Mare 22;0634233;59
                """, StandardCharsets.UTF_8);

        assertEquals(List.of(STEVE, BILL, BABBAGE), repository.loadAll());
    }

    @Test
    void readsWindowsLineEndings() throws IOException {
        Files.writeString(dataFile, "A;Uno;;;1\r\nB;Due;;;2\r\n", StandardCharsets.UTF_8);

        assertEquals(List.of(new Persona("A", "Uno", "", "", 1), new Persona("B", "Due", "", "", 2)),
                repository.loadAll());
    }

    @Test
    void lastLineWithoutLineBreakIsRead() throws IOException {
        Files.writeString(dataFile, "A;Uno;;;1\nB;Due;;;2", StandardCharsets.UTF_8);

        assertEquals(2, repository.loadAll().size());
    }

    @Test
    void skipsByteOrderMark() throws IOException {
        Files.writeString(dataFile, "\uFEFFSteve;Jobs;via Cupertino 13;0612344;56\n", StandardCharsets.UTF_8);

        assertEquals(List.of(STEVE), repository.loadAll());
        assertEquals(0, repository.getIgnoredEntryCount());
    }

    @Test
    void skipsBlankLines() throws IOException {
        Files.writeString(dataFile, "\nSteve;Jobs;via Cupertino 13;0612344;56\n   \n\nBill;Gates;via Redmond 10;06688989;60\n",
                StandardCharsets.UTF_8);

        assertEquals(List.of(STEVE, BILL), repository.loadAll());
        assertEquals(0, repository.getIgnoredEntryCount());
    }

    @Test
    void skipsAndCountsMalformedLines() throws IOException {
        Files.writeString(dataFile, """
                Steve;Jobs;via Cupertino 13;0612344;56
                riga sbagliata
                Mario;Rossi;;;trenta
                Bill;Gates;via Redmond 10;06688989;60
                """, StandardCharsets.UTF_8);

        assertEquals(List.of(STEVE, BILL), repository.loadAll());
        assertEquals(2, repository.getIgnoredEntryCount());
    }

    @Test
    void ignoredEntryCountIsResetOnEveryLoad() throws IOException {
        Files.writeString(dataFile, "riga sbagliata\n", StandardCharsets.UTF_8);
        repository.loadAll();
        assertEquals(1, repository.getIgnoredEntryCount());

        Files.writeString(dataFile, "Steve;Jobs;via Cupertino 13;0612344;56\n", StandardCharsets.UTF_8);
        repository.loadAll();
        assertEquals(0, repository.getIgnoredEntryCount());
    }

    @Test
    void loadWarningSaysHowManyLinesWereIgnored() throws IOException {
        Files.writeString(dataFile, "Steve;Jobs;via Cupertino 13;0612344;56\n", StandardCharsets.UTF_8);
        repository.loadAll();
        assertEquals(Optional.empty(), repository.getLoadWarning());

        Files.writeString(dataFile, "riga sbagliata\n", StandardCharsets.UTF_8);
        repository.loadAll();
        assertEquals(Optional.of("1 riga non valida in informazioni.txt è stata ignorata."), repository.getLoadWarning());

        Files.writeString(dataFile, "riga sbagliata\naltra riga\n", StandardCharsets.UTF_8);
        repository.loadAll();
        assertEquals(Optional.of("2 righe non valide in informazioni.txt sono state ignorate."),
                repository.getLoadWarning());
    }

    @Test
    void describesTheFile() {
        assertEquals("File: " + dataFile.toAbsolutePath(), repository.describeLocation());
    }

    @Test
    void nonUtf8FileIsAnErrorNotAPartialLoad() throws IOException {
        // "ò" in ISO-8859-1 è il byte 0xF2, non valido in UTF-8: senza il controllo Scanner si fermerebbe in silenzio.
        Files.write(dataFile, "Steve;Jobs;;;56\nNiccolò;Rossi;;;30\nBill;Gates;;;60\n".getBytes(StandardCharsets.ISO_8859_1));

        PersistenceException e = assertThrows(PersistenceException.class, () -> repository.loadAll());
        assertTrue(e.getMessage().contains("UTF-8"), e.getMessage());
    }

    @Test
    void unreadablePathIsAPersistenceException() throws IOException {
        Files.createDirectory(dataFile); // esiste, ma è una cartella

        assertThrows(PersistenceException.class, () -> repository.loadAll());
    }

    // --- salvataggio -------------------------------------------------------------------------

    @Test
    void savesOneLinePerPersonaInAssignmentFormat() throws IOException {
        repository.saveAll(List.of(STEVE, BILL, BABBAGE));

        assertEquals(List.of(
                "Steve;Jobs;via Cupertino 13;0612344;56",
                "Bill;Gates;via Redmond 10;06688989;60",
                "Charles;Babbage;via del Mare 22;0634233;59"),
                Files.readAllLines(dataFile, StandardCharsets.UTF_8));
    }

    @Test
    void savesInUtf8() throws IOException {
        Persona accented = new Persona("Niccolò", "Forlì", "via Città 1", "", 40);
        repository.saveAll(List.of(accented));

        assertEquals(List.of("Niccolò;Forlì;via Città 1;;40"), Files.readAllLines(dataFile, StandardCharsets.UTF_8));
        assertEquals(List.of(accented), repository.loadAll());
    }

    @Test
    void saveReplacesWholeContent() throws IOException {
        repository.saveAll(List.of(STEVE, BILL, BABBAGE));
        repository.saveAll(List.of(BILL));

        assertEquals(List.of("Bill;Gates;via Redmond 10;06688989;60"), Files.readAllLines(dataFile, StandardCharsets.UTF_8));
    }

    @Test
    void savingEmptyListProducesEmptyFile() throws IOException {
        repository.saveAll(List.of(STEVE));
        repository.saveAll(List.of());

        assertTrue(Files.exists(dataFile));
        assertEquals(0, Files.size(dataFile));
        assertTrue(repository.loadAll().isEmpty());
    }

    @Test
    void noTemporaryFileIsLeftAfterSaving() throws IOException {
        repository.saveAll(List.of(STEVE));
        repository.saveAll(List.of(STEVE, BILL));

        assertEquals(List.of("informazioni.txt"), filesInDirectory());
    }

    @Test
    void savingIntoMissingDirectoryIsAPersistenceException() {
        FilePersonaRepository broken = new FilePersonaRepository(directory.resolve("non-esiste/informazioni.txt").toFile());

        assertThrows(PersistenceException.class, () -> broken.saveAll(List.of(STEVE)));
    }

    @Test
    void failedReplaceLeavesNoTemporaryFile() throws IOException {
        Files.createDirectory(dataFile);
        Files.writeString(dataFile.resolve("blocca.txt"), "x"); // cartella non vuota: non si può sostituire con un file

        assertThrows(PersistenceException.class, () -> repository.saveAll(List.of(STEVE)));
        assertEquals(List.of("informazioni.txt"), filesInDirectory());
    }

    // --- casi di test della traccia ----------------------------------------------------------

    @Test
    void assignmentCase4_dataSurvivesClosingAndReopening() {
        new FilePersonaRepository(dataFile.toFile()).saveAll(List.of(STEVE, BILL, BABBAGE));

        FilePersonaRepository reopened = new FilePersonaRepository(dataFile.toFile());
        List<Persona> loaded = reopened.loadAll();
        assertEquals(List.of(STEVE, BILL, BABBAGE), loaded);

        reopened.saveAll(List.of(STEVE, BABBAGE));
        assertEquals(List.of(STEVE, BABBAGE), new FilePersonaRepository(dataFile.toFile()).loadAll());
    }

    @Test
    void assignmentCase5_fileContentMatchesPersonasInOrder() throws IOException {
        List<Persona> personas = List.of(BABBAGE, STEVE, new Persona("Mario", "Rossi", "", "", 30));
        repository.saveAll(personas);

        List<String> lines = Files.readAllLines(dataFile, StandardCharsets.UTF_8);
        assertEquals(personas.size(), lines.size());
        for (int i = 0; i < personas.size(); i++) {
            Persona p = personas.get(i);
            assertEquals(p.getNome() + ";" + p.getCognome() + ";" + p.getIndirizzo() + ";" + p.getTelefono() + ";" + p.getEta(),
                    lines.get(i));
        }
    }

    // --- costruzione -------------------------------------------------------------------------

    @Test
    void fileIsRequired() {
        assertThrows(NullPointerException.class, () -> new FilePersonaRepository((File) null));
    }

    @Test
    void isAPersonaRepository() {
        IPersonaRepository contract = repository;
        contract.saveAll(List.of(STEVE));
        assertEquals(List.of(STEVE), contract.loadAll());
    }
}
