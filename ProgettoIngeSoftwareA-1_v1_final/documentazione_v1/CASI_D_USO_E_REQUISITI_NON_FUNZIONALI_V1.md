# Documentazione di Progetto – Versione 1 (V1)
## Casi d'Uso (UML e Testuali), Requisiti Aggiuntivi e Requisiti Non Funzionali

> **Insegnamento:** Ingegneria del Software (9 CFU) – A.A. 2025-2026 (Prof.ssa Marina Zanella)  
> **Ambito:** Prima Parte del Progetto – **Solo Versione 1** (Nucleo di configurazione *back-end*: credenziali configuratori, campi base, campi comuni, categorie e campi specifici; **non** esistono ancora proposte, bacheca né fruitori).

---

## 1. Attori del Sistema (Versione 1)

| Attore | Tipologia | Ruolo nella Versione 1 |
| :--- | :--- | :--- |
| **Configuratore** | Primario (unico attore in V1) | Utente autorizzato a operare sul *back-end* dell'applicazione. Effettua il primo accesso con credenziali predefinite scegliendo subito le proprie credenziali personali univoche; al primo avvio assoluto riceve conferma e riepilogo dell'inizializzazione automatica dei campi base e configura/visualizza campi comuni, categorie e campi specifici. |

> **Nota di modellazione UML:** Il file system locale (`dati_sistema.dat`) non è modellato come attore secondario poiché la persistenza su memoria di massa fa parte dei confini interni dell'applicazione *stand-alone*. Inoltre, eventuali metodi interni di utilità/test non esposti nei menu CLI (come `fissaCampiBase(List<Campo>)` o il ramo di aggiornamento credenziali su utenze già personali in `GestoreUtenti.cambiaCredenziali`) appartengono al Diagramma delle Classi e non generano casi d'uso attore–sistema.

---

## 2. Diagramma UML dei Casi d'Uso – Versione 1

Il diagramma seguente (conforme a UML 2.5) è stato generato tramite **PlantUML + Kroki.io** (`casi_uso_v1.puml` → `casi_uso_v1.png` / `casi_uso_v1.svg`). Puoi modificarlo o riesportarlo gratuitamente in qualsiasi momento incollando `casi_uso_v1.puml` su `https://kroki.io` o `https://www.planttext.com`, oppure importando l'SVG su `https://app.diagrams.net` (draw.io).

![Diagramma UML dei Casi d'Uso - Versione 1](./casi_uso_v1.png)

### Sintesi delle relazioni `«extend»` nel diagramma
* **`UC2` estende `UC1`** (*Extension point: Primo accesso con credenziali predefinite*): si attiva automaticamente e obbligatoriamente se e solo se il configuratore si autentica con le credenziali predefinite (`config` / `config`).
* **`UC3` estende `UC1`** (*Extension point: Primo avvio assoluto del sistema*): si attiva una sola volta nell'intera vita operativa dell'applicazione, subito dopo l'autenticazione del primo configuratore, quando l'elenco dei campi base non risulta ancora fissato.
* **`UC8` estende `UC7`** (*Extension point: Inserimento contestuale campi specifici*): durante la creazione di una nuova categoria (`UC7`), il configuratore può facoltativamente aggiungere subito uno o più campi specifici, oltre a poter invocare `UC8` autonomamente in seguito su categorie già esistenti.

---

## 3. Requisiti Aggiuntivi e Scelte Implementative di V1 (Nota 4, Nota 10 pag. 21–24)

La specifica richiede (pag. 24 e pag. 28) di esplicitare i requisiti aggiuntivi e le scelte interpretative introdotte:

1. **RA1 – Credenziali predefinite uniche di installazione (Nota 4, pag. 22):** Si adotta l'interpretazione semplice ammessa dalla specifica: le credenziali predefinite per i nuovi configuratori autorizzati sono uniche e immutabili (`config` / `config`). L'utenza predefinita resta attiva per consentire la registrazione di più configuratori nel tempo; non è permesso scegliere `"config"` come username personale.
2. **RA2 – Tipizzazione e descrizione dei Campi (Nota 10, pag. 24):** A ciascun campo (base, comune o specifico) sono associati un **tipo di dato** (`STRINGA`, `INTERO`, `DATA`, `ORA`, `DECIMALE`, `BOOLEANO`, enum `TipoCampo`) e una **descrizione** (significato obbligatorio per i campi base, nota opzionale per campi comuni e specifici), così da predisporre la validazione sintattica delle proposte nella futura Versione 2 senza dover modificare la struttura di V1.
3. **RA3 – Metadati e immutabilità profonda degli 8 Campi Base:** Al primo avvio assoluto vengono fissati gli 8 campi base della sezione *GENERALITÀ* (`Titolo`, `Numero di partecipanti`, `Termine ultimo di iscrizione`, `Luogo`, `Data`, `Ora`, `Quota individuale`, `Data conclusiva`) esclusivamente come **metadati descrittivi** (senza valori di evento). Essi sono resi immutabili sia a livello di collezione sia a livello di singolo oggetto `Campo`.
4. **RA4 – Unicità *case-insensitive* e disgiunzione globale dei nomi:** Il controllo di unicità su username, nomi di categoria e nomi di campo è *case-insensitive* (es. `"Sport"` e `"sport"` coincidono) e ignora eventuali spazi iniziali/finali (`trim`). Inoltre, per evitare qualsiasi ambiguità semantica, i nomi delle categorie devono essere disgiunti dai nomi dei campi (base, comuni e specifici).
5. **RA5 – Persistenza immediata (*Auto-save*):** Oltre al salvataggio alla chiusura della sessione, ogni singola operazione di modifica dello stato viene salvata immediatamente su `dati_sistema.dat`, garantendo tolleranza a chiusure impreviste del terminale.

---

## 4. Specifica Testuale dei Casi d'Uso – Versione 1

### UC1 – Autenticazione al back-end
* **Attore primario:** Configuratore
* **Descrizione:** Il configuratore accede al *back-end* dell'applicazione inserendo le proprie credenziali.
* **Precondizioni:** L'applicazione è avviata e lo stato persistente (se esistente su disco) è stato caricato; se non esiste alcun file persistente, il sistema è inizializzato con la sola utenza predefinita (`config` / `config`).
* **Postcondizioni (Successo):** Il configuratore è autenticato con credenziali personali valide, i campi base risultano fissati e viene aperto il menu operativo del *back-end*.
* **Punti di estensione:**
  * *EP1 – Credenziali predefinite:* se `[utente autenticato con credenziali predefinite]` → esegue **UC2**.
  * *EP2 – Primo avvio assoluto:* se `[campi base non ancora fissati]` → esegue **UC3**.
* **Flusso principale:**
  1. Il sistema richiede l'inserimento di `Username` e `Password`.
  2. Il configuratore fornisce `Username` e `Password`.
  3. Il sistema verifica la corrispondenza delle credenziali rispetto al registro dei configuratori.
  4. *[Punto di estensione EP1: se le credenziali inserite sono quelle predefinite, il sistema attiva UC2]*.
  5. *[Punto di estensione EP2: se i campi base non sono ancora stati fissati, il sistema attiva UC3]*.
  6. Il sistema avvia la sessione operativa mostrando il Menu Configuratore.
* **Flussi alternativi:**
  * **3a. Credenziali errate o stringa vuota:**
    1. Il sistema segnala l'errore (*"Credenziali errate. Riprova."*) o richiede nuovamente il dato non vuoto.
    2. Il flusso riprende dal passo 1.

---

### UC2 – Scelta credenziali personali univoche (`«extend»` di UC1)
* **Attore primario:** Configuratore (al primo accesso)
* **Condizione di attivazione:** Il configuratore ha effettuato il login in `UC1` utilizzando le credenziali predefinite (`config` / `config`).
* **Precondizioni:** Sessione aperta tramite credenziali predefinite; l'accesso alle funzioni operative del *back-end* è bloccato.
* **Postcondizioni (Successo):** Un nuovo profilo `Configuratore` con credenziali personali univoche è registrato e salvato in modo persistente; l'utenza predefinita `config` / `config` rimane disponibile per eventuali futuri configuratori; la sessione prosegue sotto la nuova identità personale.
* **Flusso principale:**
  1. Il sistema avvisa il configuratore che per operare sul *back-end* deve scegliere immediatamente le proprie credenziali personali.
  2. Il sistema richiede `Nuovo Username personale` e `Nuova Password personale`.
  3. Il configuratore inserisce username e password desiderati.
  4. Il sistema verifica che il nuovo username non sia vuoto, non coincida con `"config"` e non sia già in uso (confronto *case-insensitive*) da un altro configuratore registrato.
  5. Il sistema crea il nuovo profilo personale, lo salva immediatamente in forma persistente e conferma la registrazione.
  6. Il controllo ritorna a `UC1` (passo 5).
* **Flussi alternativi:**
  * **4a. Username già in uso o coincidente con `"config"`:**
    1. Il sistema rifiuta la scelta segnalando che lo username non è disponibile o non è valido.
    2. Il flusso riprende dal passo 2 finché non vengono fornite credenziali valide.

---

### UC3 – Inizializzazione automatica dei Campi Base (`«extend»` di UC1)
* **Attore primario:** Configuratore (primo configuratore al primo avvio assoluto)
* **Condizione di attivazione:** In `UC1` (a valle dell'eventuale `UC2`), il sistema rileva che `isCampiBaseFissati() == false`.
* **Precondizioni:** Primo avvio assoluto dell'applicazione; l'elenco dei campi base è vuoto.
* **Postcondizioni (Successo):** Gli 8 campi base obbligatori previsti dalla specifica (`Titolo`, `Numero di partecipanti`, `Termine ultimo di iscrizione`, `Luogo`, `Data`, `Ora`, `Quota individuale`, `Data conclusiva`) sono fissati automaticamente dal sistema come immutabili e salvati in forma persistente. In tutti gli avvii futuri `UC3` non sarà più attivato.
* **Flusso principale:**
  1. Il sistema informa il configuratore dell'impostazione automatica iniziale dei campi base condivisi da tutte le categorie e della loro immutabilità.
  2. Il sistema fissa automaticamente gli 8 campi base obbligatori con nome, significato e tipo di dato previsti (`RuoloCampoBase`), marcandoli come immutabili (senza richiedere digitazione manuale).
  3. Il sistema salva immediatamente la configurazione su memoria di massa (`dati_sistema.dat`).
  4. Il sistema visualizza al configuratore il riepilogo completo degli 8 campi base fissati.
  5. Il controllo ritorna a `UC1` (passo 6).

---

### UC4 – Aggiunta Campo Comune
* **Attore primario:** Configuratore
* **Descrizione:** Il configuratore definisce un nuovo campo comune condiviso da tutte le categorie (operazione eseguibile sia prima sia dopo la creazione di categorie).
* **Precondizioni:** Il configuratore è autenticato con credenziali personali e i campi base sono fissati.
* **Postcondizioni (Successo):** Il nuovo campo comune è aggiunto all'elenco globale e salvato in forma persistente.
* **Postcondizioni (Fallimento):** Lo stato del sistema resta invariato.
* **Flusso principale:**
  1. Dal menu di gestione dei campi comuni, il configuratore seleziona *"Aggiungi nuovo campo comune"*.
  2. Il sistema richiede il nome del nuovo campo comune.
  3. Il configuratore inserisce il nome.
  4. Il sistema verifica che il nome non coincida (*case-insensitive*) con alcun campo base, campo comune esistente, campo specifico di qualsiasi categoria esistente o nome di categoria.
  5. Il sistema richiede la descrizione opzionale, il tipo di dato (`TipoCampo`) e l'obbligatorietà (`Sì/No`).
  6. Il configuratore fornisce i dati richiesti.
  7. Il sistema registra il campo comune, salva lo stato in modo persistente e mostra un messaggio di conferma.
* **Flussi alternativi:**
  * **4a. Collisione di nome rilevata:**
    1. Il sistema segnala il motivo specifico della collisione (campo base, campo comune, campo specifico o categoria esistente) e interrompe l'operazione tornando al sottomenu dei campi comuni.

---

### UC5 – Modifica obbligatorietà Campo Comune
* **Attore primario:** Configuratore
* **Descrizione:** Il configuratore varia la natura obbligatoria/facoltativa di un campo comune esistente.
* **Precondizioni:** Il configuratore è autenticato con credenziali personali e i campi base sono fissati.
* **Postcondizioni (Successo):** L'obbligatorietà del campo comune selezionato è aggiornata e salvata in forma persistente.
* **Flusso principale:**
  1. Il configuratore seleziona *"Modifica obbligatorietà campo comune"*.
  2. Il sistema mostra l'elenco numerato dei campi comuni presenti e chiede quale modificare (`0` per annullare).
  3. Il configuratore seleziona l'indice del campo desiderato.
  4. Il sistema mostra lo stato attuale (`Obbligatorio` / `Facoltativo`) e chiede il nuovo stato di obbligatorietà (`Sì/No`).
  5. Il configuratore indica la nuova obbligatorietà.
  6. Il sistema aggiorna il campo, salva in forma persistente e conferma l'aggiornamento.
* **Flussi alternativi:**
  * **2a. Nessun campo comune presente:** il sistema avvisa che non esistono campi comuni configurati e termina il caso d'uso.
  * **3a. Annullamento (`0`):** il configuratore digita `0`; il sistema annulla l'operazione senza modifiche.

---

### UC6 – Rimozione Campo Comune
* **Attore primario:** Configuratore
* **Descrizione:** Il configuratore rimuove un campo comune esistente.
* **Precondizioni:** Il configuratore è autenticato con credenziali personali e i campi base sono fissati.
* **Postcondizioni (Successo):** Il campo comune selezionato non fa più parte della configurazione ed è rimosso dallo stato persistente.
* **Flusso principale:**
  1. Il configuratore seleziona *"Rimuovi campo comune"*.
  2. Il sistema mostra l'elenco numerato dei campi comuni e richiede il numero del campo da eliminare (`0` per annullare).
  3. Il configuratore seleziona il campo da rimuovere.
  4. Il sistema elimina il campo comune, salva in forma persistente e mostra conferma.
* **Flussi alternativi:**
  * **2a. Nessun campo comune presente:** il sistema informa che non vi sono campi comuni da rimuovere.
  * **3a. Annullamento (`0`):** nessuna modifica effettuata.

---

### UC7 – Creazione Categoria
* **Attore primario:** Configuratore
* **Descrizione:** Il configuratore crea una nuova categoria di iniziative, potendo facoltativamente definirne subito i campi specifici.
* **Precondizioni:** Il configuratore è autenticato con credenziali personali e i campi base sono fissati.
* **Postcondizioni (Successo):** La nuova categoria (unitamente agli eventuali campi specifici inseriti) è registrata e salvata in forma persistente.
* **Punti di estensione:**
  * *EP1 – Inserimento contestuale campi specifici:* se il configuratore risponde affermativamente alla richiesta di inserimento immediato, esegue ripetutamente la logica di **UC8** sulla categoria in creazione.
* **Flusso principale:**
  1. Dal menu di gestione categorie, il configuratore seleziona *"Crea nuova categoria"*.
  2. Il sistema richiede il nome della nuova categoria.
  3. Il configuratore inserisce il nome.
  4. Il sistema verifica che il nome non sia già usato (*case-insensitive*) da un'altra categoria né da alcun campo (base, comune o specifico).
  5. Il sistema richiede una descrizione opzionale della categoria.
  6. Il configuratore inserisce la descrizione (o preme Invio).
  7. Il sistema chiede se si desidera inserire subito dei campi specifici per la categoria (*[Punto di estensione EP1 → UC8]*).
  8. Il sistema registra la nuova categoria, salva lo stato in modo persistente e conferma la creazione.
* **Flussi alternativi:**
  * **4a. Nome categoria duplicato o in collisione con un campo:** il sistema segnala l'errore di univocità e interrompe la creazione senza alterare i dati.

---

### UC8 – Aggiunta Campo Specifico (`«extend»` opzionale di UC7 o invocazione diretta)
* **Attore primario:** Configuratore
* **Descrizione:** Il configuratore aggiunge un campo specifico peculiare di una singola categoria (contestualmente a `UC7` oppure in qualsiasi momento successivo su una categoria esistente).
* **Precondizioni:** Il configuratore è autenticato con credenziali personali; esiste almeno una categoria (o è in corso la creazione in `UC7`).
* **Postcondizioni (Successo):** Il nuovo campo specifico è associato alla categoria selezionata e salvato in forma persistente.
* **Flusso principale (invocazione diretta):**
  1. Il configuratore seleziona *"Aggiungi campo specifico a una categoria"*.
  2. Il sistema elenca le categorie registrate e chiede di selezionarne una (`0` per annullare).
  3. Il configuratore sceglie la categoria destinataria.
  4. Il sistema richiede il nome del nuovo campo specifico.
  5. Il configuratore inserisce il nome.
  6. Il sistema verifica che il nome non collida (*case-insensitive*) con campi base, campi comuni, nomi di categorie o altri campi specifici già presenti **nella medesima categoria** (è invece ammesso che due categorie distinte abbiano un campo specifico omonimo).
  7. Il sistema richiede descrizione opzionale, tipo di dato (`TipoCampo`) e obbligatorietà (`Sì/No`).
  8. Il configuratore fornisce i dati; il sistema aggiunge il campo specifico alla categoria, salva in forma persistente e conferma.
* **Flussi alternativi:**
  * **2a. Nessuna categoria presente:** il sistema invita a creare prima una categoria e termina l'operazione.
  * **3a. Annullamento (`0`):** l'operazione termina senza modifiche.
  * **6a. Nome campo già presente nella categoria (o globale):** nell'invocazione diretta da menu il sistema segnala la collisione e termina l'operazione; quando invece `UC8` è eseguito come estensione contestuale dentro `UC7`, il sistema segnala l'avviso e chiede se aggiungere un altro campo specifico, effettuando il salvataggio persistente atomico a fine creazione della categoria (`UC7`, passo 8).

---

### UC9 – Modifica obbligatorietà Campo Specifico
* **Attore primario:** Configuratore
* **Descrizione:** Il configuratore modifica l'obbligatorietà di un campo specifico appartenente a una categoria esistente.
* **Precondizioni:** Il configuratore è autenticato con credenziali personali e i campi base sono fissati.
* **Postcondizioni (Successo):** L'obbligatorietà del campo specifico selezionato è aggiornata e salvata in forma persistente.
* **Flusso principale:**
  1. Il configuratore seleziona *"Modifica obbligatorietà campo specifico"*.
  2. Il sistema mostra le categorie presenti e chiede di selezionarne una (`0` per annullare).
  3. Il configuratore seleziona la categoria.
  4. Il sistema elenca i campi specifici della categoria scelta e chiede quale modificare (`0` per annullare).
  5. Il configuratore seleziona il campo specifico e indica la nuova obbligatorietà (`Sì/No`).
  6. Il sistema aggiorna l'obbligatorietà, salva in forma persistente e mostra conferma.
* **Flussi alternativi:**
  * **2a. Nessuna categoria presente** / **4a. Categoria priva di campi specifici:** il sistema mostra un avviso informativo e termina il caso d'uso.
  * **2b / 4b. Annullamento (`0`):** nessuna modifica applicata.

---

### UC10 – Rimozione Campo Specifico
* **Attore primario:** Configuratore
* **Descrizione:** Il configuratore rimuove un campo specifico da una categoria esistente.
* **Precondizioni:** Il configuratore è autenticato con credenziali personali e i campi base sono fissati.
* **Postcondizioni (Successo):** Il campo specifico selezionato è rimosso dalla categoria e lo stato aggiornato è salvato su disco.
* **Flusso principale:**
  1. Il configuratore seleziona *"Rimuovi campo specifico da una categoria"*.
  2. Il sistema elenca le categorie presenti e acquisisce la scelta del configuratore (`0` per annullare).
  3. Il sistema elenca i campi specifici della categoria scelta e acquisisce l'indice del campo da rimuovere (`0` per annullare).
  4. Il sistema rimuove il campo specifico dalla categoria, salva in forma persistente e conferma la rimozione.
* **Flussi alternativi:**
  * **2a. Nessuna categoria presente** / **3a. Nessun campo specifico nella categoria:** il sistema avvisa l'utente e ritorna al menu.
  * **2b / 3b. Annullamento (`0`):** nessuna modifica applicata.

---

### UC11 – Rimozione Categoria
* **Attore primario:** Configuratore
* **Descrizione:** Il configuratore elimina una categoria esistente, provocando contestualmente la rimozione di tutti i suoi campi specifici.
* **Precondizioni:** Il configuratore è autenticato con credenziali personali e i campi base sono fissati.
* **Postcondizioni (Successo):** La categoria e tutti i relativi campi specifici non sono più presenti nel sistema; la modifica è salvata in forma persistente.
* **Flusso principale:**
  1. Il configuratore seleziona *"Rimuovi categoria"*.
  2. Il sistema mostra l'elenco numerato delle categorie esistenti (`0` per annullare).
  3. Il configuratore seleziona la categoria da rimuovere.
  4. Il sistema chiede conferma esplicita avvisando che verranno eliminati anche tutti i campi specifici associati (`S/N`).
  5. Il configuratore conferma (`S`).
  6. Il sistema rimuove la categoria (e a cascata i suoi campi specifici), salva in forma persistente e conferma l'eliminazione.
* **Flussi alternativi:**
  * **2a. Nessuna categoria presente:** il sistema segnala che l'elenco categorie è vuoto.
  * **3a / 5a. Annullamento (`0` oppure `N` alla conferma):** l'operazione viene annullata e la categoria resta intatta.

---

### UC12 – Visualizzazione Categorie e Campi (Base, Comuni, Specifici)
* **Attore primario:** Configuratore
* **Descrizione:** Il configuratore consulta la configurazione presente nel sistema: elenco dei campi base immutabili, elenco dei campi comuni, elenco delle categorie e scheda completa dei campi (base + comuni + specifici) di ciascuna categoria.
* **Precondizioni:** Il configuratore è autenticato con credenziali personali e i campi base sono fissati.
* **Postcondizioni:** Nessuna modifica allo stato del sistema (operazione *read-only*).
* **Flusso principale:**
  1. Il configuratore seleziona *"Visualizza Configurazione Completa"* (oppure le viste dedicate di campi base, campi comuni o categorie).
  2. Il sistema espone a video:
     * la sezione dei **Campi Base** (nome, tipo di dato, obbligatorietà e significato);
     * la sezione dei **Campi Comuni** (o indicazione che nessuno è configurato);
     * per ciascuna **Categoria** presente, il nome, l'eventuale descrizione e la composizione completa dei suoi campi suddivisa in *Campi Base*, *Campi Comuni* e *Campi Specifici* (con tipo e obbligatorietà di ciascuno).
* **Flussi alternativi:**
  * **2a. Nessuna categoria presente:** il sistema mostra regolarmente i campi base e comuni e segnala `(Nessuna categoria attualmente configurata)`.

---

### UC13 – Chiusura Sessione e Uscita dall'Applicazione
* **Attore primario:** Configuratore
* **Descrizione:** Il configuratore termina la propria sessione di lavoro sul *back-end* e chiude l'applicazione *stand-alone*.
* **Precondizioni:** Il configuratore si trova nel Menu Configuratore principale.
* **Postcondizioni:** L'intero stato corrente del sistema è consolidato in modo persistente su `dati_sistema.dat` e il processo applicativo termina.
* **Flusso principale:**
  1. Il configuratore seleziona l'opzione `0` (*Esci*) dal menu principale.
  2. Il sistema esegue il salvataggio finale dello stato su memoria di massa (`dati_sistema.dat`), stampa il messaggio di conferma chiusura e termina l'esecuzione del programma.

---

## 5. Requisiti Non Funzionali (RNF) e Attività da Completare per la Versione 1

### 5.1 Specifica dei Requisiti Non Funzionali (e stato nel codice V1)

| ID | Categoria | Requisito Non Funzionale (PDF pag. 18) | Come è soddisfatto in V1 |
| :--- | :--- | :--- | :--- |
| **RNF1** | Processo di sviluppo | Modello **incrementale/iterativo**: la V1 non deve anticipare funzionalità successive ma deve essere estendibile senza modifiche distruttive. | Nessun riferimento a proposte/bacheca/fruitori in V1; gerarchia astratta `Utente` → `Configuratore` e classe `Campo` già pronte per essere estese in V2 e V3. |
| **RNF2** | Linguaggio | Utilizzo esclusivo del linguaggio **Java**. | Codice interamente in Java standard (`java.time`, `java.io`, Collections, Streams). |
| **RNF3** | Architettura esterna | Applicazione **stand-alone** locale. | Singolo processo JVM eseguibile da riga di comando (`Main` / `GestioneIniziative_V1.jar`). |
| **RNF4** | Architettura interna e manutenibilità UI | Progettare l'architettura interna riducendo gli effetti collaterali qualora l'interazione testuale (CLI) fosse sostituita da una **GUI**. | Separazione netta in 4 package (**MVC + Storage**): `ui` dialoga solo con `ConfigurazioneController`; `model` e `storage` non contengono `System.in` né dipendenze dalla console. |
| **RNF5** | Affidabilità / Design by Contract | Impiego di **precondizioni, postcondizioni e invarianti di classe** nel codice Java + *Information Hiding*. | Tag Javadoc `@pre`/`@post`/`@inv`, metodi `checkInvariant()` su tutte le entità (`Campo`, `Categoria`, `ConfigurazioneSistema`, `Utente`, `GestoreUtenti`, `DatiSistema`), verifiche `assert` attive con `-ea`, viste `unmodifiableList`, `Campo` base profondamente immutabile e `ValidatoreNomeCampo`. |
| **RNF6** | Persistenza | Salvataggio persistente **senza obbligo di DBMS**. | Serializzazione binaria Java isolata in `GestorePersistenza` (`dati_sistema.dat`). |
| **RNF7** | Robustezza input | Gestione sicura degli errori di digitazione da console. | Validazione centralizzata in `InputDati` e menu numerati tramite libreria `kibofplib`. |

---

### 5.2 Checklist delle "Cose Non Funzionali / Documentali" da fare per chiudere la consegna di V1 (PDF pag. 28–29)

Il codice e i casi d'uso di V1 sono completi. Per chiudere al 100% gli obblighi relativi alla **sola Versione 1** richiesti dai punti 1, 4 e 5 del PDF (pag. 28–29), assicurati di avere questi 4 elementi:

- [x] **1. Casi d'Uso V1 (diagramma UML + specifica testuale + requisiti aggiuntivi):** completati in questo documento e nei file `documentazione_v1/casi_uso_v1.png` / `.svg` / `.puml`.
- [x] **2. Diagramma UML delle Classi della V1:** completato in `documentazione_v1/classi_v1.png` / `.svg` / `.puml` e descritto in `DIAGRAMMI_UML_CLASSI_E_COMPORTAMENTALI_V1.md`.
- [x] **3. (Opzionale) Diagramma UML comportamentale di V1:** completato il Diagramma di Sequenza del primo avvio (`UC1` + `UC2` + `UC3`) in `documentazione_v1/sequenza_primo_avvio_v1.png` / `.svg` / `.puml`.
- [x] **4. Consegna software V1 (Sorgente + Interpretabile + Eseguibile):** già pronta nella cartella `ProgettoIngeSoftwareA-1_v1_final`:
  * Codice sorgente: `gestione_iniziative_v1/src/main/java/...`
  * Codice interpretabile (`.class`): `gestione_iniziative_v1/out/...`
  * Codice eseguibile (`.jar`): `GestioneIniziative_V1.jar` (avviabile con `java -ea -jar GestioneIniziative_V1.jar`)
  * Assicurarsi prima dello zip finale di consegna che nella root di V1 **non** resti un file `dati_sistema.dat` di prove personali, così che all'avvio di V1 parta pulito il primo accesso (`config` / `config`) + fissaggio iniziale degli 8 campi base.
