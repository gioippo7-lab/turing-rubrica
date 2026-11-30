package org.turing.addressbook.model.persona;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Value;
import lombok.With;

import static org.turing.addressbook.model.persona.PersonaConstraints.ADDRESS_FORBIDDEN_CHARACTERS;
import static org.turing.addressbook.model.persona.PersonaConstraints.ADDRESS_MISSING;
import static org.turing.addressbook.model.persona.PersonaConstraints.AGE_OUT_OF_RANGE;
import static org.turing.addressbook.model.persona.PersonaConstraints.FIRST_NAME_FORBIDDEN_CHARACTERS;
import static org.turing.addressbook.model.persona.PersonaConstraints.FIRST_NAME_REQUIRED;
import static org.turing.addressbook.model.persona.PersonaConstraints.LAST_NAME_FORBIDDEN_CHARACTERS;
import static org.turing.addressbook.model.persona.PersonaConstraints.LAST_NAME_REQUIRED;
import static org.turing.addressbook.model.persona.PersonaConstraints.MAX_AGE;
import static org.turing.addressbook.model.persona.PersonaConstraints.MIN_AGE;
import static org.turing.addressbook.model.persona.PersonaConstraints.NO_SEPARATORS_REGEX;
import static org.turing.addressbook.model.persona.PersonaConstraints.PHONE_FORBIDDEN_CHARACTERS;
import static org.turing.addressbook.model.persona.PersonaConstraints.PHONE_MISSING;

/**
 * Una persona della rubrica. Nome della classe e dei campi sono quelli imposti dalla traccia.
 * <p>
 * È immutabile (Lombok {@code @Value}): una volta creata non cambia, quindi si può passare tra
 * gli strati senza copie difensive. Per "modificarla" si crea una nuova persona con i metodi
 * {@code withNome(...)}, {@code withEta(...)}, ... ({@code @With}). Lombok genera anche il
 * costruttore completo (nell'ordine dei campi), i getter, {@code equals}/{@code hashCode} su tutti
 * i campi e {@code toString}. Le annotazioni Jakarta Validation descrivono le regole di validità,
 * verificate da {@link PersonaValidator}.
 */
@Value
@With
@AllArgsConstructor
public class Persona {

    /** La persona senza dati: è quella con cui si apre l'editor per Nuovo. */
    private static final Persona EMPTY = new Persona("", "", "", "", 0);

    @NotBlank(message = FIRST_NAME_REQUIRED)
    @Pattern(regexp = NO_SEPARATORS_REGEX, message = FIRST_NAME_FORBIDDEN_CHARACTERS)
    String nome;

    @NotBlank(message = LAST_NAME_REQUIRED)
    @Pattern(regexp = NO_SEPARATORS_REGEX, message = LAST_NAME_FORBIDDEN_CHARACTERS)
    String cognome;

    @NotNull(message = ADDRESS_MISSING)
    @Pattern(regexp = NO_SEPARATORS_REGEX, message = ADDRESS_FORBIDDEN_CHARACTERS)
    String indirizzo;

    @NotNull(message = PHONE_MISSING)
    @Pattern(regexp = NO_SEPARATORS_REGEX, message = PHONE_FORBIDDEN_CHARACTERS)
    String telefono;

    @Min(value = MIN_AGE, message = AGE_OUT_OF_RANGE)
    @Max(value = MAX_AGE, message = AGE_OUT_OF_RANGE)
    int eta;

    /** @return la persona senza dati: testi vuoti ed età 0 */
    public static Persona empty() {
        return EMPTY;
    }

    /**
     * @return true se la persona non ha dati, come quella di {@link #empty()}. Una persona salvata
     * non lo è mai, perché nome e cognome sono obbligatori.
     */
    public boolean isEmpty() {
        return equals(EMPTY);
    }
}
