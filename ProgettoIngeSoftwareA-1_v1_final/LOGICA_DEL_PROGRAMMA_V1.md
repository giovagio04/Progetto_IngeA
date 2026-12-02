# Guida Completa alla Logica del Programma – Versione 1 (V1)

Questo documento spiega in modo dettagliato l'architettura, il flusso di esecuzione, le regole di dominio e il funzionamento di ogni classe della **Versione 1** del progetto di *Ingegneria del Software A* (Prof.ssa Marina Zanella, A.A. 2025-2026).

---

## 1. Obiettivo della Versione 1

La **Versione 1** costituisce il nucleo di configurazione (*back-end*) del sistema per l'organizzazione di iniziative ricreative/culturali.
In questa versione:
- **Unico attore previsto:** il **Configuratore** (non esistono né l'attore Fruitore, né le proposte in bacheca, che verranno introdotti rispettivamente nelle versioni V3 e V2).
- **Compiti del Configuratore in V1:**
  1. Effettuare il primo accesso con le credenziali predefinite (`config` / `config`) e registrare immediatamente le proprie **credenziali personali univoche**.
  2. Al primissimo avvio del sistema, fissare gli **8 Campi Base obbligatori** previsti dalla specifica (solo come metadati descrittivi: nome, significato, tipo e obbligatorietà), che una volta salvati diventano **profondamente immutabili** per tutta la vita dell'applicazione.
  3. Definire, modificare (obbligatorietà) o rimuovere i **Campi Comuni** (condivisi da tutte le categorie).
  4. Creare e rimuovere le **Categorie** di iniziative.
  5. Definire, modificare (obbligatorietà) o rimuovere i **Campi Specifici** associati a ciascuna categoria.
  6. Visualizzare in qualsiasi momento le categorie e tutti i campi (base, comuni e specifici).
  7. Mantenere tutti i dati in **forma persistente** tra un'esecuzione e la successiva tramite serializzazione su file (`dati_sistema.dat`).

---

## 2. Architettura del Sistema (Pattern MVC)

Per soddisfare il requisito non funzionale della consegna (*"progettare l'architettura interna in modo da ridurre gli effetti collaterali se in futuro il sistema di interazione testuale fosse sostituito da una GUI"*), il progetto è suddiviso in **4 package disaccoppiati**:

```
it.unibs.ing.iniziative
│
├── Main.java                          --> Entry-point: bootstrap, login e avvio
├── TestSuiteCompleta.java             --> Suite di collaudo automatico (16 test intensivi)
│
├── ui/ (View / Presentation Layer)
│   ├── MenuConfiguratore.java         --> Interfaccia a riga di comando (CLI)
│   ├── InputDati.java                 --> Acquisizione sicura dell'input da tastiera
│   └── MyMenu.java                    --> Gestione e stampa dei menu testuali
│
├── controller/ (Controller Layer)
│   └── ConfigurazioneController.java  --> Logica applicativa e coordinamento tra View e Model
│
├── model/ (Domain Model Layer)
│   ├── Utente.java                    --> Classe astratta per le credenziali utente
│   ├── Configuratore.java             --> Configuratore (con flag credenziali predefinite)
│   ├── GestoreUtenti.java             --> Autenticazione, unicità username e cambio credenziali
│   ├── RuoloCampoBase.java            --> Enum dei ruoli dei campi base previsti dalla specifica
│   ├── Campo.java                     --> Metadato di un campo (Base immutabile, Comune o Specifico)
│   ├── TipoCampo.java                 --> Enum dei tipi di dato (Stringa, Intero, Data, Ora, ecc.)
│   ├── ValidatoreNomeCampo.java       --> Interfaccia funzionale per validare collisioni esterne
│   ├── Categoria.java                 --> Categoria di iniziative e relativi campi specifici
│   └── ConfigurazioneSistema.java     --> Gestione dei campi globali (Campi Base e Campi Comuni)
│
└── storage/ (Persistence Layer)
    ├── DatiSistema.java               --> Contenitore radice (Root Aggregate) dello stato del sistema
    └── GestorePersistenza.java        --> Salvataggio e caricamento su file binario (dati_sistema.dat)
```

### Perché questa separazione è importante all'orale?
La classe `MenuConfiguratore` (View) **non modifica mai direttamente le liste del modello**, ma invoca i metodi di `ConfigurazioneController`. Se domani si volesse sostituire la console con una finestra grafica (JavaFX o Swing), basterebbe sostituire `MenuConfiguratore` lasciando invariati `controller`, `model` e `storage`.

---

## 3. Flusso di Esecuzione Passo-Passo

### Fase 1: Avvio e Caricamento Persistenza (`Main.java`)
1. All'avvio, `Main` invoca `GestorePersistenza.caricaDati()`.
2. Se il file `dati_sistema.dat` esiste, ricostruisce l'intero oggetto `DatiSistema` salvato nella sessione precedente.
3. Se il file non esiste (primo avvio assoluto), crea un nuovo `DatiSistema()` vergine, al cui interno:
   - `GestoreUtenti` contiene l'utenza predefinita di fabbrica `config` / `config` (con `usaCredenzialiPredefinite = true`).
   - `ConfigurazioneSistema` ha la lista dei campi base vuota (`campiBaseImpostati = false`) e la lista dei campi comuni vuota.
   - La lista delle categorie è vuota.

### Fase 2: Login e Primo Accesso del Configuratore
1. Il sistema chiede `Username` e `Password`.
2. Un nuovo configuratore accede digitando `config` / `config`.
3. Il sistema rileva `config.isUsaCredenzialiPredefinite() == true` e **obbliga** l'utente a scegliere subito un `Nuovo Username personale` e una `Nuova Password personale`.
4. `GestoreUtenti.cambiaCredenziali(...)` verifica che:
   - Il nuovo username non sia vuoto.
   - Il nuovo username non sia di nuovo `"config"`.
   - Il nuovo username non sia già usato da un altro configuratore registrato (controllo *case-insensitive*).
5. Viene creato un nuovo oggetto `Configuratore(nuovoUsername, nuovaPassword, false)` e salvato immediatamente su disco. L'utenza `config`/`config` resta disponibile in `GestoreUtenti` per permettere in futuro la registrazione di ulteriori configuratori autorizzati (Nota 4 della specifica).

### Fase 3: Fissaggio degli 8 Campi Base Obbligatori (Solo al Primissimo Avvio)
1. Subito dopo l'autenticazione del primo configuratore, `Main` controlla `if (!controller.isCampiBaseFissati())`.
2. Se i campi base non sono ancora stati fissati, viene eseguito `menu.eseguiCaricamentoCampiBaseAutomatico()`.
3. Il sistema definisce i **metadati** degli **8 campi base obbligatori** previsti dalla sezione *GENERALITÀ* della specifica (`RuoloCampoBase`), senza richiedere valori di evento (che competono invece alla compilazione delle proposte a partire dalla Versione 2):
   - **`Titolo` (`STRINGA`):** nome di fantasia (esplicativo) attribuito all'iniziativa.
   - **`Numero di partecipanti` (`INTERO`):** numero di persone da coinvolgere nell'iniziativa.
   - **`Termine ultimo di iscrizione` (`DATA` `gg/mm/aaaa`):** ultimo giorno utile per iscriversi (fino alle 23:59).
   - **`Luogo` (`STRINGA`):** indirizzo del luogo che ospiterà l'iniziativa o punto di ritrovo.
   - **`Data` (`DATA` `gg/mm/aaaa`):** data di svolgimento o di inizio dell'iniziativa.
   - **`Ora` (`ORA` `hh:mm`):** ora di ritrovo dei partecipanti.
   - **`Quota individuale` (`DECIMALE`):** spesa individuale (può essere nulla).
   - **`Data conclusiva` (`DATA` `gg/mm/aaaa`):** data di conclusione dell'iniziativa.
4. Ciascun campo base viene fissato come istanza **immutabile** (`immutabile = true`, `obbligatorio = true`): oltre alla lista non modificabile (`Collections.unmodifiableList`), anche ogni singolo oggetto `Campo` base solleva `UnsupportedOperationException` se si tenta di modificarne obbligatorietà o descrizione.
5. Il sistema mostra il riepilogo completo degli 8 campi base e salva subito lo stato su `dati_sistema.dat`.
6. **In tutti gli avvii successivi**, poiché `isCampiBaseFissati()` è `true`, la procedura iniziale viene saltata automaticamente.

### Fase 4: Menu Operativo del Configuratore (`MenuConfiguratore.java`)
Il configuratore accede al menu principale con 4 sezioni:
1. **Visualizza Campi Base (Immutabili):** mostra l'elenco dei campi base fissati al primo avvio.
2. **Gestisci Campi Comuni:** sottomenu per visualizzare, aggiungere, rimuovere o cambiare l'obbligatorietà dei campi comuni.
3. **Gestisci Categorie e Campi Specifici:** sottomenu per visualizzare le categorie, crearne di nuove (con possibilità di inserire contestualmente i campi specifici), rimuovere una categoria (eliminando a cascata i suoi campi specifici), oppure aggiungere/rimuovere/modificare campi specifici di una categoria esistente.
4. **Visualizza Configurazione Completa:** stampa il riepilogo generale di Campi Base, Campi Comuni e, per ogni Categoria registrata, la scheda completa di tutti i suoi campi (Base + Comuni + Specifici).

Ogni singola modifica effettuata nei menu viene salvata immediatamente su disco tramite `salvaStatoPersistente()`, oltre al salvataggio finale all'uscita (`0 - Esci`).

---

## 4. Regole di Dominio e Vincoli di Unicità

La specifica stabilisce che:
> *"Ciascuna categoria è dotata di un nome che la individua univocamente."*
> *"Relativamente a ogni singola categoria, ogni campo è dotato di un nome che lo individua univocamente."*
> *"Fissare i campi comuni [...] può indifferentemente precedere o seguire la creazione di categorie."*

Per garantire matematicamente questi vincoli in qualunque ordine il configuratore operi:
1. **Unicità delle Categorie:** non possono esistere due categorie con lo stesso nome (confronto *case-insensitive*).
2. **Aggiunta di un Campo Comune:** un nuovo campo comune viene **rifiutato** se il suo nome coincide (case-insensitive) con:
   - uno dei **Campi Base**;
   - un altro **Campo Comune** già presente;
   - un **Campo Specifico** già presente in una qualsiasi **Categoria esistente** (`haCampoSpecificoInQualcheCategoria`).
3. **Aggiunta di un Campo Specifico a una Categoria `C`:** viene **rifiutato** (anche in caso di chiamata diretta su `Categoria`, tramite `ValidatoreNomeCampo`) se il suo nome coincide con:
   - uno dei **Campi Base**;
   - uno dei **Campi Comuni**;
   - un altro **Campo Specifico** già presente nella **stessa categoria `C`**.
   - *Nota importante:* Due categorie diverse (es. `"Sport"` e `"Arte"`) **possono** avere entrambe un campo specifico con lo stesso nome (es. `"Guida"`), poiché l'unicità è relativa a ogni singola categoria.
4. **Scelta progettuale aggiuntiva documentata (Nota 10, pag. 24 del PDF):** il sistema mantiene disgiunti i nomi delle **Categorie** dai nomi dei **Campi** (base, comuni e specifici), evitando qualsiasi ambiguità nei riepiloghi e nelle estensioni successive (es. parser batch e interrogazioni).

---

## 5. Design by Contract (Precondizioni, Postcondizioni, Invarianti)

La consegna evidenzia nei Requisiti Non Funzionali:
> *"Requisito non prescrittivo ma importante in sede di valutazione è l’impiego di precondizioni, postcondizioni e invarianti di classe entro il codice Java."*

Tutte le classi del modello e dello storage implementano il **Design by Contract** tramite:
- Annotazioni Javadoc formali (`@inv`, `@pre`, `@post`) coerenti con il comportamento effettivo dei metodi.
- Metodo pubblico `checkInvariant()` su ogni classe di dominio (`Campo`, `Categoria`, `ConfigurazioneSistema`, `Utente`, `GestoreUtenti`, `DatiSistema`).
- Istruzioni `assert` di Java all'inizio e alla fine dei metodi mutatori.

| Classe | Invariante di Classe (`checkInvariant()`) |
| :--- | :--- |
| **`Campo`** | `nome != null && !nome.trim().isEmpty() && tipo != null && descrizione != null` |
| **`Categoria`** | `nome` non vuoto, `campiSpecifici` non nullo, nessun campo nullo o invalido, nessun nome duplicato (case-insensitive) in `campiSpecifici`. |
| **`ConfigurazioneSistema`** | Liste non nulle; se `campiBaseImpostati == true` contiene esattamente gli 8 campi corrispondenti ai ruoli previsti in `RuoloCampoBase` con i rispettivi tipi, tutti obbligatori e immutabili (se non fissati la lista è vuota); nessuna collisione di nome tra `campiBase` e `campiComuni` né duplicati interni. |
| **`Utente` / `Configuratore`** | `username` non nullo/vuoto e `password` non nulla/vuota. |
| **`GestoreUtenti`** | Mappa `utenti` non nulla e non vuota; ogni chiave coincide con `utente.getUsername().toLowerCase()`. |
| **`DatiSistema`** | `gestoreUtenti`, `configurazioneSistema` e `categorie` validi; nessun duplicato tra le categorie; nessun campo specifico di alcuna categoria collide con i campi globali (base o comuni) o con i nomi di categoria. |

---

## 6. Come Compilare ed Eseguire

Dalla cartella radice `ProgettoIngeSoftwareA-1_v1_final`:

### Compilazione:
```powershell
$files = Get-ChildItem -Path "gestione_iniziative_v1\src\main\java" -Recurse -Filter *.java | Select-Object -ExpandProperty FullName
javac -encoding UTF-8 -cp "lib\kibofplib-1.0.jar" -d "gestione_iniziative_v1\out" $files
```

### Esecuzione dell'Applicazione (`Main` o JAR eseguibile):
```powershell
java -ea -jar GestioneIniziative_V1.jar
# oppure da classi compilate:
java -ea -cp "gestione_iniziative_v1\out;lib\kibofplib-1.0.jar" it.unibs.ing.iniziative.Main
```

### Esecuzione della Suite di Test (`TestSuiteCompleta` con asserzioni DBC attive `-ea`):
```powershell
java -ea -cp "gestione_iniziative_v1\out;lib\kibofplib-1.0.jar" it.unibs.ing.iniziative.TestSuiteCompleta
```
