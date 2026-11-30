package org.turing.addressbook.model.persona;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;

class PersonaTest {

    private static Persona steveJobs() {
        return new Persona("Steve", "Jobs", "via Cupertino 13", "0612344", 56);
    }

    @Test
    void emptyConstructorCreatesBlankPersona() {
        Persona p = new Persona();

        assertEquals("", p.getNome());
        assertEquals("", p.getCognome());
        assertEquals("", p.getIndirizzo());
        assertEquals("", p.getTelefono());
        assertEquals(0, p.getEta());
    }

    @Test
    void fullConstructorAssignsFieldsInAssignmentOrder() {
        Persona p = steveJobs();

        assertEquals("Steve", p.getNome());
        assertEquals("Jobs", p.getCognome());
        assertEquals("via Cupertino 13", p.getIndirizzo());
        assertEquals("0612344", p.getTelefono());
        assertEquals(56, p.getEta());
    }

    @Test
    void settersUpdateFields() {
        Persona p = new Persona();
        p.setNome("Ada");
        p.setCognome("Lovelace");
        p.setIndirizzo("St James's Square");
        p.setTelefono("123");
        p.setEta(36);

        assertEquals(new Persona("Ada", "Lovelace", "St James's Square", "123", 36), p);
    }

    @Test
    void copyIsEqualButIndependent() {
        Persona original = steveJobs();
        Persona copy = original.copy();

        assertEquals(original, copy);
        assertNotSame(original, copy);

        copy.setTelefono("999");
        copy.setEta(57);
        assertEquals("0612344", original.getTelefono());
        assertEquals(56, original.getEta());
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
