-- Rubrica - estensione 5: schema del database MySQL (8.0 o successivo).
-- Si può eseguire più volte senza perdere dati:
--   mysql -u root -p < schema_database.sql
-- oppure aprirlo ed eseguirlo in MySQL Workbench.

CREATE DATABASE IF NOT EXISTS turing_rubrica CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE turing_rubrica;

-- Una riga per persona; "id" conserva l'ordine della rubrica.
CREATE TABLE IF NOT EXISTS persone (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    nome      VARCHAR(255) NOT NULL,
    cognome   VARCHAR(255) NOT NULL,
    indirizzo VARCHAR(255) NOT NULL DEFAULT '',
    telefono  VARCHAR(255) NOT NULL DEFAULT '',
    eta       INT          NOT NULL,
    CONSTRAINT chk_persone_eta CHECK (eta BETWEEN 0 AND 150)
);

-- Utenti del login: la password non è mai salvata in chiaro, solo il suo hash bcrypt.
CREATE TABLE IF NOT EXISTS utenti (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL
);

-- Utente iniziale: admin / admin (hash bcrypt 2b, costo 12). Non viene reinserito se esiste già.
INSERT IGNORE INTO utenti (username, password_hash)
VALUES ('admin', '$2b$12$VSgAsvid9Lfd/5IXISLMGehcvgSs48Ju0lFYMH7aOJs/w9DlFYIVK');
