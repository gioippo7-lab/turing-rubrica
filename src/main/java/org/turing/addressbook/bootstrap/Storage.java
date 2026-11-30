package org.turing.addressbook.bootstrap;

import lombok.NonNull;
import org.turing.addressbook.persistence.IPersonaRepository;
import org.turing.addressbook.persistence.IUtenteRepository;
import org.turing.addressbook.persistence.PersistenceException;
import org.turing.addressbook.persistence.file.FileUtenteRepository;
import org.turing.addressbook.persistence.file.FolderPersonaRepository;
import org.turing.addressbook.persistence.jdbc.DatabaseConfig;
import org.turing.addressbook.persistence.jdbc.JdbcPersonaRepository;
import org.turing.addressbook.persistence.jdbc.JdbcUtenteRepository;
import org.turing.addressbook.ui.startup.StorageType;

/**
 * I due repository scelti all'avvio. Le factory sono l'unico punto che conosce le implementazioni
 * concrete (pattern Strategy): il resto dell'applicazione vede solo le interfacce.
 */
public record Storage(@NonNull IUtenteRepository users, @NonNull IPersonaRepository personas) {

    /**
     * I repository per la scelta fatta all'avvio.
     *
     * @throws PersistenceException se le credenziali del database mancano o non sono valide
     */
    public static Storage of(@NonNull StorageType type, @NonNull AppPaths paths) {
        return switch (type) {
            case FOLDER -> folder(paths);
            case DATABASE -> database(DatabaseConfig.read(paths.databaseCredentialsFile()));
        };
    }

    /** Estensioni 1 e 2: cartella {@code informazioni} e {@code utenti.txt} accanto al jar. */
    public static Storage folder(@NonNull AppPaths paths) {
        return new Storage(new FileUtenteRepository(paths.usersFile().toFile()),
                new FolderPersonaRepository(paths.dataFolder().toFile()));
    }

    /** Estensione 5: tabelle {@code utenti} e {@code persone} di MySQL. */
    public static Storage database(@NonNull DatabaseConfig config) {
        return new Storage(new JdbcUtenteRepository(config), new JdbcPersonaRepository(config));
    }
}
