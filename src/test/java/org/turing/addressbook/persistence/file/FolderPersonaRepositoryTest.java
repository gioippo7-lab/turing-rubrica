package org.turing.addressbook.persistence.file;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.turing.addressbook.model.persona.Persona;
import org.turing.addressbook.persistence.IPersonaRepository;
import org.turing.addressbook.persistence.PersistenceException;
import org.turing.addressbook.service.persona.IPersonaService;
import org.turing.addressbook.service.persona.PersonaService;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FolderPersonaRepositoryTest {

    private static final Persona STEVE = new Persona("Steve", "Jobs", "via Cupertino 13", "0612344", 56);
    private static final Persona BILL = new Persona("Bill", "Gates", "via Redmond 10", "06688989", 60);
    private static final Persona BABBAGE = new Persona("Charles", "Babbage", "via del Mare 22", "0634233", 59);

    @TempDir
    Path parent;

    private Path folder;
    private FolderPersonaRepository repository;

    @BeforeEach
    void setUp() {
        folder = parent.resolve("informazioni");
        repository = new FolderPersonaRepository(folder.toFile());
    }

    private List<String> filesInFolder() throws IOException {
        try (Stream<Path> files = Files.list(folder)) {
            return files.map(p -> p.getFileName().toString()).sorted().toList();
        }
    }

    private String content(String fileName) throws IOException {
        return Files.readString(folder.resolve(fileName), StandardCharsets.UTF_8);
    }

    private void write(String fileName, String content) throws IOException {
        Files.createDirectories(folder);
        Files.writeString(folder.resolve(fileName), content, StandardCharsets.UTF_8);
    }

    // --- caricamento -------------------------------------------------------------------------

    @Test
    void missingFolderGivesEmptyListWithoutCreatingIt() {
        assertTrue(repository.loadAll().isEmpty());
        assertEquals(0, repository.getIgnoredEntryCount());
        assertFalse(Files.exists(folder));
    }

    @Test
    void emptyFolderGivesEmptyList() throws IOException {
        Files.createDirectories(folder);

        assertTrue(repository.loadAll().isEmpty());
    }

    @Test
    void loadsOnePersonaPerFile() throws IOException {
        write("Persona1.txt", "Steve;Jobs;via Cupertino 13;0612344;56\n");
        write("Persona2.txt", "Bill;Gates;via Redmond 10;06688989;60\n");
        write("Persona3.txt", "Charles;Babbage;via del Mare 22;0634233;59\n");

        assertEquals(List.of(STEVE, BILL, BABBAGE), repository.loadAll());
    }

    @Test
    void ordersFilesByNumberNotAlphabetically() throws IOException {
        // In ordine alfabetico Persona10 verrebbe prima di Persona2.
        List<Persona> expected = new ArrayList<>();
        for (int i = 1; i <= 11; i++) {
            Persona p = new Persona("Nome" + i, "Cognome", "", "", i);
            expected.add(p);
            write("Persona" + i + ".txt", PersonaFormat.format(p) + "\n");
        }

        assertEquals(expected, repository.loadAll());
    }

    @Test
    void gapsInNumberingKeepTheOrder() throws IOException {
        write("Persona1.txt", "Steve;Jobs;via Cupertino 13;0612344;56\n");
        write("Persona5.txt", "Charles;Babbage;via del Mare 22;0634233;59\n");

        assertEquals(List.of(STEVE, BABBAGE), repository.loadAll());
    }

    @Test
    void otherFilesInTheFolderAreIgnoredAndNotCounted() throws IOException {
        write("Persona1.txt", "Steve;Jobs;via Cupertino 13;0612344;56\n");
        write("note.txt", "appunti");
        write("Persona.txt", "Bill;Gates;via Redmond 10;06688989;60\n");
        write("Persona01.txt", "Bill;Gates;via Redmond 10;06688989;60\n");
        write("Persona2.txt.tmp", "Bill;Gates;via Redmond 10;06688989;60\n");
        write("Persona3.bak", "Bill;Gates;via Redmond 10;06688989;60\n");
        Files.createDirectory(folder.resolve("Persona4.txt")); // una cartella, non un file

        assertEquals(List.of(STEVE), repository.loadAll());
        assertEquals(0, repository.getIgnoredEntryCount());
    }

    @Test
    void skipsByteOrderMarkAndBlankLines() throws IOException {
        write("Persona1.txt", "﻿Steve;Jobs;via Cupertino 13;0612344;56\r\n\r\n");
        write("Persona2.txt", "\n  \nBill;Gates;via Redmond 10;06688989;60");

        assertEquals(List.of(STEVE, BILL), repository.loadAll());
        assertEquals(0, repository.getIgnoredEntryCount());
    }

    @Test
    void skipsAndCountsMalformedFiles() throws IOException {
        write("Persona1.txt", "Steve;Jobs;via Cupertino 13;0612344;56\n");
        write("Persona2.txt", "riga sbagliata\n");
        write("Persona3.txt", "Mario;Rossi;;;trenta\n");
        write("Persona4.txt", "");
        write("Persona5.txt", "Bill;Gates;via Redmond 10;06688989;60\nCharles;Babbage;via del Mare 22;0634233;59\n");
        write("Persona6.txt", "Bill;Gates;via Redmond 10;06688989;60\n");

        assertEquals(List.of(STEVE, BILL), repository.loadAll());
        assertEquals(4, repository.getIgnoredEntryCount());
    }

    @Test
    void ignoredEntryCountIsResetOnEveryLoad() throws IOException {
        write("Persona1.txt", "riga sbagliata\n");
        repository.loadAll();
        assertEquals(1, repository.getIgnoredEntryCount());

        write("Persona1.txt", "Steve;Jobs;via Cupertino 13;0612344;56\n");
        repository.loadAll();
        assertEquals(0, repository.getIgnoredEntryCount());
    }

    @Test
    void loadWarningSaysHowManyFilesWereIgnored() throws IOException {
        write("Persona1.txt", "Steve;Jobs;via Cupertino 13;0612344;56\n");
        repository.loadAll();
        assertEquals(Optional.empty(), repository.getLoadWarning());

        write("Persona2.txt", "riga sbagliata\n");
        repository.loadAll();
        assertEquals(Optional.of("1 file non valido nella cartella informazioni è stato ignorato."),
                repository.getLoadWarning());

        write("Persona3.txt", "");
        write("Persona4.txt", "Mario;Rossi;;;trenta\n");
        repository.loadAll();
        assertEquals(Optional.of("3 file non validi nella cartella informazioni sono stati ignorati."),
                repository.getLoadWarning());
    }

    @Test
    void describesTheFolder() {
        assertEquals("Cartella: " + folder.toAbsolutePath(), repository.describeLocation());
    }

    @Test
    void nonUtf8FileIsAnErrorNamingTheFile() throws IOException {
        Files.createDirectories(folder);
        write("Persona1.txt", "Steve;Jobs;via Cupertino 13;0612344;56\n");
        Files.write(folder.resolve("Persona2.txt"), "Niccolò;Rossi;;;30\n".getBytes(StandardCharsets.ISO_8859_1));

        PersistenceException e = assertThrows(PersistenceException.class, () -> repository.loadAll());
        assertTrue(e.getMessage().contains("Persona2.txt"), e.getMessage());
        assertTrue(e.getMessage().contains("UTF-8"), e.getMessage());
    }

    @Test
    void folderPathThatIsAFileIsAnError() throws IOException {
        Files.writeString(folder, "non sono una cartella");

        assertThrows(PersistenceException.class, () -> repository.loadAll());
        assertThrows(PersistenceException.class, () -> repository.saveAll(List.of(STEVE)));
    }

    // --- salvataggio -------------------------------------------------------------------------

    @Test
    void saveCreatesTheFolderAndOneFilePerPersona() throws IOException {
        repository.saveAll(List.of(STEVE, BILL, BABBAGE));

        assertEquals(List.of("Persona1.txt", "Persona2.txt", "Persona3.txt"), filesInFolder());
        assertEquals(List.of("Steve;Jobs;via Cupertino 13;0612344;56"),
                Files.readAllLines(folder.resolve("Persona1.txt"), StandardCharsets.UTF_8));
        assertEquals(List.of("Bill;Gates;via Redmond 10;06688989;60"),
                Files.readAllLines(folder.resolve("Persona2.txt"), StandardCharsets.UTF_8));
        assertEquals(List.of("Charles;Babbage;via del Mare 22;0634233;59"),
                Files.readAllLines(folder.resolve("Persona3.txt"), StandardCharsets.UTF_8));
    }

    @Test
    void saveCreatesMissingParentFolders() {
        FolderPersonaRepository nested = new FolderPersonaRepository(parent.resolve("a/b/informazioni").toFile());
        nested.saveAll(List.of(STEVE));

        assertEquals(List.of(STEVE), nested.loadAll());
    }

    @Test
    void homonymsGetSeparateFiles() throws IOException {
        Persona rossi = new Persona("Mario", "Rossi", "via Roma 1", "111", 30);
        Persona otherRossi = new Persona("Mario", "Rossi", "via Milano 2", "222", 45);
        Persona identicalRossi = new Persona("Mario", "Rossi", "via Roma 1", "111", 30);

        repository.saveAll(List.of(rossi, otherRossi, identicalRossi));

        assertEquals(List.of("Persona1.txt", "Persona2.txt", "Persona3.txt"), filesInFolder());
        assertEquals(List.of(rossi, otherRossi, identicalRossi), repository.loadAll());
    }

    @Test
    void savesInUtf8() throws IOException {
        Persona accented = new Persona("Niccolò", "Forlì", "via Città 1", "", 40);
        repository.saveAll(List.of(accented));

        assertEquals(List.of("Niccolò;Forlì;via Città 1;;40"),
                Files.readAllLines(folder.resolve("Persona1.txt"), StandardCharsets.UTF_8));
        assertEquals(List.of(accented), repository.loadAll());
    }

    @Test
    void deletingAPersonaRemovesTheOrphanFile() throws IOException {
        repository.saveAll(List.of(STEVE, BILL, BABBAGE));
        repository.saveAll(List.of(STEVE, BABBAGE)); // eliminata quella di mezzo

        assertEquals(List.of("Persona1.txt", "Persona2.txt"), filesInFolder());
        assertEquals("Charles;Babbage;via del Mare 22;0634233;59" + System.lineSeparator(), content("Persona2.txt"));
        assertEquals(List.of(STEVE, BABBAGE), repository.loadAll());
    }

    @Test
    void savingRenumbersFilesLeftWithGaps() throws IOException {
        write("Persona1.txt", "Steve;Jobs;via Cupertino 13;0612344;56\n");
        write("Persona5.txt", "Charles;Babbage;via del Mare 22;0634233;59\n");

        repository.saveAll(repository.loadAll());

        assertEquals(List.of("Persona1.txt", "Persona2.txt"), filesInFolder());
        assertEquals(List.of(STEVE, BABBAGE), repository.loadAll());
    }

    @Test
    void savingEmptyListRemovesAllPersonaFilesButKeepsOtherFiles() throws IOException {
        repository.saveAll(List.of(STEVE, BILL));
        write("note.txt", "appunti");

        repository.saveAll(List.of());

        assertEquals(List.of("note.txt"), filesInFolder());
        assertTrue(repository.loadAll().isEmpty());
    }

    @Test
    void savingMoreThanNinePersonasUsesTwoDigitNumbers() throws IOException {
        List<Persona> personas = new ArrayList<>();
        for (int i = 1; i <= 11; i++) {
            personas.add(new Persona("Nome" + i, "Cognome", "", "", i));
        }

        repository.saveAll(personas);

        assertTrue(filesInFolder().containsAll(List.of("Persona10.txt", "Persona11.txt")));
        assertEquals(personas, repository.loadAll());
    }

    @Test
    void noTemporaryFileIsLeftAfterSaving() throws IOException {
        repository.saveAll(List.of(STEVE));
        repository.saveAll(List.of(STEVE, BILL));

        assertEquals(List.of("Persona1.txt", "Persona2.txt"), filesInFolder());
    }

    @Test
    void failedWriteLeavesNoTemporaryFile() throws IOException {
        Files.createDirectories(folder.resolve("Persona1.txt"));
        Files.writeString(folder.resolve("Persona1.txt/blocca.txt"), "x"); // cartella non vuota: non sostituibile

        assertThrows(PersistenceException.class, () -> repository.saveAll(List.of(STEVE)));
        assertEquals(List.of("Persona1.txt"), filesInFolder());
    }

    // --- casi di test della traccia, con il service vero ------------------------------------

    @Test
    void assignmentCase4_dataSurvivesClosingAndReopening() throws IOException {
        IPersonaService first = new PersonaService(new FolderPersonaRepository(folder.toFile()));
        first.load();
        first.add(STEVE);
        first.add(BILL);
        first.add(BABBAGE);
        first.delete(1);

        IPersonaService reopened = new PersonaService(new FolderPersonaRepository(folder.toFile()));
        reopened.load();
        assertEquals(List.of(STEVE, BABBAGE), reopened.getAll());

        Persona changed = BABBAGE.withTelefono("999");
        reopened.update(1, changed);

        IPersonaService third = new PersonaService(new FolderPersonaRepository(folder.toFile()));
        third.load();
        assertEquals(List.of(STEVE, changed), third.getAll());
        assertEquals(List.of("Persona1.txt", "Persona2.txt"), filesInFolder());
    }

    // --- costruzione -------------------------------------------------------------------------

    @Test
    void folderIsRequired() {
        assertThrows(NullPointerException.class, () -> new FolderPersonaRepository((File) null));
    }

    @Test
    void isAPersonaRepository() {
        IPersonaRepository contract = repository;
        contract.saveAll(List.of(STEVE));
        assertEquals(List.of(STEVE), contract.loadAll());
    }
}
