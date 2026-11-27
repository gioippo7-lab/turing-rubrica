package org.turing.addressbook.validation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.turing.addressbook.model.Persona;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.turing.addressbook.constraints.PersonaConstraints.ADDRESS_FORBIDDEN_CHARACTERS;
import static org.turing.addressbook.constraints.PersonaConstraints.ADDRESS_MISSING;
import static org.turing.addressbook.constraints.PersonaConstraints.AGE_OUT_OF_RANGE;
import static org.turing.addressbook.constraints.PersonaConstraints.FIRST_NAME_FORBIDDEN_CHARACTERS;
import static org.turing.addressbook.constraints.PersonaConstraints.FIRST_NAME_REQUIRED;
import static org.turing.addressbook.constraints.PersonaConstraints.LAST_NAME_FORBIDDEN_CHARACTERS;
import static org.turing.addressbook.constraints.PersonaConstraints.LAST_NAME_REQUIRED;
import static org.turing.addressbook.constraints.PersonaConstraints.MAX_AGE;
import static org.turing.addressbook.constraints.PersonaConstraints.MIN_AGE;
import static org.turing.addressbook.constraints.PersonaConstraints.PHONE_FORBIDDEN_CHARACTERS;
import static org.turing.addressbook.constraints.PersonaConstraints.PHONE_MISSING;

class PersonaValidatorTest {

    private static Persona valid() {
        return new Persona("Steve", "Jobs", "via Cupertino 13", "0612344", 56);
    }

    @Test
    void validPersonaHasNoErrors() {
        assertTrue(PersonaValidator.validate(valid()).isEmpty());
    }

    @Test
    void addressAndPhoneAreOptional() {
        assertTrue(PersonaValidator.validate(new Persona("Mario", "Rossi", "", "", 30)).isEmpty());
    }

    @Test
    void newEmptyPersonaRequiresNameAndSurname() {
        assertEquals(List.of(FIRST_NAME_REQUIRED, LAST_NAME_REQUIRED), PersonaValidator.validate(new Persona()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "   \t"})
    void blankNomeIsRejected(String nome) {
        Persona p = valid();
        p.setNome(nome);

        assertEquals(List.of(FIRST_NAME_REQUIRED), PersonaValidator.validate(p));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "   \t"})
    void blankCognomeIsRejected(String cognome) {
        Persona p = valid();
        p.setCognome(cognome);

        assertEquals(List.of(LAST_NAME_REQUIRED), PersonaValidator.validate(p));
    }

    @Test
    void nullTextFieldsAreRejected() {
        Persona p = new Persona(null, null, null, null, 30);

        assertEquals(List.of(FIRST_NAME_REQUIRED, LAST_NAME_REQUIRED, ADDRESS_MISSING, PHONE_MISSING),
                PersonaValidator.validate(p));
    }

    @ParameterizedTest
    @ValueSource(ints = {MIN_AGE, 1, 99, MAX_AGE})
    void ageWithinRangeIsAccepted(int eta) {
        Persona p = valid();
        p.setEta(eta);

        assertTrue(PersonaValidator.validate(p).isEmpty());
    }

    @ParameterizedTest
    @ValueSource(ints = {Integer.MIN_VALUE, -1, 151, Integer.MAX_VALUE})
    void ageOutOfRangeIsRejected(int eta) {
        Persona p = valid();
        p.setEta(eta);

        assertEquals(List.of(AGE_OUT_OF_RANGE), PersonaValidator.validate(p));
    }

    @ParameterizedTest
    @ValueSource(strings = {"via Roma; 1", "via Roma\n1", "via Roma\r1", ";", "via;Roma;\n1"})
    void separatorAndLineBreaksAreRejected(String indirizzo) {
        Persona p = valid();
        p.setIndirizzo(indirizzo);

        assertEquals(List.of(ADDRESS_FORBIDDEN_CHARACTERS), PersonaValidator.validate(p));
    }

    @Test
    void forbiddenCharactersAreCheckedInEveryTextField() {
        Persona p = new Persona("A;", "B;", "C;", "D;", 1);

        assertEquals(List.of(
                FIRST_NAME_FORBIDDEN_CHARACTERS,
                LAST_NAME_FORBIDDEN_CHARACTERS,
                ADDRESS_FORBIDDEN_CHARACTERS,
                PHONE_FORBIDDEN_CHARACTERS),
                PersonaValidator.validate(p));
    }

    @Test
    void multipleProblemsAreReportedInFieldOrder() {
        Persona p = new Persona("", "", "via;Roma", "", 200);

        assertEquals(List.of(FIRST_NAME_REQUIRED, LAST_NAME_REQUIRED, ADDRESS_FORBIDDEN_CHARACTERS, AGE_OUT_OF_RANGE),
                PersonaValidator.validate(p));
    }

    @Test
    void messagesAreInItalian() {
        assertEquals("Il nome è obbligatorio.", FIRST_NAME_REQUIRED);
        assertEquals("Il cognome è obbligatorio.", LAST_NAME_REQUIRED);
        assertEquals("L'età deve essere un numero intero compreso tra 0 e 150.", AGE_OUT_OF_RANGE);
        assertEquals("Il campo Telefono non può contenere il carattere ';' né andare a capo.",
                PHONE_FORBIDDEN_CHARACTERS);
    }

    @Test
    void returnedListIsUnmodifiable() {
        List<String> errors = PersonaValidator.validate(valid());

        assertThrows(UnsupportedOperationException.class, () -> errors.add("x"));
    }

    @Test
    void nullPersonaIsAProgrammingError() {
        assertThrows(NullPointerException.class, () -> PersonaValidator.validate(null));
    }
}
