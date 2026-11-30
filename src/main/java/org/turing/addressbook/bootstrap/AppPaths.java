package org.turing.addressbook.bootstrap;

import lombok.NonNull;
import org.turing.addressbook.persistence.jdbc.DatabaseConfig;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Dove stanno i file dell'applicazione: accanto a {@code Rubrica.jar}, anche con il doppio
 * click (che, soprattutto su macOS, può partire da una cartella di lavoro diversa).
 * Quando si avvia dall'IDE si usa la cartella di lavoro. Per forzare una cartella:
 * {@code java -Drubrica.dir=C:\prova -jar Rubrica.jar}.
 * <p>
 * La cartella si calcola una volta sola all'avvio ({@link #nextToJar()}); i test creano
 * direttamente {@code new AppPaths(cartellaTemporanea)} senza toccare le proprietà di sistema.
 *
 * @param directory la cartella che contiene i file dell'applicazione
 */
public record AppPaths(@NonNull Path directory) {

    private static final String DIRECTORY_PROPERTY = "rubrica.dir";
    private static final String DATA_FILE_NAME = "informazioni.txt";
    private static final String DATA_FOLDER_NAME = "informazioni";
    private static final String USERS_FILE_NAME = "utenti.txt";
    private static final String DATABASE_CREDENTIALS_FILE_NAME = DatabaseConfig.FILE_NAME;

    /** La cartella di {@code Rubrica.jar}, oppure quella forzata con {@code -Drubrica.dir}. */
    public static AppPaths nextToJar() {
        return new AppPaths(resolveApplicationDirectory(System.getProperty(DIRECTORY_PROPERTY), codeLocation(),
                Path.of(System.getProperty("user.dir"))));
    }

    /** File unico della traccia base (usato da {@code FilePersonaRepository}). */
    public Path dataFile() {
        return directory.resolve(DATA_FILE_NAME);
    }

    /** Cartella con un file per persona dell'estensione 1 (usata da {@code FolderPersonaRepository}). */
    public Path dataFolder() {
        return directory.resolve(DATA_FOLDER_NAME);
    }

    /** Utenti che possono accedere, dell'estensione 2 (usato da {@code FileUtenteRepository}). */
    public Path usersFile() {
        return directory.resolve(USERS_FILE_NAME);
    }

    /** Credenziali di MySQL, dell'estensione 5 (lette da {@code DatabaseConfig}). */
    public Path databaseCredentialsFile() {
        return directory.resolve(DATABASE_CREDENTIALS_FILE_NAME);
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
            return Path.of(AppPaths.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        } catch (Exception e) { // SecurityException, URISyntaxException, NullPointerException...
            return null;
        }
    }
}
