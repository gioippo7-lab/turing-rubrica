package org.turing.addressbook.persistence.jdbc;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.sql.Connection;
import java.sql.SQLException;

/** Estensione 5: esegue più istruzioni SQL come un'unica transazione, tutto o niente. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class Transactions {

    @FunctionalInterface
    interface SqlWork {
        void run() throws SQLException;
    }

    /** Esegue {@code work} e fa commit; a qualsiasi errore fa rollback e rilancia l'errore. */
    static void run(Connection connection, SqlWork work) throws SQLException {
        connection.setAutoCommit(false);
        try {
            work.run();
            connection.commit();
        } catch (SQLException | RuntimeException e) {
            try {
                connection.rollback();
            } catch (SQLException rollbackError) {
                e.addSuppressed(rollbackError);
            }
            throw e;
        }
    }
}
