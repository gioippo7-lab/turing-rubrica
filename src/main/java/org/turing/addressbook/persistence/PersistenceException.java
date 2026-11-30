package org.turing.addressbook.persistence;

import lombok.experimental.StandardException;
import org.turing.addressbook.common.AppException;

/**
 * Errore di lettura o scrittura dei dati. Il messaggio è in italiano perché viene mostrato
 * all'utente (vedi {@link AppException}). Lombok genera i quattro costruttori standard
 * ({@code ()}, {@code (String)}, {@code (Throwable)}, {@code (String, Throwable)}).
 */
@StandardException
public class PersistenceException extends AppException {
}
