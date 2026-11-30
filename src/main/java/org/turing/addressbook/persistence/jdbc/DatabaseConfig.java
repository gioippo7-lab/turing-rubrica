package org.turing.addressbook.persistence.jdbc;

import lombok.NonNull;
import org.turing.addressbook.persistence.PersistenceException;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Estensione 5: i parametri di connessione a MySQL, letti da {@code credenziali_database.properties}
 * (fuori dal jar, così si cambiano senza ricompilare). Le chiavi sono quelle della traccia,
 * più {@code database} facoltativa:
 * <pre>
 * username=root
 * password=root
 * ip-server-mysql=localhost
 * porta=3306
 * database=turing_rubrica
 * </pre>
 *
 * @param host     indirizzo del server MySQL
 * @param port     porta del server
 * @param database nome dello schema creato da {@code schema_database.sql}
 * @param username utente MySQL
 * @param password password MySQL (mai mostrata: vedi {@link #toString()})
 */
public record DatabaseConfig(@NonNull String host, int port, @NonNull String database,
                             @NonNull String username, @NonNull String password) implements IConnectionFactory {

    public static final String FILE_NAME = "credenziali_database.properties";
    public static final String DEFAULT_DATABASE = "turing_rubrica";

    static final String USERNAME_KEY = "username";
    static final String PASSWORD_KEY = "password";
    static final String HOST_KEY = "ip-server-mysql";
    static final String PORT_KEY = "porta";
    static final String DATABASE_KEY = "database";

    /** Massimo tempo di attesa per collegarsi: con il server spento l'errore arriva presto. */
    static final int CONNECT_TIMEOUT_MILLIS = 5_000;

    /**
     * @throws PersistenceException se il file manca, non si legge o ha valori non validi
     */
    public static DatabaseConfig read(@NonNull Path file) {
        if (!Files.isRegularFile(file)) {
            throw new PersistenceException("Manca il file " + file.getFileName()
                    + ": deve trovarsi nella stessa cartella di Rubrica.jar (" + file.toAbsolutePath() + ").");
        }
        Properties properties = new Properties();
        try (Reader in = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            properties.load(in);
        } catch (IOException e) {
            throw new PersistenceException("Impossibile leggere " + file.getFileName() + ".", e);
        }
        return from(properties);
    }

    /** @throws PersistenceException se manca una proprietà obbligatoria o la porta non è valida */
    static DatabaseConfig from(Properties properties) {
        String portValue = properties.getProperty(PORT_KEY, "3306").trim();
        int port;
        try {
            port = Integer.parseInt(portValue);
        } catch (NumberFormatException e) {
            throw new PersistenceException(invalidPort(portValue), e);
        }
        if (port < 1 || port > 65_535) {
            throw new PersistenceException(invalidPort(portValue));
        }
        String database = properties.getProperty(DATABASE_KEY, "").trim();
        return new DatabaseConfig(
                required(properties, HOST_KEY),
                port,
                database.isEmpty() ? DEFAULT_DATABASE : database,
                required(properties, USERNAME_KEY),
                properties.getProperty(PASSWORD_KEY, "")); // la password non si accorcia: gli spazi contano
    }

    public String jdbcUrl() {
        return "jdbc:mysql://" + host + ":" + port + "/" + database + "?connectTimeout=" + CONNECT_TIMEOUT_MILLIS;
    }

    @Override
    public Connection open() throws SQLException {
        return DriverManager.getConnection(jdbcUrl(), username, password);
    }

    /** Dove ci si collega, da mostrare all'utente: senza password. */
    @Override
    public String describe() {
        return username + "@" + host + ":" + port + "/" + database;
    }

    /** Senza password: non deve finire nei log né nei messaggi di errore. */
    @Override
    public String toString() {
        return "DatabaseConfig(" + describe() + ")";
    }

    private static String required(Properties properties, String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new PersistenceException("Manca la proprietà '" + key + "' in " + FILE_NAME + ".");
        }
        return value.trim();
    }

    private static String invalidPort(String value) {
        return "La proprietà '" + PORT_KEY + "' in " + FILE_NAME
                + " deve essere un numero tra 1 e 65535 (trovato: " + value + ").";
    }
}
