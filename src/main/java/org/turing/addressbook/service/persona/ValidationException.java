package org.turing.addressbook.service.persona;

import lombok.Getter;
import org.turing.addressbook.common.AppException;

import java.util.List;

/**
 * Dati non validi rifiutati dal service. Contiene i messaggi di
 * {@link org.turing.addressbook.model.persona.PersonaValidator}; il messaggio dell'eccezione
 * li unisce uno per riga, pronto da mostrare all'utente.
 */
@Getter
public class ValidationException extends AppException {

    private final List<String> errors;

    public ValidationException(List<String> errors) {
        super(String.join("\n", errors));
        this.errors = List.copyOf(errors);
    }
}
