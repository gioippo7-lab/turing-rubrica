package org.turing.addressbook.persistence.jdbc;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Da dove i repository JDBC prendono le connessioni. Nell'applicazione è
 * {@link DatabaseConfig} (MySQL); nei test un database in memoria.
 */
@FunctionalInterface
public interface IConnectionFactory {

    /** Una nuova connessione, che il chiamante deve chiudere. */
    Connection open() throws SQLException;

    /** A quale database ci si collega, da mostrare all'utente: mai la password. */
    default String describe() {
        return "database";
    }
}
