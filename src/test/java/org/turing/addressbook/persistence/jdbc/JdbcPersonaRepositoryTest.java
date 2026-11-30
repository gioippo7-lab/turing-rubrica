package org.turing.addressbook.persistence.jdbc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.turing.addressbook.model.persona.Persona;
import org.turing.addressbook.persistence.PersistenceException;
import org.turing.addressbook.testing.H2Database;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JdbcPersonaRepositoryTest {

    private static final Persona STEVE = new Persona("Steve", "Jobs", "via Cupertino 13", "0612344", 56);
    private static final Persona BILL = new Persona("Bill", "Gates", "via Redmond 10", "06688989", 60);
    private static final Persona BABBAGE = new Persona("Babbage", "Charles", "via Londra 12", "065544", 61);

    private H2Database database;
    private JdbcPersonaRepository repository;

    @BeforeEach
    void setUp() throws IOException, SQLException {
        database = H2Database.withSchema();
        repository = new JdbcPersonaRepository(database);
    }

    @Test
    void describesTheDatabaseWithoutThePassword() {
        DatabaseConfig config = new DatabaseConfig("db.example", 3307, "rubrica_prova", "mario", "segreta");

        assertEquals("Database: mario@db.example:3307/rubrica_prova", new JdbcPersonaRepository(config).describeLocation());
        assertEquals("Database: database", repository.describeLocation()); // factory senza descrizione
    }

    @Test
    void emptyTableGivesEmptyList() {
        assertTrue(repository.loadAll().isEmpty());
    }

    @Test
    void loadsWhatWasSavedInTheSameOrder() {
        repository.saveAll(List.of(STEVE, BILL, BABBAGE));

        assertEquals(List.of(STEVE, BILL, BABBAGE), new JdbcPersonaRepository(database).loadAll());
    }

    @Test
    void keepsEmptyFieldsAccentsAndSemicolonFreeText() {
        Persona nicola = new Persona("Nicolò", "D'Amico", "", "", 0);

        repository.saveAll(List.of(nicola));

        assertEquals(List.of(nicola), repository.loadAll());
    }

    @Test
    void saveReplacesEverythingSavedBefore() {
        repository.saveAll(List.of(STEVE, BILL, BABBAGE));
        repository.saveAll(List.of(STEVE, BABBAGE)); // eliminata quella di mezzo

        assertEquals(List.of(STEVE, BABBAGE), repository.loadAll());
    }

    @Test
    void identicalHomonymsAreKeptApart() {
        repository.saveAll(List.of(STEVE, STEVE));

        assertEquals(List.of(STEVE, STEVE), repository.loadAll());
    }

    @Test
    void savingAnEmptyListEmptiesTheTable() {
        repository.saveAll(List.of(STEVE));
        repository.saveAll(List.of());

        assertTrue(repository.loadAll().isEmpty());
    }

    @Test
    void failedSaveLeavesPreviousDataIntact() {
        repository.saveAll(List.of(STEVE, BILL));
        Persona tooOld = new Persona("Mario", "Rossi", "", "", 200); // viola il CHECK su eta

        assertThrows(PersistenceException.class, () -> repository.saveAll(List.of(BABBAGE, tooOld)));

        assertEquals(List.of(STEVE, BILL), repository.loadAll()); // rollback: anche la DELETE è annullata
    }

    @Test
    void missingTableTellsToRunTheSchema() throws SQLException {
        database.execute("DROP TABLE persone");
        JdbcPersonaRepository withoutSchema = new JdbcPersonaRepository(database);

        PersistenceException e = assertThrows(PersistenceException.class, withoutSchema::loadAll);
        assertTrue(e.getMessage().contains("schema_database.sql"), e.getMessage());
        assertThrows(PersistenceException.class, () -> withoutSchema.saveAll(List.of(STEVE)));
    }

    @Test
    void connectionFailureBecomesPersistenceException() {
        JdbcPersonaRepository unreachable = new JdbcPersonaRepository(() -> {
            throw new SQLException("Communications link failure", "08S01");
        });

        PersistenceException e = assertThrows(PersistenceException.class, unreachable::loadAll);
        assertTrue(e.getMessage().contains("Impossibile collegarsi a MySQL"), e.getMessage());
    }
}
