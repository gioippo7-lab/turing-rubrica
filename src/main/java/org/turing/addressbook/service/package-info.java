/**
 * Strato logico, senza Swing.
 * <ul>
 *   <li>{@code IPersonaService} / {@code PersonaService}: mantiene la lista delle persone, applica le
 *       regole (validazione, salvataggio dopo ogni modifica) e notifica i cambiamenti alla UI
 *       (pattern Observer).</li>
 *   <li>{@code IAuthService} / {@code AuthService} (estensione 2): crea l'utente iniziale e verifica
 *       username e password; {@code PasswordHasher} calcola e verifica gli hash bcrypt.</li>
 * </ul>
 */
package org.turing.addressbook.service;
