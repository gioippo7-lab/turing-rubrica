package org.turing.addressbook.common;

import org.junit.jupiter.api.Test;
import org.turing.addressbook.persistence.PersistenceException;
import org.turing.addressbook.service.persona.ValidationException;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class AppExceptionTest {

    @Test
    void persistenceErrorsAreAppErrorsAndKeepMessageAndCause() {
        IOException cause = new IOException("disco pieno");

        AppException e = new PersistenceException("Impossibile scrivere.", cause);

        assertEquals("Impossibile scrivere.", e.getMessage());
        assertSame(cause, e.getCause());
    }

    @Test
    void validationErrorsAreAppErrorsWithOneMessagePerLine() {
        AppException e = new ValidationException(List.of("Il nome è obbligatorio.", "Il cognome è obbligatorio."));

        assertEquals("Il nome è obbligatorio.\nIl cognome è obbligatorio.", e.getMessage());
    }
}
