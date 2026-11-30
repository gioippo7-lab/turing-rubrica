package org.turing.addressbook.service.auth;

import at.favre.lib.crypto.bcrypt.BCrypt;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordHasherTest {

    /** Costo minimo: i test restano veloci, l'algoritmo è lo stesso. */
    private final PasswordHasher hasher = new PasswordHasher(PasswordHasher.MIN_COST);

    @Test
    void hashIsStandardBcrypt2bWithTheConfiguredCost() {
        String hash = hasher.hash("admin".toCharArray());

        assertTrue(hash.startsWith("$2b$04$"), hash);
        assertEquals(60, hash.length());
        assertTrue(hash.matches("\\$2b\\$04\\$[./A-Za-z0-9]{53}"), hash);
    }

    @Test
    void hashIsNeverThePlainPasswordAndHasNoFieldSeparator() {
        String hash = hasher.hash("admin".toCharArray());

        assertFalse(hash.contains("admin"));
        assertFalse(hash.contains(";"), "il ';' separa i campi in utenti.txt");
    }

    @Test
    void verifiesTheRightPasswordOnly() {
        String hash = hasher.hash("admin".toCharArray());

        assertTrue(hasher.verify("admin".toCharArray(), hash));
        assertFalse(hasher.verify("Admin".toCharArray(), hash));
        assertFalse(hasher.verify("admin ".toCharArray(), hash));
        assertFalse(hasher.verify(new char[0], hash));
    }

    @Test
    void samePasswordGetsDifferentHashesThanksToTheSalt() {
        String first = hasher.hash("admin".toCharArray());
        String second = hasher.hash("admin".toCharArray());

        assertNotEquals(first, second);
        assertTrue(hasher.verify("admin".toCharArray(), first));
        assertTrue(hasher.verify("admin".toCharArray(), second));
    }

    @Test
    void verifyUsesTheCostStoredInTheHash() {
        String hashWithOtherCost = new PasswordHasher(5).hash("admin".toCharArray());

        assertTrue(hashWithOtherCost.startsWith("$2b$05$"));
        assertTrue(hasher.verify("admin".toCharArray(), hashWithOtherCost));
    }

    @Test
    void acceptsHashesOfTheOtherBcryptVersions() {
        // Hash creati da altri strumenti (es. htpasswd, PHP) possono essere $2a$ o $2y$.
        String v2a = BCrypt.with(BCrypt.Version.VERSION_2A).hashToString(4, "admin".toCharArray());
        String v2y = BCrypt.with(BCrypt.Version.VERSION_2Y).hashToString(4, "admin".toCharArray());

        assertTrue(hasher.verify("admin".toCharArray(), v2a));
        assertTrue(hasher.verify("admin".toCharArray(), v2y));
    }

    @Test
    void worksWithAccentsAndEmptyPassword() {
        assertTrue(hasher.verify("però€".toCharArray(), hasher.hash("però€".toCharArray())));
        assertTrue(hasher.verify(new char[0], hasher.hash(new char[0])));
    }

    @Test
    void passwordLongerThan72BytesIsRejectedNotTruncated() {
        String max = "a".repeat(PasswordHasher.MAX_PASSWORD_BYTES);
        String hash = hasher.hash(max.toCharArray());
        assertTrue(hasher.verify(max.toCharArray(), hash));

        assertThrows(IllegalArgumentException.class, () -> hasher.hash((max + "a").toCharArray()));
        // Se bcrypt troncasse, "72 a + qualcosa" coinciderebbe con l'hash di "72 a".
        assertFalse(hasher.verify((max + "a").toCharArray(), hash));
        // "è" occupa 2 byte in UTF-8: 37 caratteri sono già 74 byte.
        assertThrows(IllegalArgumentException.class, () -> hasher.hash("è".repeat(37).toCharArray()));
    }

    @Test
    void doesNotChangeTheCallersPassword() {
        char[] password = "admin".toCharArray();
        String hash = hasher.hash(password);
        hasher.verify(password, hash);

        assertArrayEquals("admin".toCharArray(), password, "è il chiamante che decide quando azzerarla");
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "admin",
            "$2b$04$corto",
            "pbkdf2_sha256$600000$c2FsZQ==$aGFzaA==",
            "$2b$99$holnVNZ.mmYU19VquoTDaOitiUU3DL4U1Jx3uwJabuH10lrNa.97q",
            "$2b$03$holnVNZ.mmYU19VquoTDaOitiUU3DL4U1Jx3uwJabuH10lrNa.97q",
            "$9z$04$holnVNZ.mmYU19VquoTDaOitiUU3DL4U1Jx3uwJabuH10lrNa.97q",
            "$2b$04$holnVNZ.mmYU19VquoTDaOitiUU3DL4U1Jx3uwJabuH10lrNa.97"})
    void malformedStoredHashNeverMatches(String stored) {
        assertFalse(hasher.verify("admin".toCharArray(), stored));
    }

    @Test
    void defaultCostIs12() {
        assertEquals(12, PasswordHasher.DEFAULT_COST);
        assertTrue(new PasswordHasher().hash("x".toCharArray()).startsWith("$2b$12$"));
    }

    @Test
    void rejectsInvalidArguments() {
        assertThrows(IllegalArgumentException.class, () -> new PasswordHasher(3));
        assertThrows(IllegalArgumentException.class, () -> new PasswordHasher(32));
        assertThrows(NullPointerException.class, () -> hasher.hash(null));
        assertThrows(NullPointerException.class, () -> hasher.verify(null, "x"));
        assertThrows(NullPointerException.class, () -> hasher.verify("x".toCharArray(), null));
    }
}
