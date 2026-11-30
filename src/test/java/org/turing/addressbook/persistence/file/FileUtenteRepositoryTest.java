package org.turing.addressbook.persistence.file;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.turing.addressbook.model.auth.Utente;
import org.turing.addressbook.persistence.IUtenteRepository;
import org.turing.addressbook.persistence.PersistenceException;
import org.turing.addressbook.service.auth.PasswordHasher;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileUtenteRepositoryTest {

    private static final Utente ADMIN = new Utente("admin", "$2b$04$holnVNZ.mmYU19VquoTDaOitiUU3DL4U1Jx3uwJabuH10lrNa.97q");
    private static final Utente MARIO = new Utente("mario", "$2b$04$TXRuRlzBmpK42OJIZ7enZ.JHWOgUdg7MSo5EwVaE06Vh8Dfsp6BBi");

    @TempDir
    Path directory;

    private Path usersFile;
    private FileUtenteRepository repository;

    @BeforeEach
    void setUp() {
        usersFile = directory.resolve("utenti.txt");
        repository = new FileUtenteRepository(usersFile.toFile());
    }

    @Test
    void describesTheFile() {
        assertEquals("File: " + usersFile.toAbsolutePath(), repository.describeLocation());
    }

    @Test
    void missingFileIsAnErrorAndIsNotCreated() {
        PersistenceException e = assertThrows(PersistenceException.class, repository::loadAll);

        assertEquals("Manca il file utenti.txt: deve trovarsi nella stessa cartella di Rubrica.jar.", e.getMessage());
        assertFalse(Files.exists(usersFile));
    }

    @Test
    void distributedFileContainsOnlyAdminWithPasswordAdmin() {
        List<Utente> utenti = new FileUtenteRepository(Path.of("src", "dist", "utenti.txt").toFile()).loadAll();

        assertEquals(1, utenti.size());
        assertEquals("admin", utenti.get(0).username());
        assertTrue(new PasswordHasher().verify("admin".toCharArray(), utenti.get(0).passwordHash()));
    }

    @Test
    void savesOneLinePerUserAsUsernameSemicolonHash() throws IOException {
        repository.saveAll(List.of(ADMIN, MARIO));

        assertEquals(List.of(
                "admin;$2b$04$holnVNZ.mmYU19VquoTDaOitiUU3DL4U1Jx3uwJabuH10lrNa.97q",
                "mario;$2b$04$TXRuRlzBmpK42OJIZ7enZ.JHWOgUdg7MSo5EwVaE06Vh8Dfsp6BBi"),
                Files.readAllLines(usersFile, StandardCharsets.UTF_8));
    }

    @Test
    void loadsWhatWasSaved() {
        repository.saveAll(List.of(ADMIN, MARIO));

        assertEquals(List.of(ADMIN, MARIO), new FileUtenteRepository(usersFile.toFile()).loadAll());
    }

    @Test
    void skipsByteOrderMarkAndBlankLines() throws IOException {
        Files.writeString(usersFile, "﻿admin;$2b$04$holnVNZ.mmYU19VquoTDaOitiUU3DL4U1Jx3uwJabuH10lrNa.97q\r\n\r\n  \n", StandardCharsets.UTF_8);

        assertEquals(List.of(ADMIN), repository.loadAll());
    }

    @Test
    void malformedLineIsAnErrorNamingFileAndLine() throws IOException {
        // Niente righe ignorate in silenzio: un utenti.txt rovinato è un errore.
        Files.writeString(usersFile, "admin;$2b$04$holnVNZ.mmYU19VquoTDaOitiUU3DL4U1Jx3uwJabuH10lrNa.97q\nsolo-username\n", StandardCharsets.UTF_8);

        PersistenceException e = assertThrows(PersistenceException.class, () -> repository.loadAll());
        assertTrue(e.getMessage().contains("utenti.txt"), e.getMessage());
        assertTrue(e.getMessage().contains("2"), e.getMessage());
    }

    @Test
    void blankUsernameOrHashIsMalformed() throws IOException {
        Files.writeString(usersFile, ";$2b$04$holnVNZ.mmYU19VquoTDaOitiUU3DL4U1Jx3uwJabuH10lrNa.97q\n", StandardCharsets.UTF_8);
        assertThrows(PersistenceException.class, () -> repository.loadAll());

        Files.writeString(usersFile, "admin; \n", StandardCharsets.UTF_8);
        assertThrows(PersistenceException.class, () -> repository.loadAll());

        Files.writeString(usersFile, "admin;hash;altro\n", StandardCharsets.UTF_8);
        assertThrows(PersistenceException.class, () -> repository.loadAll());
    }

    @Test
    void nonUtf8FileIsAnError() throws IOException {
        Files.write(usersFile, "niccolò;hash\n".getBytes(StandardCharsets.ISO_8859_1));

        PersistenceException e = assertThrows(PersistenceException.class, () -> repository.loadAll());
        assertTrue(e.getMessage().contains("UTF-8"), e.getMessage());
    }

    @Test
    void usernameThatWouldBreakTheFileCannotBeSaved() {
        assertThrows(IllegalArgumentException.class,
                () -> repository.saveAll(List.of(new Utente("ma;rio", "hash"))));
        assertThrows(IllegalArgumentException.class,
                () -> repository.saveAll(List.of(new Utente("ma\nrio", "hash"))));
        assertThrows(IllegalArgumentException.class,
                () -> repository.saveAll(List.of(new Utente(" ", "hash"))));
        assertFalse(Files.exists(usersFile), "con dati non validi non si scrive nulla");
    }

    @Test
    void noTemporaryFileIsLeftAfterSaving() throws IOException {
        repository.saveAll(List.of(ADMIN));
        repository.saveAll(List.of(ADMIN, MARIO));

        try (Stream<Path> files = Files.list(directory)) {
            assertEquals(List.of("utenti.txt"), files.map(p -> p.getFileName().toString()).toList());
        }
    }

    @Test
    void fileIsRequired() {
        assertThrows(NullPointerException.class, () -> new FileUtenteRepository((File) null));
    }

    @Test
    void isAUtenteRepository() {
        IUtenteRepository contract = repository;
        contract.saveAll(List.of(ADMIN));
        assertEquals(List.of(ADMIN), contract.loadAll());
    }
}
