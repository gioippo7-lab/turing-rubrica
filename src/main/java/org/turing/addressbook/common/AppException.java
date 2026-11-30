package org.turing.addressbook.common;

import lombok.experimental.StandardException;

/**
 * Errore previsto dell'applicazione, con un messaggio in italiano pronto da mostrare all'utente
 * (es. dati non validi, file illeggibile, database non raggiungibile).
 * <p>
 * L'interfaccia grafica cattura solo questa classe: non ha bisogno di sapere da quale strato
 * arriva l'errore. Le eccezioni non previste (bug) restano {@link RuntimeException} normali e
 * finiscono nel gestore globale di {@code App}. Lombok genera i quattro costruttori standard.
 */
@StandardException
public class AppException extends RuntimeException {
}
