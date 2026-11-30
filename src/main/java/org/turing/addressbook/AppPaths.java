package org.turing.addressbook;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.turing.addressbook.persistence.jdbc.DatabaseConfig;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Dove stanno i file dell'applicazione: accanto a {@code Rubrica.jar}, anche con il doppio
 * click (che, soprattutto su macOS, può partire da una cartella di lavoro diversa).
 * Quando si avvia dall'IDE si usa la cartella di lavoro. Per forzare una cartella:
 * {@code java -Drubrica.dir=C:\prova -jar Rubrica.jar}.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AppPaths {

    public static final String DIRECTORY_PROPERTY = "rubrica.dir";
    public static final String DATA_FILE_NAME = "informazioni.txt";
    public static final String DATA_FOLDER_NAME = "informazioni";
    public static final String USERS_FILE_NAME = "utenti.txt";
    public static final String DATABASE_CREDENTIALS_FILE_NAME = DatabaseConfig.FILE_NAME;

    public static Path applicationDirectory() {
        return resolveApplicationDirectory(System.getProperty(DIRECTORY_PROPERTY), codeLocation(),
                Path.of(System.getProperty("user.dir")));
    }

    /** File unico della traccia base (usato da {@code FilePersonaRepository}). */
    public static Path dataFile() {
        return applicationDirectory().resolve(DATA_FILE_NAME);
    }

    /** Cartella con un file per persona dell'estensione 1 (usata da {@code FolderPersonaRepository}). */
    public static Path dataFolder() {
        return applicationDirectory().resolve(DATA_FOLDER_NAME);
    }

    /** Utenti che possono accedere, dell'estensione 2 (usato da {@code FileUtenteRepository}). */
    public static Path usersFile() {
        return applicationDirectory().resolve(USERS_FILE_NAME);
    }

    /** Credenziali di MySQL, dell'estensione 5 (lette da {@code DatabaseConfig}). */
    public static Path databaseCredentialsFile() {
        return applicationDirectory().resolve(DATABASE_CREDENTIALS_FILE_NAME);
    }

    /**
     * Regola di scelta, separata per poterla verificare nei test.
     *
     * @param forced           cartella indicata con {@code -Drubrica.dir} (può essere null o vuota)
     * @param codeLocation     il jar o la cartella da cui sono state caricate le classi (può essere null)
     * @param workingDirectory cartella di lavoro, usata come ripiego
     */
    static Path resolveApplicationDirectory(String forced, Path codeLocation, Path workingDirectory) {
        if (forced != null && !forced.isBlank()) {
            return Path.of(forced.trim());
        }
        if (codeLocation != null && Files.isRegularFile(codeLocation)) {
            return codeLocation.toAbsolutePath().getParent(); // avviato da Rubrica.jar
        }
        return workingDirectory; // avviato dall'IDE o da Maven (classi in target/classes)
    }

    private static Path codeLocation() {
        try {
            return Path.of(App.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        } catch (Exception e) { // SecurityException, URISyntaxException, NullPointerException...
            return null;
        }
    }
}
