package org.turing.addressbook.testing;

import org.turing.addressbook.persistence.jdbc.IConnectionFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Locale;
import java.util.UUID;

/**
 * Un database H2 in memoria, in modalità compatibile con MySQL, creato eseguendo il vero
 * {@code src/dist/schema_database.sql}: così i test verificano anche lo schema distribuito con l'applicazione.
 * Ogni istanza è un database nuovo e indipendente.
 */
public final class H2Database implements IConnectionFactory {

    public static final Path SCHEMA_FILE = Path.of("src", "dist", "schema_database.sql");

    private final String url;

    private H2Database(String url) {
        this.url = url;
    }

    /** Un database vuoto, senza tabelle. */
    public static H2Database empty() {
        // DB_CLOSE_DELAY=-1: il database resta in memoria anche tra una connessione e l'altra.
        return new H2Database("jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL;DB_CLOSE_DELAY=-1");
    }

    /** Un database con le tabelle e l'utente iniziale di {@code schema_database.sql}. */
    public static H2Database withSchema() throws IOException, SQLException {
        H2Database database = empty();
        database.execute(Files.readString(SCHEMA_FILE, StandardCharsets.UTF_8));
        return database;
    }

    @Override
    public Connection open() throws SQLException {
        return DriverManager.getConnection(url);
    }

    /**
     * Esegue uno script SQL, istruzione per istruzione. Salta i commenti e le istruzioni sul database
     * ({@code CREATE DATABASE}, {@code USE}), che in H2 non servono: il database è già quello in memoria.
     */
    public void execute(String script) throws SQLException {
        StringBuilder withoutComments = new StringBuilder();
        for (String line : script.split("\\R")) {
            if (!line.strip().startsWith("--")) {
                withoutComments.append(line).append('\n');
            }
        }
        try (Connection connection = open(); Statement statement = connection.createStatement()) {
            for (String sql : withoutComments.toString().split(";")) {
                String normalized = sql.strip().toUpperCase(Locale.ROOT);
                if (normalized.isEmpty() || normalized.startsWith("CREATE DATABASE") || normalized.startsWith("USE ")) {
                    continue;
                }
                statement.execute(sql);
            }
        }
    }
}
