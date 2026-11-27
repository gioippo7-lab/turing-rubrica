# turing-rubrica

Progetto di Rubrica per iter di Turing.

Rubrica telefonica in Java 21 + Swing. Le persone sono salvate nella cartella `informazioni`,
un file per persona (estensione 1 della traccia). Le altre estensioni facoltative (login, toolbar,
MySQL via JDBC) non sono implementate.

## Requisiti

- JDK 21 (`java -version` e `javac -version` devono riportare 21)
- Maven 3.9 o successivo (`mvn -v`)
- IDE: plugin Lombok attivo (in IntelliJ IDEA è incluso; con Eclipse va installato da
  [projectlombok.org](https://projectlombok.org/setup/eclipse)). Da Maven non serve nulla.

## Librerie

| Libreria | Uso | Nel jar? |
|---|---|---|
| [Lombok](https://projectlombok.org) 1.18.48 | getter, setter, costruttori, `equals`/`hashCode`/`toString` generati a compilazione | no (`provided`) |
| [Hibernate Validator](https://hibernate.org/validator/) 9.2 (Jakarta Validation 3.1) | regole di validità di `Persona` tramite annotazioni (`@NotBlank`, `@Pattern`, `@Min`, `@Max`) | sì |
| JUnit 6 | test | no |

## Comandi

| Obiettivo | Comando |
|---|---|
| Compilare ed eseguire i test | `mvn verify` |
| Creare `target/Rubrica.jar` | `mvn package` |
| Avviare l'applicazione | `java -jar target/Rubrica.jar` (oppure doppio click sul jar) |
| Avviare con i dati in un'altra cartella | `java -Drubrica.dir=C:\prova -jar target/Rubrica.jar` |

I test della GUI vengono saltati automaticamente se non c'è un display
(per eseguirli su Linux senza schermo: `xvfb-run mvn verify`).

## Uso

- La finestra principale mostra una riga per persona con Nome, Cognome e Telefono.
- **Nuovo** apre l'editor con i campi vuoti; **Salva** aggiunge la persona, **Annulla** chiude senza salvare.
- **Modifica** apre l'editor con i dati della persona selezionata; lo stesso fa il doppio click
  su una riga.
- **Elimina** chiede conferma (`Eliminare la persona NOME COGNOME?`) e con **Sì** rimuove la persona.
- Senza una riga selezionata, Modifica ed Elimina mostrano un messaggio che chiede di selezionarne una.
- Nell'editor Invio = Salva ed Esc = Annulla; se i dati non sono validi compaiono gli errori e
  l'editor resta aperto.
- Ogni modifica viene salvata subito nella cartella `informazioni`.

## Struttura

```
src/main/java/org/turing/addressbook/
├── App.java          composition root: crea e collega gli strati, carica i dati, avvia la GUI sull'EDT
├── AppPaths.java     posizione della cartella informazioni (accanto a Rubrica.jar)
├── constraints/      PersonaConstraints: limiti e messaggi dei vincoli
├── model/            Persona con le annotazioni Jakarta Validation
├── validation/       PersonaValidator: verifica i vincoli con Hibernate Validator
├── persistence/      IPersonaRepository; FolderPersonaRepository (cartella, usato dall'app),
│                     FilePersonaRepository (file unico informazioni.txt, alternativa);
│                     PersonaFormat (formato della riga), TextFiles (lettura/scrittura sicura)
├── service/          IPersonaService + PersonaService: lista persone, salvataggio, notifiche
└── ui/               IMainView + MainFrame (finestra principale), MainPresenter (logica dei bottoni),
                      PersonaTableModel (tabella), PersonaEditorDialog + PersonaForm (editor)
```

## Convenzioni

- Identificatori del codice (package, classi, metodi, variabili, test) in inglese.
- Le interfacce hanno il prefisso `I` (`IPersonaRepository`, `IPersonaService`, `IMainView`).
- Eccezione: `Persona` (`nome`, `cognome`, `indirizzo`, `telefono`, `eta`) e `Utente`
  mantengono i nomi richiesti dalla traccia.
- Testi dell'interfaccia e messaggi all'utente in italiano.

## Dati

La cartella `informazioni` viene creata al primo salvataggio nella cartella in cui si trova
`Rubrica.jar` (oppure nella cartella di lavoro quando si avvia dall'IDE, o in quella indicata con
`-Drubrica.dir`). Contiene un file per persona, `Persona1.txt`, `Persona2.txt`, ..., nell'ordine
della tabella. Ogni file ha una riga nel formato della traccia:

```
Steve;Jobs;via Cupertino 13;0612344;56
```

- Il nome del file dipende dalla posizione, non da nome e cognome: gli omonimi (anche identici)
  hanno file diversi. Dopo un'eliminazione i file vengono rinumerati e l'ultimo viene cancellato.
- I file si leggono in ordine numerico (`Persona2.txt` prima di `Persona10.txt`). Gli altri file
  della cartella (es. `note.txt`) vengono ignorati e non vengono mai toccati.
- I file sono in UTF-8 (un eventuale BOM iniziale viene ignorato); le righe vuote sono saltate.
- I file malformati (vuoti, con più di una persona, con un numero di campi diverso da 5 o l'età
  non numerica) vengono scartati e all'avvio un messaggio dice quanti sono.
- Se la cartella non esiste la rubrica parte vuota; se un file non si può leggere (es. non è UTF-8)
  compare un errore e la rubrica non si apre, per non sovrascrivere i dati al primo salvataggio.
- Ogni file viene scritto su `PersonaN.txt.tmp` e poi sostituito in un'unica operazione. I file in
  più vengono cancellati solo dopo aver scritto tutti gli altri: un'interruzione non fa perdere persone.
- Un eventuale `informazioni.txt` della versione base non viene letto né importato. Per tornare al
  file unico basta cambiare in `App` la riga che crea il repository (`FilePersonaRepository`).

## Consegna

1. `mvn clean package` → `target/Rubrica.jar` (contiene già Hibernate Validator; basta una JVM).
2. Copiare `Rubrica.jar` in una cartella qualsiasi: la cartella `informazioni` verrà creata lì accanto.
3. Sul computer di destinazione serve **Java 21 o successivo** (`java -version`). Con una versione
   precedente il jar non parte (`UnsupportedClassVersionError`).
4. Se il doppio click non apre nulla, il file `.jar` non è associato a Java: avviare con
   `java -jar Rubrica.jar` oppure riassociare i `.jar` a `javaw.exe`.

Checklist manuale con il doppio click su `Rubrica.jar` (non dall'IDE):

| # | Prova | Atteso |
|---|---|---|
| — | primo avvio senza la cartella `informazioni` | rubrica vuota, nessun errore |
| — | Modifica / Elimina senza selezione | `Per modificare è necessario prima selezionare una persona.` / `Per eliminare è necessario prima selezionare una persona.` |
| 1 | Nuovo → compilo → Salva | la persona compare in tabella (Nome, Cognome, Telefono) |
| 2 | seleziono → Modifica | l'editor mostra tutti i dati della persona |
| 3 | 3 persone, elimino quella in mezzo, modifico l'ultima | conferma `Eliminare la persona NOME COGNOME?`; No non elimina, Sì sì; la modifica va sulla persona giusta |
| — | Annulla nell'editor | nessuna modifica |
| — | età non numerica → Salva | messaggio di errore, l'editor resta aperto |
| 4 | chiudo e riapro | i dati sono ancora tutti lì |
| 5 | apro la cartella `informazioni` | un `PersonaN.txt` per persona, nell'ordine della tabella, con `nome;cognome;indirizzo;telefono;eta` |
| E1 | due omonimi, poi elimino il primo | due file distinti; dopo l'eliminazione resta solo `Persona1.txt` |
| 6 | stessa prova su un altro computer con Java ≥ 21 | tutto come sopra |
