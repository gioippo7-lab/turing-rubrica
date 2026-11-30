package org.turing.addressbook.persistence.file;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.turing.addressbook.model.persona.Persona;

/**
 * Conversione {@link Persona} &lt;-&gt; riga {@code nome;cognome;indirizzo;telefono;eta}
 * (es. {@code Steve;Jobs;via Cupertino 13;0612344;56}). È l'unico punto che conosce il formato.
 * <p>
 * Non valida i valori: legge quello che trova. Le regole di validità si applicano quando
 * l'utente salva dall'editor.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class PersonaFormat {

    public static final String SEPARATOR = ";";
    private static final int FIELD_COUNT = 5;

    public static String format(Persona p) {
        return String.join(SEPARATOR,
                p.getNome(), p.getCognome(), p.getIndirizzo(), p.getTelefono(), String.valueOf(p.getEta()));
    }

    /**
     * @throws IllegalArgumentException se la riga non ha 5 campi o l'età non è un numero intero
     */
    public static Persona parse(String line) {
        // limite -1: conserva i campi vuoti finali (es. "Mario;Rossi;;;30")
        String[] fields = line.split(SEPARATOR, -1);
        if (fields.length != FIELD_COUNT) {
            throw new IllegalArgumentException("Attesi " + FIELD_COUNT + " campi, trovati " + fields.length);
        }
        int eta = Integer.parseInt(fields[4].trim()); // NumberFormatException è una IllegalArgumentException
        return new Persona(fields[0].trim(), fields[1].trim(), fields[2].trim(), fields[3].trim(), eta);
    }
}
