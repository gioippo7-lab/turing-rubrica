package org.turing.addressbook.ui.editor;

import org.junit.jupiter.api.Test;
import org.turing.addressbook.model.persona.PersonaConstraints;
import org.turing.addressbook.model.persona.Persona;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Il modulo dell'editor è un JPanel: si può creare e verificare anche senza display. */
class PersonaFormTest {

    private static final Persona STEVE = new Persona("Steve", "Jobs", "via Cupertino 13", "0612344", 56);

    private static void fill(PersonaForm form, String nome, String cognome, String indirizzo, String telefono, String eta) {
        form.getFirstNameField().setText(nome);
        form.getLastNameField().setText(cognome);
        form.getAddressField().setText(indirizzo);
        form.getPhoneField().setText(telefono);
        form.getAgeField().setText(eta);
    }

    @Test
    void newPersonaShowsAllFieldsEmpty() {
        PersonaForm form = new PersonaForm(Persona.empty());

        assertEquals("", form.getFirstNameField().getText());
        assertEquals("", form.getLastNameField().getText());
        assertEquals("", form.getAddressField().getText());
        assertEquals("", form.getPhoneField().getText());
        assertEquals("", form.getAgeField().getText(), "per una persona nuova l'età è vuota, non 0");
    }

    @Test
    void existingPersonaFillsAllFields() {
        PersonaForm form = new PersonaForm(STEVE);

        assertEquals("Steve", form.getFirstNameField().getText());
        assertEquals("Jobs", form.getLastNameField().getText());
        assertEquals("via Cupertino 13", form.getAddressField().getText());
        assertEquals("0612344", form.getPhoneField().getText());
        assertEquals("56", form.getAgeField().getText());
    }

    @Test
    void existingPersonaWithAgeZeroShowsZero() {
        assertEquals("0", new PersonaForm(new Persona("Neo", "Nato", "", "", 0)).getAgeField().getText());
    }

    @Test
    void hasLabelledRowsForEveryField() {
        PersonaForm form = new PersonaForm(Persona.empty());

        assertEquals(List.of("Nome:", "Cognome:", "Indirizzo:", "Telefono:", "Età:"), form.labelTexts());
    }

    @Test
    void readsValidDataTrimmingSpaces() {
        PersonaForm form = new PersonaForm(Persona.empty());
        fill(form, " Steve ", "Jobs ", " via Cupertino 13", "0612344", " 56 ");

        PersonaForm.Result result = form.read();

        assertTrue(result.isValid());
        assertEquals(STEVE, result.persona());
        assertTrue(result.errors().isEmpty());
    }

    @Test
    void editedValuesReplaceTheInitialOnes() {
        PersonaForm form = new PersonaForm(STEVE);
        form.getPhoneField().setText("999");

        assertEquals(new Persona("Steve", "Jobs", "via Cupertino 13", "999", 56), form.read().persona());
    }

    @Test
    void emptyOrNonNumericAgeIsAnError() {
        for (String age : List.of("", "   ", "trenta", "30.5", "99999999999")) {
            PersonaForm form = new PersonaForm(Persona.empty());
            fill(form, "Mario", "Rossi", "", "", age);

            PersonaForm.Result result = form.read();

            assertFalse(result.isValid(), age);
            assertNull(result.persona(), age);
            assertEquals(List.of(PersonaForm.AGE_NOT_A_NUMBER), result.errors(), age);
        }
    }

    @Test
    void ageOutOfRangeIsAnError() {
        PersonaForm form = new PersonaForm(Persona.empty());
        fill(form, "Mario", "Rossi", "", "", "200");

        assertEquals(List.of(PersonaConstraints.AGE_OUT_OF_RANGE), form.read().errors());
    }

    @Test
    void allProblemsAreReportedTogetherInFieldOrder() {
        PersonaForm form = new PersonaForm(Persona.empty());
        fill(form, "", "Rossi", "via;Roma", "", "abc");

        assertEquals(List.of(
                PersonaConstraints.FIRST_NAME_REQUIRED,
                PersonaConstraints.ADDRESS_FORBIDDEN_CHARACTERS,
                PersonaForm.AGE_NOT_A_NUMBER), form.read().errors());
    }

    @Test
    void componentsHaveNamesForTests() {
        PersonaForm form = new PersonaForm(Persona.empty());

        assertEquals("firstNameField", form.getFirstNameField().getName());
        assertEquals("lastNameField", form.getLastNameField().getName());
        assertEquals("addressField", form.getAddressField().getName());
        assertEquals("phoneField", form.getPhoneField().getName());
        assertEquals("ageField", form.getAgeField().getName());
    }
}
