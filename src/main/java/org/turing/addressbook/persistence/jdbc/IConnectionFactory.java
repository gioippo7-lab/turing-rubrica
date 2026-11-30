package org.turing.addressbook.persistence.jdbc;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Estensione 5: da dove i repository JDBC prendono le connessioni. Nell'applicazione è
 * {@link DatabaseConfig} (MySQL); nei test un database in memoria.
 */
@FunctionalInterface
public interface IConnectionFactory {

    /** Una nuova connessione, che il chiamante deve chiudere. */
    Connection open() throws SQLException;
}
