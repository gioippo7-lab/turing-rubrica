package org.turing.addressbook.persistence.file;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.turing.addressbook.model.persona.Persona;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PersonaFormatTest {

    private static final String ASSIGNMENT_LINE = "Steve;Jobs;via Cupertino 13;0612344;56";

    private static Persona steveJobs() {
        return new Persona("Steve", "Jobs", "via Cupertino 13", "0612344", 56);
    }

    @Test
    void formatsAssignmentExample() {
        assertEquals(ASSIGNMENT_LINE, PersonaFormat.format(steveJobs()));
    }

    @Test
    void parsesAssignmentExample() {
        assertEquals(steveJobs(), PersonaFormat.parse(ASSIGNMENT_LINE));
    }

    @Test
    void formatAndParseAreInverse() {
        Persona p = new Persona("Niccolò", "D'Amico", "piazza Forlì 2", "+39 333 1234567", 0);

        assertEquals(p, PersonaFormat.parse(PersonaFormat.format(p)));
    }

    @Test
    void keepsTrailingEmptyFields() {
        Persona p = new Persona("Mario", "Rossi", "", "", 30);

        assertEquals("Mario;Rossi;;;30", PersonaFormat.format(p));
        assertEquals(p, PersonaFormat.parse("Mario;Rossi;;;30"));
    }

    @Test
    void trimsSpacesAroundFields() {
        assertEquals(new Persona("Mario", "Rossi", "via Roma 1", "123", 30),
                PersonaFormat.parse("  Mario ; Rossi ;via Roma 1 ; 123 ; 30 "));
    }

    @Test
    void doesNotValidateValues() {
        // La persistenza legge quello che trova: la validazione si applica quando l'utente salva dall'editor.
        assertEquals(new Persona("", "", "", "", -1), PersonaFormat.parse(";;;;-1"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Mario;Rossi;;30", "Mario;Rossi;;;30;extra", "", "solo testo"})
    void rejectsWrongFieldCount(String line) {
        assertThrows(IllegalArgumentException.class, () -> PersonaFormat.parse(line));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Mario;Rossi;;;trenta", "Mario;Rossi;;;", "Mario;Rossi;;;30.5", "Mario;Rossi;;;99999999999"})
    void rejectsNonIntegerAge(String line) {
        assertThrows(IllegalArgumentException.class, () -> PersonaFormat.parse(line));
    }
}
