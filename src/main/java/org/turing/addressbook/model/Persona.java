package org.turing.addressbook.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import static org.turing.addressbook.constraints.PersonaConstraints.ADDRESS_FORBIDDEN_CHARACTERS;
import static org.turing.addressbook.constraints.PersonaConstraints.ADDRESS_MISSING;
import static org.turing.addressbook.constraints.PersonaConstraints.AGE_OUT_OF_RANGE;
import static org.turing.addressbook.constraints.PersonaConstraints.FIRST_NAME_FORBIDDEN_CHARACTERS;
import static org.turing.addressbook.constraints.PersonaConstraints.FIRST_NAME_REQUIRED;
import static org.turing.addressbook.constraints.PersonaConstraints.LAST_NAME_FORBIDDEN_CHARACTERS;
import static org.turing.addressbook.constraints.PersonaConstraints.LAST_NAME_REQUIRED;
import static org.turing.addressbook.constraints.PersonaConstraints.MAX_AGE;
import static org.turing.addressbook.constraints.PersonaConstraints.MIN_AGE;
import static org.turing.addressbook.constraints.PersonaConstraints.NO_SEPARATORS_REGEX;
import static org.turing.addressbook.constraints.PersonaConstraints.PHONE_FORBIDDEN_CHARACTERS;
import static org.turing.addressbook.constraints.PersonaConstraints.PHONE_MISSING;

/**
 * Una persona della rubrica. Nome della classe e dei campi sono quelli imposti dalla traccia.
 * <p>
 * Lombok genera getter, setter, i due costruttori (vuoto e completo, nell'ordine dei campi),
 * {@code equals}/{@code hashCode} su tutti i campi e {@code toString}. Le annotazioni
 * Jakarta Validation descrivono le regole di validità, verificate da
 * {@link org.turing.addressbook.validation.PersonaValidator}.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Persona {

    @NotBlank(message = FIRST_NAME_REQUIRED)
    @Pattern(regexp = NO_SEPARATORS_REGEX, message = FIRST_NAME_FORBIDDEN_CHARACTERS)
    private String nome = "";

    @NotBlank(message = LAST_NAME_REQUIRED)
    @Pattern(regexp = NO_SEPARATORS_REGEX, message = LAST_NAME_FORBIDDEN_CHARACTERS)
    private String cognome = "";

    @NotNull(message = ADDRESS_MISSING)
    @Pattern(regexp = NO_SEPARATORS_REGEX, message = ADDRESS_FORBIDDEN_CHARACTERS)
    private String indirizzo = "";

    @NotNull(message = PHONE_MISSING)
    @Pattern(regexp = NO_SEPARATORS_REGEX, message = PHONE_FORBIDDEN_CHARACTERS)
    private String telefono = "";

    @Min(value = MIN_AGE, message = AGE_OUT_OF_RANGE)
    @Max(value = MAX_AGE, message = AGE_OUT_OF_RANGE)
    private int eta;

    /** @return una nuova persona con gli stessi valori, indipendente da questa */
    public Persona copy() {
        return new Persona(nome, cognome, indirizzo, telefono, eta);
    }
}
