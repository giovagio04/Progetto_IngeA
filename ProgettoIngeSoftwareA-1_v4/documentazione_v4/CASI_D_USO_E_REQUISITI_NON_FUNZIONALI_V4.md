# Documentazione di Progetto – Versione 4 (V4)
## Casi d'Uso (con evidenza delle modifiche da V3), Requisiti Aggiuntivi e Requisiti Non Funzionali

> **Insegnamento:** Ingegneria del Software (9 CFU) – A.A. 2025-2026 (Prof.ssa Marina Zanella)  
> **Ambito:** Prima Parte del Progetto – **Versione 4** (Disdetta iscrizione da parte del **Fruitore** con possibilità di re-iscrizione entro il termine, e ritiro eccezionale per cause di forza maggiore da parte del **Configuratore** di proposte `APERTE` o `CONFERMATE` con stato `RITIRATA`, rimozione da bacheca se aperta, notifiche automatiche negli spazi personali e conservazione storica in archivio).

---

## 1. Quadro Sinottico dell'Evoluzione dei Casi d'Uso (V3 → V4)

| Codice | Caso d'Uso | Attore | Stato in V4 | Sintesi rispetto a V3 |
| :--- | :--- | :--- | :---: | :--- |
| **UC1 – UC16, UC18, UC20, UC22, UC23** | Autenticazione, Struttura, Creazione/Pubblicazione Proposte, Bacheca, Scadenze, Cancellazione Notifiche | Cfg / Fru | `INVARIATI DA V1–V3` | Nessuna modifica ai flussi operativi. |
| **UC17** | Visualizzazione Archivio Proposte | Configuratore | **`[MODIFICATO IN V4]`** | Espone ora anche lo stato **`RITIRATA`**, la data del ritiro e l'elenco congelato degli aderenti al momento del ritiro. |
| **UC19** | Adesione a una Proposta aperta | Fruitore | **`[MODIFICATO IN V4]`** | Un fruitore che ha disdetto tramite `UC24` può iscriversi nuovamente alla stessa proposta entro le 23:59 del termine; i posti liberati da disdette tornano disponibili. |
| **UC21** | Consultazione Spazio Personale | Fruitore | **`[MODIFICATO IN V4]`** | Visualizza ora anche gli avvisi automatici di **ritiro** generati da `UC25` (comprensivi di eventuale motivazione). |
| **UC24** | Disdetta iscrizione da una Proposta aperta | **Fruitore** | **`[NUOVO IN V4]`** | Rimozione dall'elenco aderenti di una proposta `APERTA` fino alle 23:59 del `Termine ultimo di iscrizione`. |
| **UC25** | Ritiro Proposta aperta o confermata (forza maggiore) | **Configuratore** | **`[NUOVO IN V4]`** | Ritiro eccezionale fino alle 23:59 del giorno precedente `Data`, passaggio a `RITIRATA`, rimozione da `Bacheca` se aperta, congelamento aderenti e notifica a tutti gli iscritti. |

---

## 2. Diagramma UML dei Casi d'Uso – Versione 4 (con evidenza modifiche da V3)

*(Per mantenere compattezza e leggibilità, i casi d'uso strutturali invariati da V1 sono raggruppati in `UC4..UC6` e `UC7..UC11`, mentre tutti i casi d'uso modificati o nuovi in V4 sono evidenziati in ambra e verde).*

![Diagramma UML dei Casi d'Uso - Versione 4](./casi_uso_v4.png)

---

## 3. Requisiti Aggiuntivi e Scelte Implementative introdotti in V4 (`[NUOVI IN V4]`)

1. **`[NUOVO V4]` RA_V4.1 – Sincronizzazione preventiva delle scadenze prima del ritiro (`UC25`):** Prima di valutare se una proposta è ritirabile (`isRitirabile`), `DatiSistema.ritiraProposta(...)` invoca `aggiornaStatiEScadenze(dataRitiro)` (`«include» UC22`). In questo modo, una proposta `APERTA` già scaduta a mezzanotte con iscritti insufficienti transita correttamente ad `ANNULLATA` e non può mai essere impropriamente ritirata.
2. **`[NUOVO V4]` RA_V4.2 – Motivazione opzionale del ritiro per forza maggiore:** Durante `UC25` il configuratore può facoltativamente inserire una motivazione testuale (es. *"Chiusura straordinaria museo"*), che viene inclusa automaticamente nella notifica recapitata nello `SpazioPersonale` di tutti gli aderenti.
3. **`[NUOVO V4]` RA_V4.3 – Finestra temporale esatta di disdetta e ritiro:**
   * **Disdetta (`UC24`):** ammessa per proposte `APERTE` finché `!dataOggi.isAfter(termineIscrizione)` (cioè fino alle ore `23:59` del giorno indicato in `Termine ultimo di iscrizione`).
   * **Ritiro (`UC25`):** ammesso per proposte `APERTE` o `CONFERMATE` finché `dataRitiro.isBefore(dataInizio)` (cioè fino alle ore `23:59` del giorno precedente quello indicato in `Data`).

---

## 4. Specifica Testuale dei Nuovi Casi d'Uso – Versione 4

*(I casi d'uso `UC1`–`UC23` restano definiti come in V1–V3, con le estensioni di visualizzazione su `UC17`, `UC19` e `UC21` riassunte nella tabella di Sezione 1).*

---

### UC24 – Disdetta iscrizione da una Proposta aperta **`[NUOVO IN V4]`**
* **Attore primario:** Fruitore
* **Descrizione:** Un fruitore che aveva aderito a una proposta `APERTA` cancella la propria iscrizione entro le 23:59 del `Termine ultimo di iscrizione`, liberando il posto e mantenendo la facoltà di iscriversi nuovamente entro il medesimo termine.
* **Precondizioni:** Fruitore autenticato nel *front-end* (`MenuFruitore`); scadenze aggiornate (`UC22`).
* **Postcondizioni (Successo):** Lo username del fruitore è rimosso da `usernameAderenti` della proposta selezionata, il posto torna disponibile e la modifica è salvata in modo persistente su `dati_sistema.dat`.
* **Postcondizioni (Fallimento / Annullamento):** L'elenco aderenti della proposta resta invariato.
* **Flusso principale:**
  1. Dal Menu Fruitore l'attore seleziona *"Disdici Iscrizione a una Proposta Aperta"*.
  2. Il sistema filtra le proposte attualmente `APERTE` in `Bacheca` a cui il fruitore è iscritto e ne stampa l'elenco numerato con termine di iscrizione e numero di aderenti (`0` per annullare).
  3. Il fruitore seleziona la proposta da cui intende disiscriversi.
  4. Il sistema richiede conferma esplicita (`S/N`).
  5. Il fruitore conferma (`S`).
  6. Il sistema verifica che la proposta sia `APERTA`, che `dataOggi <= Termine ultimo di iscrizione` e che il fruitore risulti iscritto (`disdiciFruitore`), quindi rimuove lo username da `usernameAderenti`, salva su `dati_sistema.dat` e conferma la disdetta ricordando la possibilità di re-iscrizione entro il termine.
* **Flussi alternativi:**
  * **2a. Nessuna proposta aperta a cui il fruitore sia iscritto:** il sistema avvisa che non ci sono iscrizioni disdicibili (ricordando che la disdetta è ammessa solo su proposte `APERTE` entro il termine) e termina il caso d'uso.
  * **3a / 5a. Annullamento (`0` o `N`):** l'iscrizione rimane attiva.
  * **6a. Termine scaduto o proposta non più `APERTA`:** il sistema rifiuta la disdetta mostrando il messaggio di errore.

---

### UC25 – Ritiro Proposta aperta o confermata (forza maggiore) **`[NUOVO IN V4]`**
* **Attore primario:** Configuratore
* **Descrizione:** Per cause eccezionali di forza maggiore, il configuratore ritira una proposta nello stato `APERTA` o `CONFERMATA` fino alle ore 23:59 del giorno precedente la data indicata nel campo `Data`.
* **Precondizioni:** Configuratore autenticato nel *back-end* (`MenuConfiguratore`).
* **Postcondizioni (Successo):**
  * La proposta è transitata nello stato **`RITIRATA`** e la coppia `(RITIRATA, dataRitiro)` è aggiunta a `cronologiaStati` nell'`ArchivioProposte` persistente senza cancellare gli stati precedenti.
  * Se la proposta era `APERTA`, è stata rimossa dalla `Bacheca`.
  * L'elenco degli aderenti coincide con quello presente prima del ritiro ed è **congelato definitivamente** (non può più cambiare).
  * Tutti i fruitori che avevano aderito hanno ricevuto automaticamente una `Notifica` di ritiro nel proprio `SpazioPersonale`.
  * Lo stato aggiornato è salvato su `dati_sistema.dat`.
* **Relazioni:** `«include»` **UC22**.
* **Flusso principale:**
  1. Dal Menu Configuratore l'attore seleziona *"Ritira Proposta Aperta o Confermata (Forza Maggiore)"*.
  2. Il sistema esegue `UC22` e ricava tramite `getProposteRitirabili(oggi)` tutte le proposte in stato `APERTA` o `CONFERMATA` per cui `oggi < Data`, elencandole con stato, data di svolgimento e numero di aderenti da notificare (`0` per annullare).
  3. Il configuratore seleziona la proposta da ritirare.
  4. Il sistema mostra `schedaDettagliata()`, richiede una motivazione testuale opzionale e chiede conferma definitiva del ritiro (`S/N`).
  5. Il configuratore conferma (`S`).
  6. Il sistema esegue `ritiraProposta(selezionata, oggi, motivo)`: rimuove la proposta dalla `Bacheca` se era `APERTA`, la transiziona a **`RITIRATA`** registrando la data in archivio, invia la notifica a ciascun aderente nello `SpazioPersonale`, salva subito su `dati_sistema.dat` e conferma l'esito.
* **Flussi alternativi:**
  * **2a. Nessuna proposta ritirabile:** il sistema informa che non esistono proposte `APERTE` o `CONFERMATE` con data di svolgimento futura e termina il caso d'uso.
  * **3a / 5a. Annullamento (`0` o `N`):** nessuna modifica effettuata.
  * **6a. Data di svolgimento già raggiunta (`oggi >= Data`) o stato non ritirabile:** il sistema rifiuta il ritiro e segnala l'errore.

---

## 5. Requisiti Non Funzionali e Checklist per la Versione 4

| ID | Requisito Non Funzionale | Soddisfazione nella Versione 4 |
| :--- | :--- | :--- |
| **RNF1** | **Processo incrementale/iterativo** | Nessuna nuova classe aggiunta (`26` tipi come in V3): tutte le nuove funzionalità di V4 sono state introdotte estendendo pulitamente **7 classi/enum esistenti** senza modificare alcuna funzionalità di V1–V3. |
| **RNF4** | **Architettura MVC** | Le nuove interazioni UI vivono solo in `MenuFruitore.disdiciIscrizione()` e `MenuConfiguratore.ritiraPropostaForzaMaggiore()`; la logica di dominio resta isolata in `Proposta`, `ArchivioProposte` e `DatiSistema`. |
| **RNF5** | **Design by Contract (DBC)** | `Proposta.checkInvariant()` aggiornato per includere `RITIRATA` tra gli stati pubblicati con `dataPubblicazione != null`, coerenza di `cronologiaStati`, e verifica di postcondizioni su `disdiciFruitore` (`!isIscritto`) e `ritira` (`stato == RITIRATA`); collaudato con `-ea` su `TestSuiteV4` (`10/10` superati). |
| **RNF6** | **Persistenza senza DBMS** | `ArchivioProposte` salva integralmente lo stato `RITIRATA`, la data del ritiro, gli aderenti congelati e le notifiche negli spazi personali su `dati_sistema.dat`. |

### Checklist completamento pacchetto V4 (PDF pag. 28–29)
- [x] **1. Casi d'Uso V4 (UML + testuali + requisiti aggiuntivi) con evidenza delle modifiche da V3:** completati in questo documento e in `casi_uso_v4.png` / `.svg` / `.puml`.
- [x] **2. Diagramma UML delle Classi della V4 (con evidenza delle modifiche da V3):** completato in `classi_v4.png` / `.svg` / `.puml` e descritto in `DIAGRAMMI_UML_CLASSI_E_COMPORTAMENTALI_V4.md`.
- [x] **3. Diagrammi comportamentali opzionali V4:** completati `stati_proposta_v4.png` (ciclo di vita completo con `RITIRATA` e `disdiciFruitore`) e `sequenza_disdetta_ritiro_v4.png`.
- [x] **4. Consegna software V4 (`.java` + `.class` + `GestioneIniziative_V4.jar`):** pronta e verificata in `ProgettoIngeSoftwareA-1_v4`.
