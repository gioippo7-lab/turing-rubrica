package org.turing.addressbook.constraints;

/**
 * Limiti e messaggi dei vincoli di {@link org.turing.addressbook.model.Persona}.
 * Sono costanti perché le annotazioni Jakarta Validation accettano solo valori noti a compilazione.
 * <p>
 * I messaggi sono in italiano perché vengono mostrati così come sono all'utente.
 */
public final class PersonaConstraints {

    public static final int MIN_AGE = 0;
    public static final int MAX_AGE = 150;

    /**
     * Nessun ';' (separa i campi in informazioni.txt) né a capo (separa le persone):
     * nei campi corromperebbero il file.
     */
    public static final String NO_SEPARATORS_REGEX = "[^;\\r\\n]*";

    private static final String FORBIDDEN_SUFFIX = " non può contenere il carattere ';' né andare a capo.";

    public static final String FIRST_NAME_REQUIRED = "Il nome è obbligatorio.";
    public static final String LAST_NAME_REQUIRED = "Il cognome è obbligatorio.";
    public static final String ADDRESS_MISSING = "Il campo Indirizzo è mancante.";
    public static final String PHONE_MISSING = "Il campo Telefono è mancante.";
    public static final String AGE_OUT_OF_RANGE =
            "L'età deve essere un numero intero compreso tra " + MIN_AGE + " e " + MAX_AGE + ".";

    public static final String FIRST_NAME_FORBIDDEN_CHARACTERS = "Il campo Nome" + FORBIDDEN_SUFFIX;
    public static final String LAST_NAME_FORBIDDEN_CHARACTERS = "Il campo Cognome" + FORBIDDEN_SUFFIX;
    public static final String ADDRESS_FORBIDDEN_CHARACTERS = "Il campo Indirizzo" + FORBIDDEN_SUFFIX;
    public static final String PHONE_FORBIDDEN_CHARACTERS = "Il campo Telefono" + FORBIDDEN_SUFFIX;

    private PersonaConstraints() {
    }
}
