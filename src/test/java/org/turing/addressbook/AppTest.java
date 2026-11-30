package org.turing.addressbook;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.turing.addressbook.persistence.jdbc.DatabaseConfig;
import org.turing.addressbook.persistence.file.FileUtenteRepository;
import org.turing.addressbook.persistence.file.FolderPersonaRepository;
import org.turing.addressbook.persistence.jdbc.JdbcPersonaRepository;
import org.turing.addressbook.persistence.jdbc.JdbcUtenteRepository;
import org.turing.addressbook.persistence.PersistenceException;
import org.turing.addressbook.persistence.StorageType;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AppTest {

    @TempDir
    Path directory;

    @AfterEach
    void clearForcedDirectory() {
        System.clearProperty(AppPaths.DIRECTORY_PROPERTY);
    }

    @Test
    void folderStorageUsesTheFilesNextToTheJar() {
        System.setProperty(AppPaths.DIRECTORY_PROPERTY, directory.toString());

        App.Storage storage = App.createStorage(StorageType.FOLDER);

        assertInstanceOf(FileUtenteRepository.class, storage.users());
        assertInstanceOf(FolderPersonaRepository.class, storage.personas());
        assertTrue(storage.personasLocation().contains(directory.resolve("informazioni").toString()));
    }

    @Test
    void databaseStorageReadsTheCredentialsNextToTheJar() throws IOException {
        System.setProperty(AppPaths.DIRECTORY_PROPERTY, directory.toString());
        Files.copy(Path.of("src", "dist", DatabaseConfig.FILE_NAME), directory.resolve(DatabaseConfig.FILE_NAME));

        App.Storage storage = App.createStorage(StorageType.DATABASE);

        assertInstanceOf(JdbcUtenteRepository.class, storage.users());
        assertInstanceOf(JdbcPersonaRepository.class, storage.personas());
        assertEquals("Database: root@localhost:3306/turing_rubrica", storage.personasLocation());
    }

    @Test
    void databaseStorageWithoutCredentialsFails() {
        System.setProperty(AppPaths.DIRECTORY_PROPERTY, directory.toString());

        assertThrows(PersistenceException.class, () -> App.createStorage(StorageType.DATABASE));
    }

    @Test
    void ignoredFilesMessageUsesSingularAndPlural() {
        assertEquals("1 file non valido nella cartella informazioni è stato ignorato.",
                App.ignoredFilesMessage(1, "informazioni"));
        assertEquals("3 file non validi nella cartella informazioni sono stati ignorati.",
                App.ignoredFilesMessage(3, "informazioni"));
    }
}
