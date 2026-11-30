package org.turing.addressbook.persistence.jdbc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.turing.addressbook.model.persona.Persona;
import org.turing.addressbook.model.auth.Utente;
import org.turing.addressbook.persistence.PersistenceException;
import org.turing.addressbook.service.auth.AuthService;
import org.turing.addressbook.service.auth.PasswordHasher;
import org.turing.addressbook.testing.H2Database;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JdbcUtenteRepositoryTest {

    private static final Utente MARIO = new Utente("mario", "$2b$04$TXRuRlzBmpK42OJIZ7enZ.JHWOgUdg7MSo5EwVaE06Vh8Dfsp6BBi");
    private static final Utente LUIGI = new Utente("luigi", "$2b$04$holnVNZ.mmYU19VquoTDaOitiUU3DL4U1Jx3uwJabuH10lrNa.97q");

    private H2Database database;
    private JdbcUtenteRepository repository;

    @BeforeEach
    void setUp() throws IOException, SQLException {
        database = H2Database.withSchema();
        repository = new JdbcUtenteRepository(database);
    }

    @Test
    void describesTheDatabaseWithoutThePassword() {
        DatabaseConfig config = new DatabaseConfig("db.example", 3307, "rubrica_prova", "mario", "segreta");

        assertEquals("Database: mario@db.example:3307/rubrica_prova", new JdbcUtenteRepository(config).describeLocation());
    }

    @Test
    void schemaCreatesTheDefaultAdminWithAValidBcryptHash() {
        List<Utente> utenti = repository.loadAll();

        assertEquals(1, utenti.size());
        assertEquals(AuthService.DEFAULT_USERNAME, utenti.get(0).username());
        assertTrue(new PasswordHasher().verify(AuthService.DEFAULT_PASSWORD.toCharArray(), utenti.get(0).passwordHash()));
    }

    @Test
    void runningTheSchemaAgainKeepsDataAndDoesNotDuplicateAdmin() throws IOException, SQLException {
        new JdbcPersonaRepository(database).saveAll(
                List.of(new Persona("Steve", "Jobs", "", "", 56)));

        database.execute(Files.readString(H2Database.SCHEMA_FILE, StandardCharsets.UTF_8));

        assertEquals(1, repository.loadAll().size());
        assertEquals(1, new JdbcPersonaRepository(database).loadAll().size());
    }

    @Test
    void loadsWhatWasSavedInTheSameOrder() {
        repository.saveAll(List.of(MARIO, LUIGI));

        assertEquals(List.of(MARIO, LUIGI), new JdbcUtenteRepository(database).loadAll());
    }

    @Test
    void duplicateUsernamesAreRejectedAndNothingChanges() {
        List<Utente> before = repository.loadAll();

        assertThrows(PersistenceException.class, () -> repository.saveAll(List.of(MARIO, MARIO)));

        assertEquals(before, repository.loadAll());
    }

    @Test
    void blankUsernameIsRejectedBeforeTouchingTheDatabase() {
        List<Utente> before = repository.loadAll();

        assertThrows(IllegalArgumentException.class, () -> repository.saveAll(List.of(new Utente(" ", "x"))));

        assertEquals(before, repository.loadAll());
    }

    @Test
    void ensureDefaultUserCreatesAdminInAnEmptyTable() throws SQLException {
        database.execute("DELETE FROM utenti");
        AuthService auth = new AuthService(repository, new PasswordHasher(PasswordHasher.MIN_COST));

        assertTrue(auth.ensureDefaultUser());
        assertFalse(auth.ensureDefaultUser());
        assertTrue(auth.authenticate("admin", "admin".toCharArray()).isPresent());
    }
}
