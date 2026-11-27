/**
 * Strato di persistenza: l'interfaccia {@code IPersonaRepository} e le sue
 * implementazioni intercambiabili (pattern Repository + Strategy):
 * {@code FolderPersonaRepository}, la cartella {@code informazioni} con un file per persona
 * (estensione 1, quella usata dall'applicazione), e {@code FilePersonaRepository}, il file unico
 * {@code informazioni.txt} della traccia base. Entrambe leggono con Scanner e scrivono con
 * PrintStream tramite {@code TextFiles}.
 */
package org.turing.addressbook.persistence;
