package org.turing.addressbook.model.auth;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UtenteTest {

    @Test
    void keepsUsernameAndPasswordHash() {
        Utente utente = new Utente("admin", "$2b$04$holnVNZ.mmYU19VquoTDaOitiUU3DL4U1Jx3uwJabuH10lrNa.97q");

        assertEquals("admin", utente.username());
        assertEquals("$2b$04$holnVNZ.mmYU19VquoTDaOitiUU3DL4U1Jx3uwJabuH10lrNa.97q", utente.passwordHash());
    }

    @Test
    void equalityUsesBothFields() {
        assertEquals(new Utente("admin", "h1"), new Utente("admin", "h1"));
        assertNotEquals(new Utente("admin", "h1"), new Utente("admin", "h2"));
        assertNotEquals(new Utente("admin", "h1"), new Utente("mario", "h1"));
    }

    @Test
    void toStringDoesNotRevealThePasswordHash() {
        String text = new Utente("admin", "SEGRETO").toString();

        assertEquals("Utente(username=admin)", text);
        assertFalse(text.contains("SEGRETO"));
    }

    @Test
    void fieldsAreRequired() {
        assertThrows(NullPointerException.class, () -> new Utente(null, "h"));
        assertThrows(NullPointerException.class, () -> new Utente("admin", null));
    }
}
