package org.turing.addressbook.bootstrap;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.turing.addressbook.persistence.PersistenceException;
import org.turing.addressbook.persistence.file.FileUtenteRepository;
import org.turing.addressbook.persistence.file.FolderPersonaRepository;
import org.turing.addressbook.persistence.jdbc.DatabaseConfig;
import org.turing.addressbook.persistence.jdbc.JdbcPersonaRepository;
import org.turing.addressbook.persistence.jdbc.JdbcUtenteRepository;
import org.turing.addressbook.ui.startup.StorageType;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StorageTest {

    @TempDir
    Path directory;

    @Test
    void folderStorageUsesTheFilesNextToTheJar() {
        Storage storage = Storage.of(StorageType.FOLDER, new AppPaths(directory));

        assertInstanceOf(FileUtenteRepository.class, storage.users());
        assertInstanceOf(FolderPersonaRepository.class, storage.personas());
        assertEquals("File: " + directory.resolve("utenti.txt").toAbsolutePath(), storage.users().describeLocation());
        assertEquals("Cartella: " + directory.resolve("informazioni").toAbsolutePath(),
                storage.personas().describeLocation());
    }

    @Test
    void databaseStorageReadsTheCredentialsNextToTheJar() throws IOException {
        Files.copy(Path.of("src", "dist", DatabaseConfig.FILE_NAME), directory.resolve(DatabaseConfig.FILE_NAME));

        Storage storage = Storage.of(StorageType.DATABASE, new AppPaths(directory));

        assertInstanceOf(JdbcUtenteRepository.class, storage.users());
        assertInstanceOf(JdbcPersonaRepository.class, storage.personas());
        assertEquals("Database: root@localhost:3306/turing_rubrica", storage.users().describeLocation());
        assertEquals("Database: root@localhost:3306/turing_rubrica", storage.personas().describeLocation());
    }

    @Test
    void databaseStorageWithoutCredentialsFails() {
        AppPaths paths = new AppPaths(directory);

        assertThrows(PersistenceException.class, () -> Storage.of(StorageType.DATABASE, paths));
    }
}
