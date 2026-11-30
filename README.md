# turing-rubrica

Progetto di Rubrica per iter di Turing.

Rubrica telefonica in Java (17 o successivo) + Swing, con quattro estensioni facoltative della traccia:

- **estensione 1:** le persone sono salvate nella cartella `informazioni`, un file per persona;
- **estensione 2:** all'avvio si entra con utente e password (finestra di login);
- **estensione 3:** in ogni finestra i bottoni stanno in una toolbar in alto, con icone, al posto
  della pulsantiera in basso;
- **estensione 5:** in alternativa alla cartella, persone e utenti possono stare in un database
  MySQL (via JDBC); all'avvio si sceglie quale usare.

## Requisiti

- JDK 17 o successivo (`java -version` e `javac -version` devono riportare almeno 17). Anche compilando
  con una JDK più recente, il bytecode resta per Java 17 (`maven.compiler.release`).
- Maven 3.9 o successivo (`mvn -v`)
- Solo per l'estensione 5: MySQL 8.0 o successivo
- IDE: plugin Lombok attivo (in IntelliJ IDEA è incluso; con Eclipse va installato da
  [projectlombok.org](https://projectlombok.org/setup/eclipse)). Da Maven non serve nulla.

## Librerie

| Libreria | Uso | Nel jar? |
|---|---|---|
| [Lombok](https://projectlombok.org) 1.18.48 | getter, costruttori, `equals`/`hashCode`/`toString` e i metodi `with...` di `Persona` (immutabile) generati a compilazione | no (`provided`) |
| [Hibernate Validator](https://hibernate.org/validator/) 9.2 (Jakarta Validation 3.1) | regole di validità di `Persona` tramite annotazioni (`@NotBlank`, `@Pattern`, `@Min`, `@Max`) | sì |
| [bcrypt](https://github.com/patrickfav/bcrypt) 0.10.2 (`at.favre.lib`) | hash delle password del login con l'algoritmo bcrypt | sì |
| [Ikonli](https://kordamp.org/ikonli/) 12.4.0 (`ikonli-swing` + `ikonli-materialdesign2-pack`) | icone vettoriali delle toolbar, dal font [Material Design Icons](https://pictogrammers.com/library/mdi/) | sì |
| [MySQL Connector/J](https://dev.mysql.com/doc/connector-j/en/) 9.7.0 | driver JDBC di MySQL (estensione 5); la 9.x funziona con MySQL 8.0 e successivi, dalla 26.x servirebbe MySQL 8.4+ | sì |
| JUnit 6 | test | no |
| [H2](https://h2database.com) 2.5 | database in memoria, in modalità MySQL, per testare i repository JDBC e `schema_database.sql` senza un server | no |

## Comandi

| Obiettivo | Comando |
|---|---|
| Compilare ed eseguire i test | `mvn verify` |
| Creare `target/Rubrica.jar` e lo zip di consegna `target/Rubrica-dist.zip` | `mvn package` |
| Avviare l'applicazione | `java -jar target/Rubrica.jar` (oppure doppio click sul jar) |
| Avviare con i dati in un'altra cartella | `java -Drubrica.dir=C:\prova -jar target/Rubrica.jar` |

I test della GUI vengono saltati automaticamente se non c'è un display
(per eseguirli su Linux senza schermo: `xvfb-run mvn verify`).

## Uso

- All'avvio una prima finestra chiede **dove sono i dati**: **Cartella** (cartella `informazioni`
  e `utenti.txt`, estensioni 1 e 2) oppure **Database** (MySQL, estensione 5). La scelta vale fino
  alla chiusura e compare nel titolo della finestra principale (`Rubrica - Cartella` /
  `Rubrica - Database`). Chiudendo la finestra di scelta l'applicazione termina.
- In ogni finestra i bottoni sono nella **toolbar** in alto, con testo e icona (estensione 3).
- All'avvio compare solo la finestra di **login** (campi Utente e Password, bottone **LOGIN**;
  Invio = LOGIN).
  Al primo avvio l'utente è **`admin`** con password **`admin`**.
- Con dati errati compare `Login errato`, la password viene cancellata e si può riprovare; la
  finestra principale non si apre. Chiudendo la finestra di login l'applicazione termina.
- La finestra principale mostra una riga per persona con Nome, Cognome e Telefono.
- **Nuovo** apre l'editor con i campi vuoti; **Salva** aggiunge la persona, **Annulla** chiude senza salvare.
- **Modifica** apre l'editor con i dati della persona selezionata; lo stesso fa il doppio click
  su una riga.
- **Elimina** chiede conferma (`Eliminare la persona NOME COGNOME?`) e con **Sì** rimuove la persona.
- Senza una riga selezionata, Modifica ed Elimina mostrano un messaggio che chiede di selezionarne una.
- Scorciatoie della finestra principale: **Ctrl+N** = Nuovo, **Ctrl+E** = Modifica, **Canc** = Elimina
  (su macOS Cmd al posto di Ctrl); passando il mouse sui bottoni il tooltip le ricorda.
- Nell'editor Invio = Salva ed Esc = Annulla; se i dati non sono validi compaiono gli errori e
  l'editor resta aperto.
- Ogni modifica viene salvata subito nella cartella `informazioni` o nel database, secondo la scelta iniziale.

## Struttura

```
src/main/java/org/turing/addressbook/
├── Launcher.java     punto di ingresso del jar, compilato per Java 8: se la Java installata è più
│                     vecchia della 17 mostra un messaggio d'errore, altrimenti avvia App
├── App.java          composition root: ordine dell'avvio (scelta dei dati → login → finestra principale)
│                     e collegamento degli strati, sull'EDT
├── bootstrap/        AppPaths (posizione di informazioni, utenti.txt e credenziali_database.properties,
│                     accanto a Rubrica.jar), Storage (sceglie i repository concreti per Cartella o
│                     Database), UiDefaults (aspetto grafico e bottoni Sì/No in italiano)
├── common/           AppException: base degli errori previsti, con il messaggio per l'utente
│                     (la UI cattura solo questa)
├── model/
│   ├── persona/      Persona (immutabile) con le annotazioni Jakarta Validation,
│   │                 PersonaConstraints (limiti e messaggi dei vincoli),
│   │                 PersonaValidator (li verifica con Hibernate Validator)
│   └── auth/         Utente (username + hash della password)
├── persistence/      il contratto: IPersonaRepository, IUtenteRepository (con describeLocation per i
│   │                 messaggi e getLoadWarning per i file ignorati), PersistenceException
│   ├── file/         FolderPersonaRepository (cartella informazioni), FilePersonaRepository (file unico
│   │                 informazioni.txt, alternativa), FileUtenteRepository (utenti.txt),
│   │                 PersonaFormat (formato della riga), TextFiles (lettura/scrittura sicura)
│   └── jdbc/         estensione 5: JdbcPersonaRepository + JdbcUtenteRepository (MySQL),
│                     DatabaseConfig (credenziali), SqlErrors (messaggi d'errore), Transactions
├── service/
│   ├── persona/      IPersonaService + PersonaService: lista persone, salvataggio, notifiche;
│   │                 ValidationException
│   └── auth/         IAuthService + AuthService (login), PasswordHasher (hash bcrypt)
└── ui/
    ├── main/         IMainView + MainFrame (finestra principale), MainPresenter (logica dei bottoni),
    │                 PersonaTableModel (tabella)
    ├── editor/       PersonaEditorDialog + PersonaForm (editor persona)
    ├── login/        ILoginView + LoginDialog (finestra di login), LoginPresenter (logica di LOGIN)
    ├── startup/      StorageChooser + StorageType (scelta Cartella / Database all'avvio)
    └── common/       Toolbars (comandi come Action con icona, toolbar e scorciatoie)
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
  file unico basta cambiare in `Storage.folder` la riga che crea il repository (`FilePersonaRepository`).

### Utenti (`utenti.txt`)

Accanto alla cartella `informazioni` c'è `utenti.txt`, una riga per utente:

```
admin;$2b$12$<sale e hash, 53 caratteri>
```

- La password non è mai salvata in chiaro: c'è solo il suo hash **bcrypt** (versione `2b`,
  costo 12, sale casuale), nel formato standard leggibile anche da altri strumenti.
- bcrypt considera al massimo 72 byte di password (in UTF-8): una password più lunga viene
  rifiutata, non accorciata.
- Se `utenti.txt` non esiste (o è vuoto) viene creato con l'utente `admin` / `admin`.
- Non c'è una gestione degli utenti: per ripristinare `admin` / `admin` basta cancellare `utenti.txt`.
- Se il file contiene una riga non valida compare un errore e la rubrica non si apre: il file
  non viene mai sovrascritto, così un `utenti.txt` rovinato non ridiventa `admin` / `admin`.
- La verifica della password dura circa un quarto di secondo (è voluto: rende lenti i tentativi a
  forza bruta); intanto il cursore mostra l'attesa.
- Un `utenti.txt` creato da una versione precedente (hash `pbkdf2_sha256$...`) non è più valido:
  va cancellato, e al prossimo avvio viene ricreato `admin` / `admin` con bcrypt.

### Database MySQL (estensione 5)

Scegliendo **Database** all'avvio, persone e utenti stanno nelle tabelle `persone` e `utenti` dello
schema `turing_rubrica`. Lo schema si crea **solo** con lo script `schema_database.sql`
(in `src/dist/`, e nello zip di consegna): l'applicazione non crea né modifica tabelle.

1. Eseguire lo script sul proprio MySQL (8.0 o successivo), da terminale
   `mysql -u root -p < schema_database.sql` oppure aprendolo in MySQL Workbench. Si può rilanciare
   senza perdere dati: crea lo schema `turing_rubrica`, le due tabelle e l'utente `admin` / `admin`
   (solo se non esiste già).
2. Mettere accanto a `Rubrica.jar` il file `credenziali_database.properties` con i dati di accesso
   (le chiavi sono quelle della traccia; `database` è facoltativa):

   ```properties
   username=root
   password=root
   ip-server-mysql=localhost
   porta=3306
   database=turing_rubrica
   ```

   Nella password il carattere `\` va scritto `\\`. Il file reale non va su git (è in `.gitignore`);
   quello consegnato è `src/dist/credenziali_database.properties`. Per avviare dall'IDE basta una
   copia nella cartella del progetto.

- Le persone sono lette in ordine di `id`. Ogni salvataggio riscrive tutta la tabella in
  un'unica transazione (cancella e reinserisce): o riesce tutto, o il database resta com'era.
  Stesso contratto dei repository su file, così il resto dell'applicazione non cambia.
- Solo `PreparedStatement` con parametri `?`: i valori inseriti dall'utente non entrano mai nel testo SQL.
- Le password degli utenti sono hash bcrypt, come in `utenti.txt`. Se la tabella `utenti` è vuota,
  al primo avvio viene creato `admin` / `admin`.
- Se la connessione non riesce (server spento, credenziali errate, schema mancante, file delle
  credenziali assente) compare un messaggio che dice cosa controllare e la rubrica non si apre.
  Il collegamento rinuncia dopo 5 secondi.
- La password del database non compare mai nei messaggi né nei log.
- Cartella e database sono indipendenti: scegliendo l'uno non si importano i dati dell'altro.

## Consegna

1. `mvn clean package` → `target/Rubrica.jar` (contiene già tutte le librerie: Hibernate Validator, bcrypt, Ikonli,
   driver MySQL; basta una JVM) e `target/Rubrica-dist.zip`, lo zip da consegnare per l'estensione 5 con
   `Rubrica.jar`, `schema_database.sql` e `credenziali_database.properties`.
2. Copiare `Rubrica.jar` in una cartella qualsiasi: la cartella `informazioni` verrà creata lì accanto.
3. Sul computer di destinazione serve **Java 17 o successivo** (`java -version`); va bene anche 21 o 25.
   Con una Java più vecchia (anche la 8) compare il messaggio "Rubrica richiede Java 17 o successivo",
   con la versione trovata e la sua cartella, e l'applicazione si chiude.
4. Se il doppio click non apre nulla, il file `.jar` non è associato a Java: avviare con
   `java -jar Rubrica.jar` oppure riassociare i `.jar` a `javaw.exe`.

Checklist manuale con il doppio click su `Rubrica.jar` (non dall'IDE):

| # | Prova | Atteso |
|---|---|---|
| E5 | avvio | prima finestra con la scelta Cartella / Database; chiudendola l'applicazione termina |
| E5 | Database, con `schema_database.sql` eseguito e credenziali giuste | login con `admin` / `admin`, titolo `Rubrica - Database`; Nuovo, Modifica ed Elimina si vedono nella tabella `persone` |
| E5 | Database, con MySQL spento o password errata nelle credenziali | messaggio che dice cosa controllare, la rubrica non si apre |
| E5 | Database, chiudo e riapro | i dati sono ancora tutti lì |
| E2 | primo avvio | si apre solo la finestra di login; `utenti.txt` creato con `admin` e l'hash (non la password) |
| E2 | login con password sbagliata | `Login errato`, password cancellata, la finestra principale non si apre |
| E2 | chiudo la finestra di login | l'applicazione termina |
| E2 | login con `admin` / `admin` | si apre la finestra principale |
| E3 | guardo login, finestra principale ed editor | bottoni con icona nella toolbar in alto, nessun bottone in basso |
| E3 | Ctrl+N, Ctrl+E senza selezione, Canc su una riga | editor vuoto / avviso di selezione / conferma di eliminazione |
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
| 6 | stessa prova su un altro computer con Java ≥ 17 | tutto come sopra |
