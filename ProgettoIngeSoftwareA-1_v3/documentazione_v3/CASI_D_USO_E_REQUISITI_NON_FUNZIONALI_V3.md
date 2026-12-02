# Documentazione di Progetto – Versione 3 (V3)
## Casi d'Uso (con evidenza delle modifiche da V2), Requisiti Aggiuntivi e Requisiti Non Funzionali

> **Insegnamento:** Ingegneria del Software (9 CFU) – A.A. 2025-2026 (Prof.ssa Marina Zanella)  
> **Ambito:** Prima Parte del Progetto – **Versione 3** (Apertura del *front-end* all'attore **Fruitore**, adesione a proposte aperte, scadenze automatiche allo scadere della mezzanotte con transizioni verso `CONFERMATA`, `ANNULLATA` e `CONCLUSA`, recapito notifiche nello **Spazio Personale** privato e persistente e consultazione dell'**Archivio Proposte** storico da parte del Configuratore).

---

## 1. Quadro Sinottico dell'Evoluzione dei Casi d'Uso (V2 → V3)

Come richiesto a pag. 28 (Punto 1) del PDF di specifica, la tabella seguente evidenzia a colpo d'occhio tutte le integrazioni e modifiche introdotte passando dalla Versione 2 alla Versione 3:

| Codice | Caso d'Uso | Stato in V3 | Sintesi rispetto a V2 |
| :--- | :--- | :---: | :--- |
| **UC1** | Autenticazione al sistema (Back-end / Front-end) | **`[MODIFICATO IN V3]`** | Esteso ad entrambi gli attori (`Configuratore` e `Fruitore`), smista verso back-end o front-end e include la sincronizzazione scadenze (`UC22`). |
| **UC2** | Scelta credenziali personali univoche Configuratore | **`[MODIFICATO IN V3]`** | Il vincolo di univocità dello username scelto opera ora globalmente sia sui configuratori sia sui fruitori registrati. |
| **UC3** | Inizializzazione automatica dei Campi Base | `INVARIATO DA V1/V2` | Fissaggio una tantum degli 8 campi base al primo avvio del primo configuratore. |
| **UC4 – UC12** | Gestione e visualizzazione Campi Comuni, Categorie e Campi Specifici | `INVARIATO DA V1/V2` | Nessuna modifica (riservati al Configuratore). |
| **UC13** | Logout sessione utente / Uscita dall'applicazione | **`[MODIFICATO IN V3]`** | Supporta ora sessioni multiple consecutive: il logout dal menu utente ritorna al Menu d'Ingresso (svuotando per il configuratore le proposte non pubblicate), da cui si può chiudere l'applicazione. |
| **UC14** | Creazione e validazione Proposta di iniziativa | `INVARIATO DA V2` | Registra inoltre nella cronologia interna lo stato iniziale `VALIDA`. |
| **UC15** | Pubblicazione Proposta valida in Bacheca e Archivio | **`[MODIFICATO IN V3]`** | Oltre a inserire la proposta in `Bacheca` (`APERTA`), la registra nell'`ArchivioProposte` storico con `TransizioneStato(APERTA, dataPubb)`. |
| **UC16** | Visualizzazione Bacheca per Categoria | **`[MODIFICATO IN V3]`** | Resa visibile **anche a tutti i Fruitori** (in V2 era riservata ai soli configuratori), con vista dedicata `schedaPerFruitore()`. |
| **UC17** | Visualizzazione Archivio Proposte (stati, date e aderenti) | **`[NUOVO IN V3]`** | Consente al **Configuratore** di consultare tutte le proposte storiche con tutti i passaggi di stato/date assunti e l'elenco unico degli aderenti. |
| **UC18** | Registrazione nuovo Fruitore (credenziali individuali) | **`[NUOVO IN V3]`** | Primo accesso del **Fruitore**: scelta di username univoco (distinto da fruitori e configuratori) e password per operare sul *front-end*. |
| **UC19** | Adesione a una Proposta aperta | **`[NUOVO IN V3]`** | Iscrizione individuale unica del **Fruitore** a una proposta `APERTA` entro le 23:59 del `Termine ultimo di iscrizione` e fino a esaurimento posti. |
| **UC20** | Visualizzazione proprie iscrizioni | **`[NUOVO IN V3]`** | Consultazione rapida nel *front-end* delle iniziative (aperte, confermate, concluse o annullate) a cui il **Fruitore** risulta iscritto *(requisito aggiuntivo di usabilità)*. |
| **UC21** | Consultazione Spazio Personale (lettura notifiche) | **`[NUOVO IN V3]`** | Accesso privato del **Fruitore** al proprio spazio personale persistente per leggere promemoria di conferma e avvisi di annullamento. |
| **UC22** | Aggiornamento automatico stati a scadenza e invio notifiche | **`[NUOVO IN V3]`** | Procedura automatica (`«include»`) allo scadere della mezzanotte: rimozione da `Bacheca`, transizioni `APERTA → CONFERMATA / ANNULLATA` con recapito notifiche e `CONFERMATA → CONCLUSA`. |
| **UC23** | Cancellazione selettiva notifiche ricevute | **`[NUOVO IN V3]`** | Estensione (`«extend»` di `UC21`) con cui il **Fruitore** elimina per `#ID` singole notifiche dal proprio `SpazioPersonale`. |

---

## 2. Attori del Sistema (Versione 3)

| Attore | Tipologia | Stato rispetto a V2 | Ruolo nella Versione 3 |
| :--- | :--- | :---: | :--- |
| **Configuratore** | Primario (*Back-end*) | `ESTESO IN V3` | Mantiene tutte le prerogative di V1 e V2 e acquisisce la consultazione dell'**Archivio Proposte** (`UC17`). |
| **Fruitore** | Primario (*Front-end*) | **`[NUOVO IN V3]`** | Si registra scegliendo credenziali individuali univoche (`UC18`), effettua il login (`UC1`), visualizza la bacheca per categoria (`UC16`), aderisce alle proposte aperte (`UC19`), consulta le proprie iscrizioni (`UC20`) e legge/cancella le notifiche nel proprio **Spazio Personale** (`UC21`, `UC23`). |

---

## 3. Diagramma UML dei Casi d'Uso – Versione 3 (con evidenza modifiche da V2)

![Diagramma UML dei Casi d'Uso - Versione 3](./casi_uso_v3.png)

---

## 4. Requisiti Aggiuntivi e Scelte Implementative introdotti in V3 (`[NUOVI IN V3]`)

In conformità alle **Note 1, 2, 6, 9 e 10** (pag. 19–24 del PDF), si documentano le scelte progettuali adottate nella Versione 3:

1. **`[NUOVO V3]` RA_V3.1 – Assenza di dati anagrafici per i Fruitori (Nota 2, pag. 19–20):** Si adotta la scelta minimale ammessa dalla Nota 2: in fase di registrazione (`UC18`) al fruitore vengono richiesti unicamente `username` (univoco rispetto a tutti i fruitori e a tutti i configuratori, incluso `"config"`, *case-insensitive*) e `password`, senza raccolta di nome, cognome o altri dati anagrafici soggetti a normativa privacy.
2. **`[NUOVO V3]` RA_V3.2 – Gestione delle scadenze "allo scadere della mezzanotte" tramite orologio di sistema (Nota 6, pag. 22 e pag. 11–12):** L'applicazione si basa sulla data reale fornita dal sistema operativo (`LocalDate.now()`). Una proposta è sottoscrivibile per l'intera giornata di `Termine ultimo di iscrizione` (`dataOggi <= termine`). Non appena `dataOggi.isAfter(termine)` (ossia dalle ore `00:00` del giorno successivo, oppure al primo avvio/accesso successivo qualora l'applicazione non fosse in esecuzione a mezzanotte), `aggiornaStatiEScadenze` rimuove la proposta dalla `Bacheca`, fissa come data esatta di assunzione dello stato `termine.plusDays(1)` (e analogamente `dataConclusiva.plusDays(1)` per il passaggio `CONFERMATA → CONCLUSA`) e consolida immediatamente la modifica su disco.
3. **`[NUOVO V3]` RA_V3.3 – Tutela della riservatezza nella vista Fruitore (`schedaPerFruitore`):** Mentre il configuratore visualizza la `schedaDettagliata()` completa di cronologia interna degli stati e lista nominativa degli username aderenti, al fruitore viene mostrata `schedaPerFruitore()`, che espone tutti i campi dell'iniziativa e il conteggio dei posti occupati/disponibili omettendo gli username degli altri iscritti e i dettagli interni di *back-end*.
4. **`[NUOVO V3]` RA_V3.4 – Vista riepilogativa *"Le mie iscrizioni"* (`UC20`) e identificazione univoca delle notifiche (`#ID`):** Per agevolare il fruitore, il *front-end* offre una voce dedicata che elenca tutte le iniziative (aperte o già transitate in archivio) a cui egli ha aderito. Inoltre, nello `SpazioPersonale` senza limiti prefissati di capienza (Nota 10), ogni `Notifica` riceve un identificativo progressivo `#ID` immutabile che rende immediata e non ambigua la cancellazione selettiva (`UC23`), preservando intatte tutte le notifiche non cancellate tra sessioni successive.
5. **`[NUOVO V3]` RA_V3.5 – Menu d'ingresso multi-sessione:** Con l'apertura del sistema a due tipologie di utenza, l'avvio presenta un Menu Principale d'Ingresso (`Accedi`, `Registrazione nuovo Fruitore`, `Esci`). Il logout di un configuratore o di un fruitore riporta al Menu d'Ingresso (scartando subito `proposteValideInSessione` per il configuratore uscente), consentendo cambi d'utente rapidi anche in sede di dimostrazione orale senza dover riavviare la JVM.

---

## 5. Specifica Testuale dei Casi d'Uso Modificati e Nuovi – Versione 3

*(I casi d'uso `UC3`–`UC12` e `UC14` restano invariati rispetto alla documentazione di V1 e V2).*

---

### 5.1 Casi d'Uso Modificati rispetto a V2

#### UC1 – Autenticazione al sistema (Back-end / Front-end) **`[MODIFICATO IN V3]`**
* **Attori primari:** Configuratore, Fruitore
* **Precondizioni:** Applicazione avviata sul Menu Principale d'Ingresso; stato persistente caricato da `dati_sistema.dat`.
* **Postcondizioni (Successo):** Scadenze aggiornate (`UC22`) e apertura di `MenuConfiguratore` (se `Configuratore`) oppure di `MenuFruitore` (se `Fruitore`).
* **Relazioni:** `«include»` **UC22**; `«extend»` **UC2** `[credenziali predefinite Configuratore]`; `«extend»` **UC3** `[primo avvio assoluto Configuratore]`.
* **Flusso principale:**
  1. Dal Menu Principale l'utente seleziona *"Accedi (Login per Configuratori e Fruitori)"*.
  2. Il sistema esegue la sincronizzazione automatica delle scadenze (**`UC22`**) e richiede `Username` e `Password`.
  3. L'utente inserisce le proprie credenziali.
  4. Il sistema autentica l'utente tramite `GestoreUtenti`:
     * **Se `Configuratore`:** esegue eventualmente `UC2` (se `config`/`config`) e `UC3` (se campi base non ancora fissati), quindi apre il *Back-end* (`MenuConfiguratore`).
     * **`[NUOVO RAMO V3]` Se `Fruitore`:** apre direttamente il *Front-end* (`MenuFruitore`) associato al fruitore autenticato e al suo `SpazioPersonale` consistente con la chiusura precedente più eventuali nuove notifiche maturate.
* **Flussi alternativi:**
  * **4a. Credenziali errate o utente inesistente:** il sistema segnala l'errore e riporta al Menu Principale d'Ingresso.

---

#### UC2 – Scelta credenziali personali univoche Configuratore **`[MODIFICATO IN V3]`**
* Identico a V1/V2, con l'estensione del controllo di univocità dello username su **tutti gli utenti del sistema** (non deve coincidere con `"config"`, né con alcun altro configuratore, **né con alcun fruitore registrato**).

---

#### UC13 – Logout sessione utente / Uscita dall'applicazione **`[MODIFICATO IN V3]`**
* **Attori primari:** Configuratore, Fruitore
* **Flusso principale:**
  1. Quando un `Configuratore` o un `Fruitore` seleziona `0` dal proprio menu operativo, termina la sessione utente corrente:
     * se era un `Configuratore` con proposte `VALIDE` non pubblicate, il sistema mostra l'avviso di specifica e **svuota immediatamente `proposteValideInSessione`** senza salvarle;
     * il sistema consolida `DatiSistema` su `dati_sistema.dat` e ritorna al Menu Principale d'Ingresso.
  2. Quando dal Menu Principale d'Ingresso viene selezionato `0` (*Esci*), il sistema salva `DatiSistema` su `dati_sistema.dat` e termina il processo JVM.

---

#### UC15 – Pubblicazione Proposta valida in Bacheca e Archivio **`[MODIFICATO IN V3]`**
* Identico a V2, con la seguente integrazione sulla postcondizione e sul passo di pubblicazione:
  > **`[INTEGRAZIONE V3]`:** All'atto del passaggio `VALIDA → APERTA`, oltre all'inserimento nella `Bacheca`, il sistema registra la proposta nell'**`ArchivioProposte`** persistente e aggiunge in `cronologiaStati` la registrazione `TransizioneStato(APERTA, dataPubblicazione)` (conservando la precedente `TransizioneStato(VALIDA, ...)`).

---

#### UC16 – Visualizzazione Bacheca per Categoria **`[MODIFICATO IN V3]`**
* **Attori primari:** Configuratore, **`[NUOVO V3]` Fruitore**
* **Descrizione:** Visualizzazione categoria per categoria di tutte le proposte attualmente `APERTE` in bacheca.
* **Flusso principale:**
  1. L'utente (`Configuratore` dal *back-end* o `Fruitore` dal *front-end*) seleziona la visualizzazione della Bacheca.
  2. Il sistema espone per ogni categoria prevista le proposte `APERTE` (al `Fruitore` evidenzia anche i posti occupati/totali e l'etichetta `[SEI ISCRITTO]` sulle proposte a cui ha già aderito).
  3. Su richiesta (`S/N`), l'utente seleziona una proposta per leggerne la scheda: il `Configuratore` vede `schedaDettagliata()`, mentre il `Fruitore` vede `schedaPerFruitore()` (senza dati riservati agli altri iscritti).

---

### 5.2 Nuovi Casi d'Uso introdotti nella Versione 3

#### UC17 – Visualizzazione dell'Archivio Proposte **`[NUOVO IN V3]`**
* **Attore primario:** Configuratore
* **Descrizione:** Il configuratore consulta il contenuto completo dell'`ArchivioProposte` persistente (tutte le proposte pubblicate: `APERTE`, `CONFERMATE`, `CONCLUSE`, `ANNULLATE`), inclusi lo storico cronologico degli stati assunti con le relative date e l'elenco unico degli aderenti.
* **Precondizioni:** Configuratore autenticato nel *back-end*.
* **Postcondizioni:** Stato del sistema invariato (*sola lettura*).
* **Flusso principale:**
  1. Dal Menu Configuratore l'attore seleziona *"Visualizza Archivio Proposte (Storico Stati e Aderenti)"*.
  2. Il sistema elenca tutte le proposte presenti in `ArchivioProposte` riportando per ciascuna stato corrente, categoria, titolo, data pubblicazione, numero di aderenti su capienza prevista e sequenza sintetica dei passaggi di stato con date.
  3. Il sistema chiede se esaminare la scheda completa di una proposta specifica (`S/N`).
  4. Se il configuratore accetta (`S`), seleziona l'indice della proposta (`0` per annullare) e il sistema stampa `schedaDettagliata()` con tutti i campi compilati, tutte le coppie `(stato, dataAssunzione)` registrate e la lista nominativa degli aderenti.
* **Flussi alternativi:**
  * **2a. Archivio vuoto:** il sistema informa che nessuna proposta è ancora stata pubblicata e termina il caso d'uso.

---

#### UC18 – Registrazione nuovo Fruitore (scelta credenziali individuali) **`[NUOVO IN V3]`**
* **Attore primario:** Fruitore (al primo accesso)
* **Precondizioni:** L'utente si trova nel Menu Principale d'Ingresso e non possiede ancora credenziali.
* **Postcondizioni (Successo):** Creato e salvato su `dati_sistema.dat` un nuovo oggetto `Fruitore` dotato di credenziali univoche e di uno `SpazioPersonale` vuoto; sessione *front-end* avviata.
* **Relazioni:** `«include»` **UC22**.
* **Flusso principale:**
  1. Dal Menu Principale d'Ingresso l'attore seleziona *"Registrazione nuovo Fruitore"*.
  2. Il sistema richiede lo `Username desiderato` non vuoto.
  3. Il fruitore inserisce lo username.
  4. Il sistema verifica che lo username non coincida (*case-insensitive*) con quello di alcun altro fruitore né di alcun configuratore (incluso `"config"`).
  5. Il sistema richiede la `Password desiderata` non vuota; il fruitore la inserisce.
  6. Il sistema crea il profilo `Fruitore` (con il proprio `SpazioPersonale`), salva immediatamente lo stato su `dati_sistema.dat` e avvia la sessione nel `MenuFruitore`.
* **Flussi alternativi:**
  * **4a. Username già utilizzato:** il sistema segnala che lo username è già in uso e interrompe la registrazione riportando al Menu Principale.

---

#### UC19 – Adesione a una Proposta aperta **`[NUOVO IN V3]`**
* **Attore primario:** Fruitore
* **Descrizione:** Il fruitore iscrive se stesso (unica iscrizione personale) a una proposta aperta presente in bacheca.
* **Precondizioni:** Fruitore autenticato nel *front-end*; scadenze aggiornate (`UC22`).
* **Postcondizioni (Successo):** Lo username del fruitore è aggiunto all'elenco unico `usernameAderenti` della proposta; la modifica è salvata in modo persistente su `dati_sistema.dat`.
* **Postcondizioni (Fallimento / Rifiuto):** L'elenco aderenti della proposta resta invariato.
* **Flusso principale:**
  1. Dal Menu Fruitore l'attore seleziona *"Aderisci a una Proposta Aperta"*.
  2. Il sistema elenca le proposte attualmente `APERTE` in bacheca indicando categoria, posti occupati/totali, termine ultimo di iscrizione ed eventuale stato `[SEI GIÀ ISCRITTO]` (`0` per annullare).
  3. Il fruitore seleziona la proposta desiderata.
  4. Il sistema mostra `schedaPerFruitore()`, verifica che il fruitore non sia già iscritto, che la proposta non abbia già raggiunto il `Numero di partecipanti` previsto e che la data odierna non superi il `Termine ultimo di iscrizione` (fino alle 23:59 del giorno stesso), quindi chiede conferma (`S/N`).
  5. Il fruitore conferma (`S`).
  6. Il sistema registra l'adesione del fruitore nella proposta, salva lo stato su `dati_sistema.dat` e conferma l'avvenuta iscrizione.
* **Flussi alternativi:**
  * **2a. Nessuna proposta aperta in bacheca:** il sistema avvisa l'utente e termina il caso d'uso.
  * **3a / 5a. Annullamento (`0` o `N`):** nessuna iscrizione effettuata.
  * **4a. Fruitore già iscritto alla medesima proposta:** il sistema rifiuta la doppia iscrizione mostrando un avviso dedicato.
  * **4b. Numero di partecipanti previsto già raggiunto:** il sistema rifiuta l'iscrizione segnalando che i posti sono esauriti.
  * **4c. Termine ultimo di iscrizione superato:** il sistema rifiuta l'iscrizione segnalando la chiusura dei termini.

---

#### UC20 – Visualizzazione proprie iscrizioni **`[NUOVO IN V3]`**
* **Attore primario:** Fruitore
* **Descrizione:** Il fruitore consulta l'elenco riepilogativo di tutte le iniziative a cui ha aderito (sia ancora `APERTE`, sia passate a `CONFERMATA`, `CONCLUSA` o `ANNULLATA`).
* **Precondizioni:** Fruitore autenticato nel *front-end*.
* **Postcondizioni:** Nessuna modifica allo stato del sistema (*sola lettura*).
* **Flusso principale:**
  1. Il fruitore seleziona *"Visualizza Iniziative a cui sei Iscritto"*.
  2. Il sistema interroga `ArchivioProposte.getPropostePerFruitore(username)` e stampa per ciascuna iniziativa titolo, categoria, stato corrente, data/ora/luogo, quota individuale e rapporto aderenti/partecipanti (oppure informa che non risulta alcuna iscrizione).

---

#### UC21 – Consultazione dello Spazio Personale (lettura notifiche) **`[NUOVO IN V3]`**
* **Attore primario:** Fruitore
* **Descrizione:** Il fruitore accede al proprio `SpazioPersonale` privato (visibile esclusivamente a tale fruitore e consistente con la sessione precedente più le eventuali nuove notifiche) per leggere i messaggi ricevuti.
* **Precondizioni:** Fruitore autenticato nel *front-end*; scadenze aggiornate (`UC22`).
* **Postcondizioni:** Le notifiche vengono mostrate al fruitore; eventuali cancellazioni sono demandate all'estensione `UC23`.
* **Punti di estensione:** *EP1 – Cancellazione selettiva notifica* → **UC23**.
* **Flusso principale:**
  1. Dal Menu Fruitore (che espone già nel titolo il conteggio delle notifiche presenti) l'attore seleziona *"Accedi allo Spazio Personale"*.
  2. Il sistema elenca tutte le notifiche presenti nello `SpazioPersonale` del fruitore con `#ID`, data di ricezione e testo completo (promemoria di conferma con data, ora, luogo e importo dovuto, oppure avviso di annullamento).
  3. *[Punto di estensione EP1: finché lo spazio non è vuoto, il fruitore può attivare `UC23` per cancellare notifiche oppure selezionare `0` per uscire dallo spazio personale]*.
* **Flussi alternativi:**
  * **2a. Spazio personale vuoto:** il sistema informa che non sono presenti notifiche e riporta al Menu Fruitore.

---

#### UC22 – Aggiornamento automatico stati a scadenza e invio notifiche (`«include»`) **`[NUOVO IN V3]`**
* **Attivazione:** Eseguito automaticamente dal sistema all'avvio dell'applicazione e ad ogni ingresso/iterazione dei menu (qualsiasi sia l'utente che effettua il login).
* **Postcondizioni:**
  * Ogni proposta `APERTA` con `dataOggi > Termine ultimo di iscrizione` è rimossa dalla `Bacheca`, ha l'elenco aderenti congelato definitivamente ed è transitata in `ArchivioProposte` a:
    * **`CONFERMATA`** (con data `termine + 1 giorno`) se `numeroAderenti == Numero di partecipanti`, recapitando nello `SpazioPersonale` di ciascun aderente la notifica di conferma comprensiva di **promemoria** (data, ora, luogo ed eventuale importo dovuto);
    * **`ANNULLATA`** (con data `termine + 1 giorno`) se `numeroAderenti < Numero di partecipanti`, recapitando nello `SpazioPersonale` di ciascun iscritto l'avviso di cancellazione.
  * Ogni proposta `CONFERMATA` con `dataOggi > Data conclusiva` è transitata a **`CONCLUSA`** (con data `dataConclusiva + 1 giorno`) senza alterare le registrazioni degli stati precedenti né l'elenco aderenti.
  * Se almeno uno stato è cambiato, `DatiSistema` viene salvato immediatamente su `dati_sistema.dat`.

---

#### UC23 – Cancellazione selettiva notifiche dallo Spazio Personale (`«extend»` di UC21) **`[NUOVO IN V3]`**
* **Attore primario:** Fruitore
* **Condizione di attivazione:** Il fruitore si trova nel proprio `SpazioPersonale` non vuoto (`UC21`) e sceglie *"Cancella selettivamente una notifica"*.
* **Postcondizioni (Successo):** La notifica identificata da `#ID` è rimossa dallo `SpazioPersonale` del fruitore e la modifica è consolidata su `dati_sistema.dat` (così da non riapparire nelle sessioni successive).
* **Flusso principale:**
  1. Il sistema richiede l'identificativo `#ID` della notifica da eliminare (`0` per annullare).
  2. Il fruitore inserisce l'`#ID`.
  3. Il sistema rimuove la notifica corrispondente dallo `SpazioPersonale`, salva subito su `dati_sistema.dat` e aggiorna la vista dello spazio personale.
* **Flussi alternativi:**
  * **2a. Scelta `0` (annulla)** / **3a. `#ID` inesistente:** nessuna notifica viene rimossa; nel caso `3a` il sistema segnala che l'`#ID` non è presente.

---

## 6. Requisiti Non Funzionali e Checklist per la Versione 3

| ID | Requisito Non Funzionale (PDF pag. 18 e Nota 9 pag. 24) | Soddisfazione nella Versione 3 |
| :--- | :--- | :--- |
| **RNF1** | **Processo incrementale/iterativo** | `Fruitore` estende la classe astratta `Utente` già predisposta in V1; `ArchivioProposte`, `SpazioPersonale`, `Notifica`, `TransizioneStato` e `MenuFruitore` estendono V2 senza rompere alcuna funzionalità pregressa. |
| **RNF4** | **Architettura interna MVC (Front-end + Back-end disaccoppiati)** | Sia `MenuConfiguratore` sia `MenuFruitore` appartengono esclusivamente al package `ui` e delegano ogni operazione a `ConfigurazioneController`. |
| **RNF5** | **Design by Contract e Information Hiding** | Invarianti formali su `Fruitore`, `SpazioPersonale` (`id` positivi strettamente crescenti), `Notifica`, `TransizioneStato`, `ArchivioProposte` e `Proposta` (unicità iscritti, capienza massima rispettata, coerenza tra stato corrente e ultimo elemento di `cronologiaStati`, congelamento aderenti dopo la chiusura delle iscrizioni), verificati con `-ea` su `TestSuiteV3` (`12/12` superati). |
| **RNF6** | **Persistenza completa senza DBMS** | Serializzazione atomica su `dati_sistema.dat` di utenti, categorie, bacheca, `ArchivioProposte` (cronologia stati + aderenti) e `SpazioPersonale` di ogni fruitore. |

### Checklist completamento pacchetto V3 (PDF pag. 28–29)
- [x] **1. Casi d'Uso V3 (UML + testuali + requisiti aggiuntivi) con evidenza delle modifiche da V2:** completati in questo documento e in `casi_uso_v3.png` / `.svg` / `.puml`.
- [x] **2. Diagramma UML delle Classi della V3 (con evidenza delle modifiche da V2):** completato in `classi_v3.png` / `.svg` / `.puml` e descritto in `DIAGRAMMI_UML_CLASSI_E_COMPORTAMENTALI_V3.md`.
- [x] **3. Diagrammi comportamentali opzionali V3:** completati sia il *Diagramma degli Stati di `Proposta` V3* (`stati_proposta_v3.png`) sia il *Diagramma di Sequenza Adesione + Scadenze Mezzanotte + Notifiche* (`sequenza_scadenze_notifiche_v3.png`).
- [x] **4. Consegna software V3 (`.java` + `.class` + `GestioneIniziative_V3.jar`):** pronta e verificata in `ProgettoIngeSoftwareA-1_v3`.
