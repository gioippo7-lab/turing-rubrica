package org.turing.addressbook.service.auth;

import at.favre.lib.crypto.bcrypt.BCrypt;
import lombok.NonNull;

/**
 * Hash delle password con l'algoritmo bcrypt (libreria {@code at.favre.lib:bcrypt}), con un sale
 * casuale diverso per ogni password. Formato standard: {@code $2b$costo$sale+hash}, per esempio
 * {@code $2b$12$...} (60 caratteri, che non contengono mai il {@code ;} usato in utenti.txt).
 * <p>
 * bcrypt usa al massimo 72 byte di password (in UTF-8): una password più lunga non viene
 * accorciata in silenzio, ma rifiutata.
 */
public final class PasswordHasher {

    /** Ogni +1 raddoppia il tempo: 12 vale circa un quarto di secondo per verifica. */
    public static final int DEFAULT_COST = 12;
    /** Il costo più basso ammesso da bcrypt: per i test, che così restano veloci. */
    public static final int MIN_COST = BCrypt.MIN_COST;
    /** Lunghezza massima della password in byte UTF-8. */
    public static final int MAX_PASSWORD_BYTES = 72;

    private static final BCrypt.Version VERSION = BCrypt.Version.VERSION_2B;

    private final int cost;

    public PasswordHasher() {
        this(DEFAULT_COST);
    }

    public PasswordHasher(int cost) {
        if (cost < BCrypt.MIN_COST || cost > BCrypt.MAX_COST) {
            throw new IllegalArgumentException(
                    "Il costo deve essere tra " + BCrypt.MIN_COST + " e " + BCrypt.MAX_COST + ": " + cost);
        }
        this.cost = cost;
    }

    /**
     * Non modifica {@code password}: azzerarla dopo l'uso spetta al chiamante.
     *
     * @throws IllegalArgumentException se la password supera {@value #MAX_PASSWORD_BYTES} byte in UTF-8
     */
    public String hash(@NonNull char[] password) {
        return BCrypt.with(VERSION).hashToString(cost, password);
    }

    /**
     * Il costo e il sale si leggono dall'hash salvato; il confronto finale è a tempo costante.
     *
     * @return true solo se {@code password} corrisponde all'hash; false anche se l'hash è malformato
     *         o la password è troppo lunga per bcrypt
     */
    public boolean verify(@NonNull char[] password, @NonNull String storedHash) {
        try {
            return BCrypt.verifyer(VERSION).verify(password, storedHash).verified;
        } catch (IllegalArgumentException invalid) { // hash vuoto, costo fuori intervallo, password > 72 byte
            return false;
        }
    }
}
