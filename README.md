# turing-rubrica

Progetto di Rubrica per iter di Turing.

Rubrica telefonica in Java 21 + Swing, con persistenza su file `informazioni.txt`
(estensioni facoltative: un file per persona, login, toolbar, MySQL via JDBC).

## Requisiti

- JDK 21 (`java -version` e `javac -version` devono riportare 21)
- Maven 3.9 o successivo (`mvn -v`)

## Comandi

| Obiettivo | Comando |
|---|---|
| Compilare ed eseguire i test | `mvn verify` |
| Creare `target/Rubrica.jar` | `mvn package` |
| Avviare l'applicazione | `java -jar target/Rubrica.jar` (oppure doppio click sul jar) |

I test della GUI vengono saltati automaticamente se non c'è un display
(per eseguirli su Linux senza schermo: `xvfb-run mvn verify`).

## Struttura

```
src/main/java/org/turing/addressbook/
├── App.java          composition root: crea e collega gli strati, avvia la GUI sull'EDT
├── model/            Persona (e Utente): dati e regole di validità
├── persistence/      PersonaRepository + implementazioni (file, cartella, JDBC)
├── service/          AddressBookService: lista persone, salvataggio, notifiche
└── ui/               MainFrame, PersonaEditorDialog, PersonaTableModel, presenter
```

## Convenzioni

- Identificatori del codice (package, classi, metodi, variabili, test) in inglese.
- Eccezione: `Persona` (`nome`, `cognome`, `indirizzo`, `telefono`, `eta`) e `Utente`
  mantengono i nomi richiesti dalla traccia.
- Testi dell'interfaccia e messaggi all'utente in italiano.

## Dati

Il file `informazioni.txt` viene creato nella cartella in cui si trova `Rubrica.jar`
(oppure nella cartella di lavoro quando si avvia dall'IDE). Formato, una persona per riga:

```
Steve;Jobs;via Cupertino 13;0612344;56
```
