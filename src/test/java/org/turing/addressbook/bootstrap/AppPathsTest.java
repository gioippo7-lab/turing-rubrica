package org.turing.addressbook.bootstrap;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AppPathsTest {

    @TempDir
    Path directory;

    private final Path workingDirectory = Path.of("lavoro");

    @Test
    void forcedDirectoryWins() throws IOException {
        Path jar = Files.createFile(directory.resolve("Rubrica.jar"));

        assertEquals(Path.of("forzata"), AppPaths.resolveApplicationDirectory("forzata", jar, workingDirectory));
    }

    @Test
    void runningFromJarUsesTheJarDirectory() throws IOException {
        Path jar = Files.createFile(directory.resolve("Rubrica.jar"));

        assertEquals(directory, AppPaths.resolveApplicationDirectory(null, jar, workingDirectory));
        assertEquals(directory, AppPaths.resolveApplicationDirectory("  ", jar, workingDirectory));
    }

    @Test
    void runningFromIdeUsesTheWorkingDirectory() {
        // Dall'IDE o da Maven il codice sta in una cartella (target/classes), non in un jar.
        assertEquals(workingDirectory, AppPaths.resolveApplicationDirectory(null, directory, workingDirectory));
    }

    @Test
    void unknownCodeLocationUsesTheWorkingDirectory() {
        assertEquals(workingDirectory, AppPaths.resolveApplicationDirectory(null, null, workingDirectory));
    }

    @Test
    void filesAreInTheApplicationDirectory() {
        AppPaths paths = new AppPaths(directory);

        assertEquals(directory.resolve("informazioni.txt"), paths.dataFile());
        assertEquals(directory.resolve("informazioni"), paths.dataFolder());
        assertEquals(directory.resolve("utenti.txt"), paths.usersFile());
        assertEquals(directory.resolve("credenziali_database.properties"), paths.databaseCredentialsFile());
    }
}
