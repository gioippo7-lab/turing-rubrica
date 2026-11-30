package org.turing.addressbook.persistence.jdbc;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.turing.addressbook.persistence.PersistenceException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DatabaseConfigTest {

    @TempDir
    Path directory;

    private static Properties complete() {
        Properties p = new Properties();
        p.setProperty("username", "root");
        p.setProperty("password", "segreta");
        p.setProperty("ip-server-mysql", "localhost");
        p.setProperty("porta", "3307");
        p.setProperty("database", "rubrica_prova");
        return p;
    }

    @Test
    void readsTheKeysOfTheAssignment() {
        assertEquals(new DatabaseConfig("localhost", 3307, "rubrica_prova", "root", "segreta"),
                DatabaseConfig.from(complete()));
    }

    @Test
    void portAndDatabaseHaveDefaults() {
        Properties p = complete();
        p.remove("porta");
        p.setProperty("database", "  ");

        DatabaseConfig config = DatabaseConfig.from(p);

        assertEquals(3306, config.port());
        assertEquals("turing_rubrica", config.database());
    }

    @Test
    void passwordMayBeMissingOrEmpty() {
        Properties p = complete();
        p.remove("password");

        assertEquals("", DatabaseConfig.from(p).password());
    }

    @Test
    void valuesAreTrimmedButPasswordIsNot() {
        Properties p = complete();
        p.setProperty("ip-server-mysql", " 127.0.0.1 ");
        p.setProperty("username", " root ");
        p.setProperty("password", " spazi ");

        DatabaseConfig config = DatabaseConfig.from(p);

        assertEquals("127.0.0.1", config.host());
        assertEquals("root", config.username());
        assertEquals(" spazi ", config.password());
    }

    @ParameterizedTest
    @ValueSource(strings = {"username", "ip-server-mysql"})
    void requiredKeysMustBePresent(String key) {
        Properties p = complete();
        p.setProperty(key, " ");

        PersistenceException e = assertThrows(PersistenceException.class, () -> DatabaseConfig.from(p));
        assertTrue(e.getMessage().contains("'" + key + "'"), e.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "0", "65536", "-1"})
    void invalidPortIsRejected(String port) {
        Properties p = complete();
        p.setProperty("porta", port);

        PersistenceException e = assertThrows(PersistenceException.class, () -> DatabaseConfig.from(p));
        assertTrue(e.getMessage().contains("porta"), e.getMessage());
    }

    @Test
    void jdbcUrlPointsToTheDatabaseWithATimeout() {
        assertEquals("jdbc:mysql://localhost:3307/rubrica_prova?connectTimeout=5000",
                DatabaseConfig.from(complete()).jdbcUrl());
    }

    @Test
    void passwordNeverAppearsInTextMeantForUsersOrLogs() {
        DatabaseConfig config = DatabaseConfig.from(complete());

        assertEquals("root@localhost:3307/rubrica_prova", config.describe());
        assertFalse(config.toString().contains("segreta"), config.toString());
    }

    @Test
    void readsAPropertiesFileInUtf8WithEscapedBackslash() throws IOException {
        Path file = directory.resolve(DatabaseConfig.FILE_NAME);
        Files.writeString(file, """
                # commento
                username=root
                password=pàss\\\\word
                ip-server-mysql=localhost
                porta=3306
                """, StandardCharsets.UTF_8);

        DatabaseConfig config = DatabaseConfig.read(file);

        assertEquals("pàss\\word", config.password());
        assertEquals("turing_rubrica", config.database());
    }

    @Test
    void missingFileSaysWhereItShouldBe() {
        Path file = directory.resolve(DatabaseConfig.FILE_NAME);

        PersistenceException e = assertThrows(PersistenceException.class, () -> DatabaseConfig.read(file));
        assertTrue(e.getMessage().contains(DatabaseConfig.FILE_NAME), e.getMessage());
        assertTrue(e.getMessage().contains("Rubrica.jar"), e.getMessage());
    }

    @Test
    void distributedTemplateIsValidAndPointsToTuringRubrica() {
        DatabaseConfig config = DatabaseConfig.read(Path.of("src", "dist", DatabaseConfig.FILE_NAME));

        assertEquals(new DatabaseConfig("localhost", 3306, "turing_rubrica", "root", "root"), config);
    }
}
