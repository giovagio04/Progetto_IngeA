# Manuale di Installazione e Uso – Piattaforma Gestione Iniziative (Versione 5)

> **Insegnamento:** Ingegneria del Software (9 CFU) – A.A. 2025-2026 (Prof.ssa Marina Zanella)  
> **Documento:** Manuale di installazione e uso dell'ultima versione (richiesto dal **Punto 3, pag. 29** del PDF di specifica).

---

## 1. Requisiti di Sistema e Installazione

### 1.1 Prerequisiti
* **Java Runtime Environment (JRE) / Java Development Kit (JDK):** versione **17 o superiore** (sviluppato e collaudato con OpenJDK 21).
* **Sistema Operativo:** Windows, macOS o Linux (applicazione Java *stand-alone* multipiattaforma da terminale/console).
* **Libreria esterna inclusa:** `lib/kibofplib-1.0.jar` (già posizionata nella cartella `lib/` di ciascuna versione).
* **Nessun DBMS esterno richiesto:** tutti i dati sono persistiti localmente nel file binario `dati_sistema.dat` nella directory di esecuzione.

### 1.2 Struttura della Cartella di Installazione (Versione 5)
```text
ProgettoIngeSoftwareA-1_v5/
├── GestioneIniziative_V5.jar          # File eseguibile pronto all'avvio
├── dati_sistema.dat                   # Stato persistente (include dataset dimostrativo per l'orale)
├── lib/
│   └── kibofplib-1.0.jar              # Libreria di supporto menu/input (Kibo)
├── batch_esempi/
│   └── completo.txt                   # File batch di esempio per l'importazione V5
├── documentazione_v5/                 # Documentazione UML, Casi d'Uso e questo Manuale
└── gestione_iniziative_v5/
    ├── src/main/java/...              # Codice sorgente Java (.java)
    └── out/...                        # Codice interpretabile compilato (.class)
```

### 1.3 Avvio dell'Applicazione (Modalità Consigliata)
Aprire un terminale nella cartella `ProgettoIngeSoftwareA-1_v5` ed eseguire:

```bash
java -ea -jar GestioneIniziative_V5.jar
```
*(Il flag `-ea` attiva le asserzioni Java per la verifica a runtime dei contratti Design by Contract — precondizioni, postcondizioni e invarianti di classe. Su Windows PowerShell, per garantire la perfetta visualizzazione dei caratteri accentati e del simbolo `€`, è possibile aggiungere `-Dfile.encoding=UTF-8`).*

### 1.4 Compilazione manuale da sorgente (Opzionale)
Qualora si desideri ricompilare i sorgenti da zero:
```bash
# Compilazione (Linux/macOS sostituire ';' con ':')
javac -encoding UTF-8 -cp lib/kibofplib-1.0.jar -d gestione_iniziative_v5/out <tutti_i_file_.java>

# Esecuzione diretta dalle classi compilate
java -ea -cp "gestione_iniziative_v5/out;lib/kibofplib-1.0.jar" it.unibs.ing.iniziative.Main

# Esecuzione della suite di collaudo automatico V5
java -ea -cp "gestione_iniziative_v5/out;lib/kibofplib-1.0.jar" it.unibs.ing.iniziative.TestSuiteV5
```

---

## 2. Guida all'Uso: Menu Principale d'Ingresso

All'avvio l'applicazione carica `dati_sistema.dat` (oppure avvia un sistema vergine se il file non esiste), aggiorna automaticamente eventuali proposte scadute allo scadere della mezzanotte e presenta il **Menu Principale**:

1. **`1` – Accedi (Login per Configuratori e Fruitori):** consente di entrare con le proprie credenziali nel *Back-end* (Configuratore) o nel *Front-end* (Fruitore).
2. **`2` – Registrazione nuovo Fruitore:** consente a un nuovo fruitore di scegliere uno username univoco e una password e di accedere subito al *Front-end*.
3. **`0` – Esci:** consolida lo stato su `dati_sistema.dat` e chiude l'applicazione.

---

## 3. Guida all'Uso del Back-end (Configuratore)

### 3.1 Primo Accesso e Credenziali Personali
* Per registrare un **nuovo configuratore autorizzato**, selezionare `1` (*Accedi*) e inserire le credenziali predefinite:
  * **Username:** `config`
  * **Password:** `config`
* Il sistema obbliga immediatamente a scegliere uno **username personale univoco** (diverso da `"config"` e da qualsiasi altro configuratore o fruitore) e una password personale, salvandoli subito su disco.
* **Solo al primo avvio assoluto** del sistema (quando `dati_sistema.dat` non esiste ancora), subito dopo la registrazione del primo configuratore il sistema inizializza automaticamente e fissa in modo immutabile gli **8 Campi Base** obbligatori (`Titolo`, `Numero di partecipanti`, `Termine ultimo di iscrizione`, `Luogo`, `Data`, `Ora`, `Quota individuale`, `Data conclusiva`).

### 3.2 Voci Operative del Menu Configuratore (V5)
1. **Gestione Categorie e Campi (Base, Comuni, Specifici):**
   * Visualizza gli 8 Campi Base immutabili.
   * Aggiunge, rimuove o cambia l'obbligatorietà dei **Campi Comuni** (condivisi da tutte le categorie; gestibili anche prima di creare categorie).
   * Crea o rimuove **Categorie** (rimozione a cascata dei relativi campi specifici) e gestisce i **Campi Specifici** di ciascuna categoria. Nessuna modifica o rimozione altera le proposte già create o pubblicate.
2. **Crea nuova Proposta di Iniziativa:**
   * Seleziona una categoria prevista e compila i campi (Base, Comuni e Specifici) con controllo immediato di formato (`dd/MM/yyyy` rigoroso, `HH:mm`, interi positivi, decimali `>= 0`) e congruenza cronologica:
     * `Termine ultimo di iscrizione > data odierna`;
     * `Data >= Termine ultimo di iscrizione + 2 giorni`;
     * `Data conclusiva >= Data`.
   * Consente di rivedere/modificare i campi dal riepilogo; se tutti i vincoli sono soddisfatti, la proposta passa automaticamente allo stato **`VALIDA`** e può essere **pubblicata subito** in bacheca oppure lasciata in attesa nella sessione corrente.
3. **Gestisci Proposte di Sessione e Pubblica in Bacheca:**
   * Elenca le proposte `VALIDE` create (interattivamente o via batch) nella sessione corrente, ne mostra la scheda e consente di pubblicarle in bacheca (`VALIDA → APERTA`), rivalutando la scadenza rispetto alla data di pubblicazione.
   * *Attenzione:* al logout (`0`), le proposte `VALIDE` non pubblicate vengono scartate e non salvate.
4. **Visualizza Bacheca delle Proposte Aperte:**
   * Mostra tutte le proposte `APERTE` raggruppate categoria per categoria, con possibilità di aprire la `schedaDettagliata()` di ciascuna.
5. **Visualizza Configurazione Globale Campi e Categorie:**
   * Stampa l'intero schema di campi base, campi comuni e categorie con i rispettivi campi specifici.
6. **Visualizza Archivio Proposte (Storico Stati e Aderenti):**
   * Mostra tutte le proposte storiche (`APERTE`, `CONFERMATE`, `CONCLUSE`, `ANNULLATE`, `RITIRATE`) con cronologia completa delle coppie `(Stato, Data)` ed elenco nominativo degli aderenti.
7. **Ritira Proposta Aperta o Confermata (Forza Maggiore):**
   * Elenca tutte le proposte `APERTE` o `CONFERMATE` la cui `Data` di svolgimento è strettamente futura (ritirabili fino alle ore `23:59` del giorno precedente `Data`).
   * Consente di inserire una motivazione opzionale; alla conferma porta la proposta a **`RITIRATA`**, la rimuove dalla bacheca se aperta, congela gli aderenti e invia automaticamente una notifica di ritiro nello Spazio Personale di ciascun iscritto.
8. **Importa Dati in Modalità Batch da File (V5):**
   * Chiede il percorso (relativo, es. `batch_esempi/completo.txt`, o assoluto) di uno o più file di testo strutturato, li valida ed importa salvando subito i dati e stampando un report dettagliato di conteggi, avvisi ed errori per riga.
9. **`0` – Esci (Logout):** svuota eventuali proposte non pubblicate, salva i dati e riporta al Menu Principale.

---

## 4. Formato dei File per l'Importazione Batch (V5)

I file batch sono file di testo semplice (codifica **UTF-8**). Le righe vuote e le righe che iniziano con `#` o `//` vengono ignorate come commenti. Ogni elemento da importare inizia con un'intestazione tra parentesi quadre seguita da coppie `chiave: valore`:

| Intestazione Blocco | Chiavi Supportate | Note |
| :--- | :--- | :--- |
| `[CAMPO_COMUNE]` | `nome` *(obb.)*, `descrizione`, `obbligatorio` (`true`/`false`/`si`/`no`), `tipo` (`STRINGA`, `INTERO`, `DECIMALE`, `DATA`, `ORA`, `BOOLEANO`) | Rifiutato in caso di collisione di nome con altri campi o categorie. |
| `[CATEGORIA]` | `nome` *(obb.)*, `descrizione` | Diventa la categoria corrente per i blocchi `[CAMPO_SPECIFICO]` che la seguono immediatamente. |
| `[CAMPO_SPECIFICO]` | `categoria` *(opz. se precede `[CATEGORIA]`)*, `nome` *(obb.)*, `descrizione`, `obbligatorio`, `tipo` | Associato alla categoria indicata (o all'ultima `[CATEGORIA]` dichiarata). |
| `[PROPOSTA]` | `categoria` *(obb.)*, `pubblica_subito` (`true`/`false`, default `false`), più i nomi esatti degli 8 Campi Base e degli eventuali Campi Comuni/Specifici della categoria | Valida tutti i vincoli e i formati (`gg/mm/aaaa`, `hh:mm`, `ResolverStyle.STRICT`). Se `pubblica_subito: true` pubblica subito in Bacheca; se `false` la inserisce tra le proposte valide di sessione. |

### Esempio minimo di file batch (estratto da `batch_esempi/completo.txt`)
```ini
[CAMPO_COMUNE]
nome: Sponsor Tecnico
descrizione: Eventuale sponsor dell'evento
obbligatorio: false
tipo: STRINGA

[CATEGORIA]
nome: Ciclismo
descrizione: Escursioni ciclistiche amatoriali

[CAMPO_SPECIFICO]
nome: Casco Rigido Obbligatorio
descrizione: Obbligo del casco omologato
obbligatorio: true
tipo: BOOLEANO

[PROPOSTA]
categoria: Ciclismo
pubblica_subito: true
Titolo: Giro Ciclistico delle Colline
Numero di partecipanti: 12
Termine ultimo di iscrizione: 20/11/2027
Luogo: Piazza Garibaldi, Brescia
Data: 25/11/2027
Ora: 08:30
Quota individuale: 15.00
Data conclusiva: 25/11/2027
Casco Rigido Obbligatorio: true
Sponsor Tecnico: Cicli Sport BS
```

---

## 5. Guida all'Uso del Front-end (Fruitore)

Dopo la registrazione (`2` dal Menu Principale) o il login (`1`), il Fruitore accede al **Menu Fruitore**:

1. **Visualizza Bacheca Proposte Aperte (per Categoria):** consulta tutte le iniziative `APERTE` divise per categoria (con indicatore `[SEI ISCRITTO]` e disponibilità posti) e può aprire la scheda completa dell'iniziativa.
2. **Aderisci a una Proposta Aperta:** iscrive se stesso (massimo 1 iscrizione per iniziativa) entro le ore `23:59` del `Termine ultimo di iscrizione` e fino al raggiungimento del `Numero di partecipanti` previsto.
3. **Disdici Iscrizione a una Proposta Aperta:** cancella la propria adesione da una proposta `APERTA` entro le `23:59` del `Termine ultimo di iscrizione` (liberando il posto e potendosi re-iscrivere entro lo stesso termine).
4. **Visualizza Iniziative a cui sei Iscritto:** riepilogo personale delle iniziative (aperte, confermate, concluse, annullate o ritirate) a cui il fruitore ha aderito.
5. **Accedi allo Spazio Personale:** legge in modo privato e persistente tutte le notifiche ricevute (promemoria di conferma con data/ora/luogo/importo, avvisi di annullamento o di ritiro per forza maggiore) e può cancellarle selettivamente indicando il rispettivo `#ID`.
6. **`0` – Esci (Logout):** salva i dati e ritorna al Menu Principale.

---

## 6. Dataset Dimostrativo per la Prova Orale (Punto 6, pag. 30)

Nella cartella `ProgettoIngeSoftwareA-1_v5` è già pronto il file persistente `dati_sistema.dat` popolato tramite `PreparaDatiDemoOrale` con tutti i dati richiesti per la dimostrazione in aula senza lunghi tempi di digitazione:

| Entità | Credenziali / Contenuti pronti in `dati_sistema.dat` |
| :--- | :--- |
| **Configuratori (2 + default)** | `marco_cfg` / `pass123` • `elena_cfg` / `pass123` *(più `config` / `config` per mostrare la registrazione di un nuovo configuratore)* |
| **Fruitori (3)** | `luca_fru` / `pass123` • `sara_fru` / `pass123` • `paolo_fru` / `pass123` |
| **Categorie (2)** | `Gite`, `Sport` *(con campi comuni e campi specifici già configurati)* |
| **Proposte (8 totali)** | **3 `APERTE`** in bacheca • **2 `CONFERMATE`** • **1 `CONCLUSA`** • **1 `ANNULLATA`** • **1 `RITIRATA`** *(con notifiche già presenti negli Spazi Personali e storico completo in `ArchivioProposte`)* |
| **File Batch di prova** | `batch_esempi/completo.txt` *(pronto da importare dal vivo con l'opzione `8` del Menu Configuratore)* |
