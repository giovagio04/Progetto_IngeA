# Documentazione di Progetto – Versione 5 (V5)
## Casi d'Uso (con evidenza delle modifiche da V4), Requisiti Aggiuntivi e Requisiti Non Funzionali

> **Insegnamento:** Ingegneria del Software (9 CFU) – A.A. 2025-2026 (Prof.ssa Marina Zanella)  
> **Ambito:** Prima Parte del Progetto – **Versione 5 (Versione Finale)** (Importazione degli ingressi del *back-end* — campi comuni, categorie, campi specifici e nuove proposte — in **modalità batch** da uno o più file di input, mantenendo pienamente operativa la modalità interattiva; inoltre la V5 include i **Diagrammi UML Globali** di Punto 2 pag. 28 e il **Manuale di Installazione e Uso** di Punto 3 pag. 29).

---

## 1. Quadro Sinottico dell'Evoluzione dei Casi d'Uso (V4 → V5)

| Codice | Caso d'Uso | Attore | Stato in V5 | Sintesi rispetto a V4 |
| :--- | :--- | :--- | :---: | :--- |
| **UC1 – UC25** | Tutte le funzionalità interattive di Back-end e Front-end (V1–V4) | Cfg / Fru | `INVARIATI DA V1–V4` | La modalità interattiva resta integralmente operativa e invariata. |
| **UC26** | Importazione dati *back-end* in modalità batch da uno o più file di input | **Configuratore** | **`[NUOVO IN V5]`** | Consente di importare in blocco `[CAMPO_COMUNE]`, `[CATEGORIA]`, `[CAMPO_SPECIFICO]` e `[PROPOSTA]` da uno o più file di testo strutturato, applicando gli stessi controlli di congruenza e DBC della modalità interattiva. |

---

## 2. Diagramma UML dei Casi d'Uso – Versione 5 (con evidenza modifiche da V4)

![Diagramma UML dei Casi d'Uso - Versione 5](./casi_uso_v5.png)

*(Il **Diagramma UML Globale dei Casi d'Uso V1–V5 senza evidenza delle modifiche tra versioni**, richiesto dal Punto 2 di pag. 28, è disponibile in [casi_uso_globale_v5.png](./casi_uso_globale_v5.png) e commentato in [DIAGRAMMI_UML_CLASSI_E_GLOBALI_V5.md](./DIAGRAMMI_UML_CLASSI_E_GLOBALI_V5.md)).*

---

## 3. Requisiti Aggiuntivi e Scelte Implementative introdotti in V5 (`[NUOVI IN V5]`)

1. **`[NUOVO V5]` RA_V5.1 – Formato strutturato a blocchi leggibile da essere umano (UTF-8):** Per gli ingressi batch del *back-end* è stato progettato un formato testuale a sezioni (`[CAMPO_COMUNE]`, `[CATEGORIA]`, `[CAMPO_SPECIFICO]`, `[PROPOSTA]`) con coppie `chiave: valore` e commenti `#` (o `//`), dettagliatamente documentato nel [Manuale di Installazione e Uso](./MANUALE_INSTALLAZIONE_E_USO_V5.md) e corredato dal file d'esempio `batch_esempi/completo.txt`.
2. **`[NUOVO V5]` RA_V5.2 – Validazione rigorosa e resilienza per blocco (`EsitoImportazione`):** Ogni blocco del file è sottoposto agli **identici vincoli di dominio** della modalità interattiva: unicità *case-insensitive* dei nomi, parsing rigoroso `ResolverStyle.STRICT` per date e orari, riconoscimento rigido dei valori `BOOLEANO` (`true`/`false`, `sì`/`no`, `s`/`n`, `vero`/`falso`) e di `TipoCampo`, segnalazione di chiavi non riconosciute come avvisi e rifiuto della singola proposta invalida senza interrompere l'elaborazione dei blocchi validi successivi. Al termine di ogni file viene stampato un report analitico con conteggi, avvisi ed errori numerati per riga.
3. **`[NUOVO V5]` RA_V5.3 – Coesistenza tra modalità batch e modalità interattiva (`pubblica_subito`):** Nel blocco `[PROPOSTA]`, l'attributo opzionale `pubblica_subito: true/false` (predefinito `false`) permette sia di pubblicare subito in `Bacheca` + `ArchivioProposte` una proposta valida, sia di parcheggiarla nella lista volatile di sessione (`proposteValideInSessione`) per poterla revisionare e pubblicare interattivamente nella medesima sessione tramite `UC15`.
4. **`[NUOVO V5]` RA_V5.4 – Importazione sequenziale da più file:** Il configuratore può importare uno o più file nella stessa operazione (es. un file per struttura/categorie seguito da uno o più file di proposte), indicando percorsi relativi alla cartella di lavoro o percorsi assoluti.

---

## 4. Specifica Testuale del Nuovo Caso d'Uso – Versione 5

### UC26 – Importazione dati *back-end* in modalità batch da file di input **`[NUOVO IN V5]`**
* **Attore primario:** Configuratore
* **Descrizione:** Il configuratore importa uno o più file di testo strutturato contenenti definizioni di campi comuni, categorie, campi specifici e/o nuove proposte di iniziativa, mantenendo attivi tutti i vincoli di congruenza e l'operatività della modalità interattiva.
* **Precondizioni:** Configuratore autenticato nel *back-end* (`MenuConfiguratore`); i campi base risultano già fissati.
* **Postcondizioni (Successo):**
  * Tutti i campi comuni, le categorie e i campi specifici validi contenuti nei file sono integrati in `DatiSistema` e salvati in modo persistente su `dati_sistema.dat`.
  * Le proposte valide con `pubblica_subito: true` transitano a `APERTA` e sono salvate in `Bacheca` e `ArchivioProposte`.
  * Le proposte valide con `pubblica_subito: false` sono aggiunte a `proposteValideInSessione` (pubblicabili interattivamente con `UC15` o scartate al logout).
  * Eventuali blocchi invalidi sono scartati senza corrompere lo stato del sistema e riportati nel report finale.
* **Flusso principale:**
  1. Dal Menu Configuratore l'attore seleziona l'opzione `8` (*"Importa Dati in Modalità Batch da File"*).
  2. Il sistema richiede il percorso (relativo o assoluto) del file batch da importare (oppure `annulla` / `0`).
  3. Il configuratore inserisce il percorso del file (es. `batch_esempi/completo.txt`).
  4. Il sistema verifica l'esistenza del file, avvia `controller.importaDaFileBatch(file, autore, LocalDate.now())` che istanzia `GestoreImportBatch`, legge e valida ciascun blocco del file e costruisce un oggetto `EsitoImportazione`.
  5. Il controller trasferisce in `proposteValideInSessione` le eventuali proposte rimaste nello stato `VALIDA` (non pubblicate subito).
  6. Il sistema salva immediatamente lo stato aggiornato su `dati_sistema.dat`, stampa il report completo (`esito.stampaReport()`) e chiede se importare un altro file batch (`S/N`).
  7. Se il configuratore risponde `S`, il flusso riprende dal passo 2; se risponde `N`, ritorna al Menu Configuratore.
* **Flussi alternativi:**
  * **3a. Annullamento (`annulla` o `0`):** l'importazione termina senza modifiche.
  * **4a. File inesistente o non leggibile:** il sistema segnala l'errore con il percorso risolto e chiede se specificare un altro file (`S/N`).
  * **4b. Errori di sintassi, collisioni di nome o vincoli violati su uno o più blocchi:** il singolo blocco errato viene scartato e registrato in `EsitoImportazione.errori` con il numero di riga; i restanti blocchi validi del file vengono comunque importati regolarmente.

---

## 5. Requisiti Non Funzionali e Checklist Finale di Consegna (PDF pag. 28–30)

| ID | Requisito Non Funzionale | Soddisfazione nella Versione 5 |
| :--- | :--- | :--- |
| **RNF1** | **Processo incrementale/iterativo** | Nessuna classe del package `model` o `storage` è stata modificata rispetto a V4: la modalità batch è isolata nel nuovo package `it.unibs.ing.iniziative.batch` (`GestoreImportBatch`, `EsitoImportazione`), integrato da `ConfigurazioneController` e `MenuConfiguratore`. |
| **RNF4** | **Architettura interna MVC** | `GestoreImportBatch` non dipende dal package `ui` (nessun `System.in` né riferimento a `InputDati`), consentendo di agganciare facilmente un `FileChooser` di una futura GUI. |
| **RNF5** | **Design by Contract** | Invarianti formali verificati su `GestoreImportBatch` e `EsitoImportazione`, oltre a tutti i contratti ereditati da V1–V4, collaudati con `-ea` su `TestSuiteV5` (`7/7` superati, `60/60` complessivi su V1–V5). |

### Checklist completa Prima Parte del Progetto (Punti 1–6, pag. 28–30)
- [x] **Punto 1 – Documentazione evolutiva V1, V2, V3, V4, V5 (Casi d'Uso + Classi + Comportamentali con diff):** completa in tutte e 5 le cartelle `documentazione_v1` … `documentazione_v5`.
- [x] **Punto 2 – Diagrammi UML Globali V5 (senza evidenza modifiche):** `casi_uso_globale_v5.png`/`.svg` e `classi_globale_v5.png`/`.svg`.
- [x] **Punto 3 – Manuale di Installazione e Uso (V5):** `MANUALE_INSTALLAZIONE_E_USO_V5.md`.
- [x] **Punto 5 – Consegna software V1–V5 (`.java` + `.class` + `.jar`):** tutti e 5 i pacchetti compilati, impacchettati e collaudati.
- [x] **Punto 6 – Dataset dimostrativo persistente per la prova orale:** `ProgettoIngeSoftwareA-1_v5/dati_sistema.dat` generato e verificato (2 configuratori, 3 fruitori, 2 categorie, 3 proposte aperte, 2 confermate, 1 conclusa, 1 annullata, 1 ritirata).
- [ ] **Punto 4 – Unico file PDF finale da caricare su Moodle:** raccogliere i capitoli V1–V5 + Manuale in un unico PDF inserendo in copertina **nome, cognome, numero di matricola** di tutti gli autori (e riportarli anche nella nota Moodle insieme all'A.A. 2025-2026).
