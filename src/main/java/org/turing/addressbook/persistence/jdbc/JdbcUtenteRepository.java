package org.turing.addressbook.persistence.jdbc;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.turing.addressbook.model.auth.Utente;
import org.turing.addressbook.persistence.IUtenteRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Estensione 5: gli utenti del login nella tabella {@code utenti} di MySQL (username e hash bcrypt
 * della password). L'utente iniziale admin / admin è già inserito da {@code schema_database.sql}.
 */
@RequiredArgsConstructor
public final class JdbcUtenteRepository implements IUtenteRepository {

    private static final String SELECT_ALL = "SELECT username, password_hash FROM utenti ORDER BY id";
    private static final String DELETE_ALL = "DELETE FROM utenti";
    private static final String INSERT = "INSERT INTO utenti (username, password_hash) VALUES (?, ?)";

    @NonNull
    private final IConnectionFactory connections;

    @Override
    public List<Utente> loadAll() {
        List<Utente> utenti = new ArrayList<>();
        try (Connection connection = connections.open();
             PreparedStatement select = connection.prepareStatement(SELECT_ALL);
             ResultSet rows = select.executeQuery()) {
            while (rows.next()) {
                utenti.add(new Utente(rows.getString("username"), rows.getString("password_hash")));
            }
            return utenti;
        } catch (SQLException e) {
            throw SqlErrors.toPersistenceException("Lettura degli utenti dal database non riuscita.", e);
        }
    }

    @Override
    public void saveAll(@NonNull List<Utente> utenti) {
        for (Utente utente : utenti) {
            if (utente.username().isBlank()) {
                throw new IllegalArgumentException("Username vuoto");
            }
        }
        try (Connection connection = connections.open()) {
            Transactions.run(connection, () -> {
                try (PreparedStatement delete = connection.prepareStatement(DELETE_ALL);
                     PreparedStatement insert = connection.prepareStatement(INSERT)) {
                    delete.executeUpdate();
                    for (Utente utente : utenti) {
                        insert.setString(1, utente.username());
                        insert.setString(2, utente.passwordHash());
                        insert.addBatch();
                    }
                    insert.executeBatch();
                }
            });
        } catch (SQLException e) {
            throw SqlErrors.toPersistenceException("Salvataggio degli utenti sul database non riuscito.", e);
        }
    }

    @Override
    public String describeLocation() {
        return "Database: " + connections.describe();
    }
}
