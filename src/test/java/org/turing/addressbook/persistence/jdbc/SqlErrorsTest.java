package org.turing.addressbook.persistence.jdbc;

import org.junit.jupiter.api.Test;
import org.turing.addressbook.persistence.PersistenceException;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqlErrorsTest {

    @Test
    void connectionProblemsPointToServerAndAddress() {
        assertTrue(SqlErrors.hint(new SQLException("Communications link failure", "08S01"))
                .startsWith("Impossibile collegarsi a MySQL"));
    }

    @Test
    void accessDeniedPointsToCredentials() {
        assertTrue(SqlErrors.hint(new SQLException("Access denied", "28000", 1045)).startsWith("Accesso negato"));
        assertTrue(SqlErrors.hint(new SQLException("Access denied", null, 1045)).startsWith("Accesso negato"));
    }

    @Test
    void missingDatabaseOrTablePointsToTheSchemaScript() {
        assertTrue(SqlErrors.hint(new SQLException("Unknown database", "42000", 1049)).contains("schema_database.sql"));
        assertTrue(SqlErrors.hint(new SQLException("Table doesn't exist", "42S02", 1146)).contains("schema_database.sql"));
    }

    @Test
    void otherErrorsGetAGenericHint() {
        assertEquals("Errore del database.", SqlErrors.hint(new SQLException("boh", "HY000", 1)));
        assertEquals("Errore del database.", SqlErrors.hint(new SQLException("boh")));
    }

    @Test
    void exceptionKeepsActionHintDetailAndCause() {
        SQLException cause = new SQLException("Access denied for user 'root'", "28000", 1045);

        PersistenceException e = SqlErrors.toPersistenceException("Lettura non riuscita.", cause);

        assertTrue(e.getMessage().startsWith("Lettura non riuscita.\nAccesso negato"), e.getMessage());
        assertTrue(e.getMessage().endsWith("Dettaglio: Access denied for user 'root'"), e.getMessage());
        assertSame(cause, e.getCause());
    }
}
