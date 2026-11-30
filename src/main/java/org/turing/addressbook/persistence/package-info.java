/**
 * Strato di persistenza: l'interfaccia {@code IPersonaRepository} e le sue
 * implementazioni intercambiabili (pattern Repository + Strategy):
 * {@code FolderPersonaRepository}, la cartella {@code informazioni} con un file per persona
 * (estensione 1, quella usata dall'applicazione), e {@code FilePersonaRepository}, il file unico
 * {@code informazioni.txt} della traccia base. Entrambe leggono con Scanner e scrivono con
 * PrintStream tramite {@code TextFiles}.
 * <p>
 * Estensione 5: {@code JdbcPersonaRepository} e {@code JdbcUtenteRepository} salvano persone e utenti
 * su MySQL via JDBC, con le credenziali di {@code DatabaseConfig}. Quale famiglia usare
 * ({@code StorageType}: cartella o database) si sceglie all'avvio.
 */
package org.turing.addressbook.persistence;
