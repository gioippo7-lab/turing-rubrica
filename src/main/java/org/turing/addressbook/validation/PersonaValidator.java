package org.turing.addressbook.validation;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.hibernate.validator.HibernateValidator;
import org.hibernate.validator.messageinterpolation.ParameterMessageInterpolator;
import org.turing.addressbook.model.Persona;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Verifica le annotazioni Jakarta Validation di {@link Persona} con Hibernate Validator.
 * Viene usato in due punti: nell'editor, per tenerlo aperto e mostrare gli errori
 * all'utente, e nel service, come difesa.
 */
public final class PersonaValidator {

    /** Jakarta Validation restituisce gli errori in un Set senza ordine: si ordinano come i campi del modulo. */
    private static final List<String> FIELD_ORDER = List.of("nome", "cognome", "indirizzo", "telefono", "eta");

    private static final Comparator<ConstraintViolation<Persona>> IN_FIELD_ORDER =
            Comparator.<ConstraintViolation<Persona>>comparingInt(v -> FIELD_ORDER.indexOf(v.getPropertyPath().toString()))
                    .thenComparing(ConstraintViolation::getMessage);

    /**
     * Thread-safe e immutabile, quindi condivisibile. I messaggi sono testi fissi: basta
     * l'interpolatore senza Expression Language, che evita una dipendenza in più nel jar.
     */
    private static final Validator VALIDATOR = Validation.byProvider(HibernateValidator.class)
            .configure()
            .messageInterpolator(new ParameterMessageInterpolator())
            .buildValidatorFactory()
            .getValidator();

    private PersonaValidator() {
    }

    /**
     * @return i messaggi d'errore nell'ordine dei campi; lista vuota (non modificabile) se la persona è valida
     * @throws NullPointerException se {@code persona} è {@code null}
     */
    public static List<String> validate(Persona persona) {
        Objects.requireNonNull(persona, "persona");
        return VALIDATOR.validate(persona).stream()
                .sorted(IN_FIELD_ORDER)
                .map(ConstraintViolation::getMessage)
                .distinct() // @Min e @Max condividono il messaggio dell'età
                .toList();
    }
}
