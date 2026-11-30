package org.turing.addressbook.persistence.jdbc;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.turing.addressbook.model.persona.Persona;
import org.turing.addressbook.persistence.IPersonaRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Estensione 5: le persone nella tabella {@code persone} di MySQL, via JDBC. Stesso contratto
 * delle versioni su file, quindi il resto dell'applicazione non cambia (pattern Strategy).
 * <p>
 * {@link #saveAll(List)} cancella e reinserisce tutte le righe in un'unica transazione: o riesce
 * tutto o il database resta com'era. Per una rubrica di poche centinaia di persone è immediato.
 * Solo {@link PreparedStatement} con parametri {@code ?}: i valori non entrano mai nel testo SQL.
 */
@RequiredArgsConstructor
public final class JdbcPersonaRepository implements IPersonaRepository {

    private static final String SELECT_ALL =
            "SELECT nome, cognome, indirizzo, telefono, eta FROM persone ORDER BY id";
    private static final String DELETE_ALL = "DELETE FROM persone";
    private static final String INSERT =
            "INSERT INTO persone (nome, cognome, indirizzo, telefono, eta) VALUES (?, ?, ?, ?, ?)";

    @NonNull
    private final IConnectionFactory connections;

    @Override
    public List<Persona> loadAll() {
        List<Persona> personas = new ArrayList<>();
        try (Connection connection = connections.open();
             PreparedStatement select = connection.prepareStatement(SELECT_ALL);
             ResultSet rows = select.executeQuery()) {
            while (rows.next()) {
                personas.add(new Persona(rows.getString("nome"), rows.getString("cognome"),
                        rows.getString("indirizzo"), rows.getString("telefono"), rows.getInt("eta")));
            }
            return personas;
        } catch (SQLException e) {
            throw SqlErrors.toPersistenceException("Lettura delle persone dal database non riuscita.", e);
        }
    }

    @Override
    public void saveAll(@NonNull List<Persona> personas) {
        try (Connection connection = connections.open()) {
            Transactions.run(connection, () -> {
                try (PreparedStatement delete = connection.prepareStatement(DELETE_ALL);
                     PreparedStatement insert = connection.prepareStatement(INSERT)) {
                    delete.executeUpdate();
                    for (Persona p : personas) {
                        insert.setString(1, p.getNome());
                        insert.setString(2, p.getCognome());
                        insert.setString(3, p.getIndirizzo());
                        insert.setString(4, p.getTelefono());
                        insert.setInt(5, p.getEta());
                        insert.addBatch();
                    }
                    insert.executeBatch();
                }
            });
        } catch (SQLException e) {
            throw SqlErrors.toPersistenceException("Salvataggio delle persone sul database non riuscito.", e);
        }
    }

    @Override
    public String describeLocation() {
        return "Database: " + connections.describe();
    }
}
