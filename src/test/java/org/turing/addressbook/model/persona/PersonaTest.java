package org.turing.addressbook.model.persona;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PersonaTest {

    private static Persona steveJobs() {
        return new Persona("Steve", "Jobs", "via Cupertino 13", "0612344", 56);
    }

    @Test
    void emptyPersonaHasNoData() {
        Persona p = Persona.empty();

        assertEquals("", p.getNome());
        assertEquals("", p.getCognome());
        assertEquals("", p.getIndirizzo());
        assertEquals("", p.getTelefono());
        assertEquals(0, p.getEta());
        assertTrue(p.isEmpty());
        assertTrue(new Persona("", "", "", "", 0).isEmpty());
    }

    @Test
    void personaWithAnyDataIsNotEmpty() {
        assertFalse(steveJobs().isEmpty());
        assertFalse(Persona.empty().withNome("A").isEmpty());
        assertFalse(Persona.empty().withTelefono("1").isEmpty());
        assertFalse(Persona.empty().withEta(1).isEmpty());
    }

    @Test
    void fullConstructorAssignsFieldsInDeclarationOrder() {
        Persona p = steveJobs();

        assertEquals("Steve", p.getNome());
        assertEquals("Jobs", p.getCognome());
        assertEquals("via Cupertino 13", p.getIndirizzo());
        assertEquals("0612344", p.getTelefono());
        assertEquals(56, p.getEta());
    }

    @Test
    void withCreatesAChangedPersonaAndLeavesTheOriginalAlone() {
        Persona original = steveJobs();

        Persona changed = original.withTelefono("999").withEta(57);

        assertEquals(new Persona("Steve", "Jobs", "via Cupertino 13", "999", 57), changed);
        assertEquals(steveJobs(), original);
        assertEquals(new Persona("Ada", "Lovelace", "St James's Square", "123", 36), Persona.empty()
                .withNome("Ada").withCognome("Lovelace").withIndirizzo("St James's Square").withTelefono("123").withEta(36));
        assertTrue(Persona.empty().isEmpty(), "empty() non cambia");
    }

    @Test
    void equalsAndHashCodeUseAllFields() {
        Persona p = steveJobs();

        assertEquals(steveJobs(), p);
        assertEquals(steveJobs().hashCode(), p.hashCode());

        assertNotEquals(new Persona("Steven", "Jobs", "via Cupertino 13", "0612344", 56), p);
        assertNotEquals(new Persona("Steve", "Wozniak", "via Cupertino 13", "0612344", 56), p);
        assertNotEquals(new Persona("Steve", "Jobs", "via Palo Alto 1", "0612344", 56), p);
        assertNotEquals(new Persona("Steve", "Jobs", "via Cupertino 13", "0000000", 56), p);
        assertNotEquals(new Persona("Steve", "Jobs", "via Cupertino 13", "0612344", 55), p);
        assertNotEquals(null, p);
        assertNotEquals("Steve Jobs", p);
    }

    @Test
    void toStringListsAllFields() {
        assertEquals("Persona(nome=Steve, cognome=Jobs, indirizzo=via Cupertino 13, telefono=0612344, eta=56)",
                steveJobs().toString());
    }
}
