package org.turing.addressbook.persistence.jdbc;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.turing.addressbook.persistence.PersistenceException;

import java.sql.SQLException;

/**
 * Estensione 5: trasforma gli errori JDBC in {@link PersistenceException} con un messaggio in
 * italiano che dice all'utente cosa controllare. I casi frequenti si riconoscono dal codice
 * SQLSTATE standard o dal codice di errore di MySQL.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class SqlErrors {

    private static final int MYSQL_ACCESS_DENIED = 1045;
    private static final int MYSQL_UNKNOWN_DATABASE = 1049;
    private static final int MYSQL_UNKNOWN_TABLE = 1146;

    /**
     * @param action cosa si stava facendo, es. "Lettura delle persone dal database non riuscita."
     */
    static PersistenceException toPersistenceException(String action, SQLException e) {
        return new PersistenceException(action + "\n" + hint(e) + "\n\nDettaglio: " + e.getMessage(), e);
    }

    static String hint(SQLException e) {
        String state = e.getSQLState() == null ? "" : e.getSQLState();
        if (state.startsWith("08")) {
            return "Impossibile collegarsi a MySQL: verificare che il server sia avviato e che indirizzo"
                    + " e porta in " + DatabaseConfig.FILE_NAME + " siano corretti.";
        }
        if (state.startsWith("28") || e.getErrorCode() == MYSQL_ACCESS_DENIED) {
            return "Accesso negato: controllare username e password in " + DatabaseConfig.FILE_NAME + ".";
        }
        if (e.getErrorCode() == MYSQL_UNKNOWN_DATABASE || e.getErrorCode() == MYSQL_UNKNOWN_TABLE
                || state.equals("42S02")) {
            return "Il database o le sue tabelle non esistono: eseguire prima schema_database.sql.";
        }
        return "Errore del database.";
    }
}
