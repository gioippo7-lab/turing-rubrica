package org.turing.addressbook;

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
    void dataFileAndFolderAreInTheApplicationDirectory() {
        String previous = System.getProperty(AppPaths.DIRECTORY_PROPERTY);
        System.setProperty(AppPaths.DIRECTORY_PROPERTY, directory.toString());
        try {
            assertEquals(directory, AppPaths.applicationDirectory());
            assertEquals(directory.resolve("informazioni.txt"), AppPaths.dataFile());
            assertEquals(directory.resolve("informazioni"), AppPaths.dataFolder());
            assertEquals(directory.resolve("utenti.txt"), AppPaths.usersFile());
        } finally {
            if (previous == null) {
                System.clearProperty(AppPaths.DIRECTORY_PROPERTY);
            } else {
                System.setProperty(AppPaths.DIRECTORY_PROPERTY, previous);
            }
        }
    }
}
