# Documentazione di Progetto – Versione 2 (V2)
## Casi d'Uso (con evidenza delle integrazioni rispetto a V1), Requisiti Aggiuntivi e Requisiti Non Funzionali

> **Insegnamento:** Ingegneria del Software (9 CFU) – A.A. 2025-2026 (Prof.ssa Marina Zanella)  
> **Ambito:** Prima Parte del Progetto – **Versione 2** (Estensione incrementale di V1 con creazione e validazione automatica delle proposte, pubblicazione in bacheca per categoria e archivio persistente delle proposte aperte; l'accesso resta riservato al **solo Configuratore**).

---

## 1. Quadro Sinottico dell'Evoluzione dei Casi d'Uso (V1 → V2)

Come richiesto dalla traccia (pag. 28, punto 1), la tabella e il diagramma seguenti rendono immediatamente visibili a colpo d'occhio le integrazioni e modifiche apportate alla Versione 1 per ottenere la Versione 2:

| Codice | Caso d'Uso | Stato in V2 | Sintesi rispetto a V1 |
| :--- | :--- | :---: | :--- |
| **UC1 – UC3** | Autenticazione, Credenziali personali, Inizializzazione automatica Campi Base | `INVARIATO DA V1` | Nessuna modifica (accesso ancora riservato al solo Configuratore). |
| **UC4 – UC11** | Gestione Campi Comuni, Categorie e Campi Specifici | `INVARIATO DA V1` *(garanzia V2)* | Flussi utente identici a V1; in V2 diventa operativa la garanzia di isolamento: modifiche o rimozioni **non alterano** le proposte già create/pubblicate. |
| **UC12** | Visualizzazione Categorie e Campi | `INVARIATO DA V1` | Identico a V1. |
| **UC13** | Chiusura sessione e uscita dall'applicazione | **`[MODIFICATO IN V2]`** | **Integrato:** avvisa il configuratore e **non salva** su memoria persistente le proposte *valide* rimaste in sessione ma non pubblicate in bacheca. |
| **UC14** | Creazione e validazione Proposta di iniziativa | **`[NUOVO IN V2]`** | Compilazione dei campi (Base, Comuni, Specifici) di una categoria prevista e assegnazione automatica dello stato `VALIDA`. |
| **UC15** | Pubblicazione Proposta valida in Bacheca | **`[NUOVO IN V2]`** | Passaggio di stato `VALIDA → APERTA` (immediato o differito in sessione), registrazione data di pubblicazione e salvataggio persistente in bacheca. |
| **UC16** | Visualizzazione Bacheca per Categoria | **`[NUOVO IN V2]`** | Consultazione (riservata ai configuratori in V2) delle proposte aperte suddivise categoria per categoria e delle relative schede dettagliate. |

---

## 2. Attori del Sistema (Versione 2)

| Attore | Tipologia | Stato rispetto a V1 | Ruolo nella Versione 2 |
| :--- | :--- | :---: | :--- |
| **Configuratore** | Primario (unico attore anche in V2) | `INVARIATO DA V1` *(responsabilità estese)* | Oltre a tutte le funzioni strutturali di V1, propone iniziative afferenti alle categorie previste (`UC14`), ne richiede la pubblicazione in bacheca (`UC15`) e consulta il contenuto della bacheca per categoria (`UC16`). |

---

## 3. Diagramma UML dei Casi d'Uso – Versione 2 (con evidenza modifiche da V1)

Nel diagramma seguente (generato tramite **PlantUML + Kroki.io**: `casi_uso_v2.puml` → `casi_uso_v2.png` / `casi_uso_v2.svg`):
* i casi d'uso **bianchi/grigi** sono ereditati senza variazioni da V1;
* il caso d'uso **giallo/ambra (`«ModificatoV2»`)** indica l'integrazione apportata a `UC13`;
* i casi d'uso **verdi (`«NuovoV2»`)** nel package `Gestione Proposte e Bacheca [NUOVO IN V2]` rappresentano le nuove funzionalità introdotte in V2.

![Diagramma UML dei Casi d'Uso - Versione 2](./casi_uso_v2.png)

---

## 4. Requisiti Aggiuntivi e Scelte Implementative di V2 (`[NUOVI IN V2]`)

Oltre ai requisiti aggiuntivi `RA1`–`RA5` già fissati in V1 (che restano integralmente validi), per la Versione 2 si documentano le seguenti scelte progettuali (cfr. **Nota 3** pag. 21, **Nota 8** pag. 23 e **Nota 10** pag. 24):

1. **`[NUOVO V2]` RA_V2.1 – Modellazione esplicita dello stato `INCOMPLETA` (`StatoProposta`):** Oltre agli stati di dominio `VALIDA` e `APERTA` citati nella specifica, è stato introdotto lo stato interno `INCOMPLETA` come stato iniziale di una proposta appena istanziata (o non conforme ai vincoli). Una proposta passa automaticamente a `VALIDA` solo a seguito della verifica positiva di tutti i campi obbligatori e di tutti i vincoli di congruenza.
2. **`[NUOVO V2]` RA_V2.2 – Controllo di congruenza sui Campi Base e assenza di controlli sui campi ridondanti (Nota 3, pag. 21):** Il sistema valida rigorosamente il tipo di ogni campo compilato (`TipoCampo`, con parsing calendario/orario `ResolverStyle.STRICT` che rifiuta date inesistenti come `31/04` o `29/02` in anni non bisestili e orari non validi come `24:00`, e simbolo valutario `€` applicato esclusivamente a `Quota individuale`) e la congruenza logica dei Campi Base:
   * `Titolo` e `Luogo` non vuoti;
   * `Numero di partecipanti` intero strettamente positivo (`> 0`);
   * `Quota individuale` numerica non negativa (`>= 0.00`, ammessa spesa nulla `0`);
   * `Ora` sintatticamente valida nel formato 24 ore (`HH:mm`);
   * `Termine ultimo di iscrizione` strettamente successivo alla data corrente (`> oggi`);
   * `Data` (inizio) successiva di almeno `GIORNI_MINIMI_PREAVVISO = 2` giorni rispetto a `Termine ultimo di iscrizione` (costante parametrica predisposta per l'*Estensione Futura* di pag. 26);
   * `Data conclusiva` coincidente o successiva a `Data` (`>= Data`).
   Come prescritto dalla **Nota 3**, non viene invece effettuato alcun controllo semantico di ridondanza sui campi comuni o specifici (es. `Durata`).
3. **`[NUOVO V2]` RA_V2.3 – Rivalutazione della validità all'atto della pubblicazione (Nota 8, pag. 23):** Per supportare anche il caso in cui una sessione di lavoro resti aperta oltre la mezzanotte, prima di pubblicare in bacheca una proposta `VALIDA` il sistema rivaluta che `Termine ultimo di iscrizione` sia ancora strettamente successivo alla data effettiva di pubblicazione; in caso contrario la proposta torna nello stato `INCOMPLETA` e la pubblicazione viene rifiutata.
4. **`[NUOVO V2]` RA_V2.4 – Isolamento delle proposte tramite copia difensiva (`ValoreCampo`):** Ogni valore assegnato a una proposta incapsula una copia immutabile del descrittore `Campo` fotografato al momento della creazione (`campo.asImmutabile()`). Eventuali modifiche successive all'obbligatorietà, aggiunte/rimozioni di campi comuni o specifici o la rimozione stessa della categoria non alterano in alcun modo le proposte già create o pubblicate in bacheca (le proposte di categorie rimosse restano consultabili in una sezione dedicata *"Altre categorie archiviate"* della bacheca).
5. **`[NUOVO V2]` RA_V2.5 – Revisione pre-validazione e parcheggio temporaneo in sessione:** Durante la creazione di una proposta il configuratore può rivedere/correggere singoli campi prima della conferma, e una volta ottenuta una proposta `VALIDA` può scegliere se pubblicarla subito in bacheca (`«extend»` verso `UC15`) oppure mantenerla nella lista volatile di sessione (`proposteValideInSessione` nel Controller) per pubblicarla in un secondo momento prima del logout.

---

## 5. Specifica Testuale dei Casi d'Uso – Versione 2

### 5.1 Casi d'Uso ereditati da V1 (`UC1` – `UC12`)
* **`UC1` (Autenticazione), `UC2` (Credenziali personali), `UC3` (Fissaggio Campi Base), `UC12` (Visualizzazione struttura):** restano **identici** alla specifica testuale di V1.
* **`UC4`–`UC6` (Gestione Campi Comuni) e `UC7`–`UC11` (Gestione Categorie e Campi Specifici):** mantengono flussi principali e alternativi identici a V1, con la seguente integrazione sulle postcondizioni divenuta operativa in V2:
  > **`[INTEGRAZIONE V2 sulle Postcondizioni di UC4–UC11]`:** L'aggiunta, modifica di obbligatorietà o rimozione di campi comuni/specifici e l'aggiunta o rimozione di categorie **non hanno alcun effetto sulle proposte già create in sessione o già pubblicate in bacheca**, divenendo operative esclusivamente per le proposte create successivamente alla modifica.

---

### 5.2 Casi d'Uso Modificati rispetto a V1

#### UC13 – Chiusura Sessione e Uscita dall'Applicazione **`[MODIFICATO IN V2]`**
* **Attore primario:** Configuratore
* **Precondizioni:** Il configuratore ha una sessione attiva nel Menu Configuratore.
* **Postcondizioni:**
  * Tutti i dati persistenti (credenziali, campi, categorie e proposte `APERTE` pubblicate in bacheca con relativa data di pubblicazione) sono consolidati su `dati_sistema.dat`.
  * **`[MODIFICATO V2]`:** Tutte le proposte nello stato `VALIDA` create nella sessione corrente ma **non pubblicate in bacheca** vengono scartate e **non** vengono salvate in memoria persistente.
* **Flusso principale:**
  1. Il configuratore seleziona l'opzione `0` (*Esci*) dal menu principale.
  2. **`[NUOVO PASSO V2]`:** Il sistema controlla se esistono proposte `VALIDE` in attesa nella sessione corrente (`!getProposteValideInSessione().isEmpty()`); in caso affermativo, mostra un avviso informando il configuratore del numero di proposte valide non pubblicate che non verranno salvate.
  3. Il sistema salva l'oggetto `DatiSistema` (comprensivo della `Bacheca` delle sole proposte `APERTE`) su `dati_sistema.dat`, scarta la collezione volatile di sessione e termina l'esecuzione.

---

### 5.3 Nuovi Casi d'Uso introdotti nella Versione 2

#### UC14 – Creazione e validazione di una Proposta di iniziativa **`[NUOVO IN V2]`**
* **Attore primario:** Configuratore
* **Descrizione:** Il configuratore descrive una nuova proposta di iniziativa afferente a una delle categorie previste, compilando i relativi campi (base, comuni e specifici); il sistema ne verifica i vincoli e le assegna automaticamente lo stato `VALIDA`.
* **Precondizioni:** Il configuratore è autenticato con credenziali personali e i campi base sono fissati.
* **Postcondizioni (Successo):** È stata creata un'istanza di `Proposta` a cui il sistema ha assegnato automaticamente lo stato `VALIDA`, registrata nella sessione di lavoro corrente del configuratore (oppure già passata ad `APERTA` se attivata l'estensione `UC15`).
* **Postcondizioni (Fallimento / Abbandono):** Nessuna proposta viene registrata né in sessione né in bacheca.
* **Punti di estensione:**
  * *EP1 – Pubblicazione immediata:* una volta che la proposta ha acquisito lo stato `VALIDA`, se il configuratore richiede di pubblicarla subito → esegue **UC15**.
* **Flusso principale:**
  1. Dal menu principale il configuratore seleziona *"Crea nuova Proposta di Iniziativa"*.
  2. Il sistema elenca le categorie attualmente presenti e chiede di selezionare la categoria di appartenenza.
  3. Il configuratore seleziona una categoria prevista.
  4. Il sistema recupera la scheda campi completa della categoria (8 Campi Base + eventuali Campi Comuni + eventuali Campi Specifici) e richiede sequenzialmente il valore per ciascun campo, controllando in tempo reale il formato del `TipoCampo`, l'obbligatorietà e la coerenza cronologica delle date (`Termine ultimo di iscrizione > oggi`, `Data >= Termine + 2 giorni`, `Data conclusiva >= Data`).
  5. Il configuratore inserisce i valori per i campi obbligatori ed eventualmente per quelli facoltativi (che può lasciare vuoti premendo Invio).
  6. Il sistema mostra il riepilogo completo dei campi compilati e chiede se il configuratore desidera modificare qualche valore prima della validazione finale.
  7. Il configuratore conferma i dati inseriti (`N` alla richiesta di modifica).
  8. Il sistema esegue la validazione complessiva dei vincoli (`validaVincoli`), assegna automaticamente alla proposta lo stato **`VALIDA`**, la inserisce nelle proposte valide della sessione corrente e notifica il successo.
  9. Il sistema chiede se si desidera pubblicare immediatamente la proposta in bacheca (*[Punto di estensione EP1: se `Sì`, attiva UC15; se `No`, la proposta resta memorizzata nella sessione corrente]*).
* **Flussi alternativi:**
  * **2a. Nessuna categoria presente nel sistema:**
    1. Il sistema segnala che non esiste alcuna categoria prevista e invita a crearne almeno una tramite la gestione categorie; il caso d'uso termina.
  * **4a. Formato del dato o vincolo temporale non rispettato durante l'input:**
    1. Il sistema segnala immediatamente la violazione (es. numero non intero/non positivo, data inesistente, termine non futuro, scarto inferiore a 2 giorni) e consente al configuratore di reinserire il valore del campo.
    2. Se la modifica di una data rende incongruente una data già inserita (es. nuovo `Termine` troppo vicino a `Data`), il sistema richiede contestualmente l'aggiornamento della data dipendente.
  * **6a. Modifica volontaria di uno o più campi dal riepilogo:**
    1. Il configuratore risponde `Sì`, seleziona il numero del campo da aggiornare e inserisce il nuovo valore; il flusso ripete il riepilogo al passo 6 finché il configuratore conferma (`0` o `No`).
  * **8a. Proposta non valida (`INCOMPLETA` per vincoli violati o campi obbligatori mancanti):**
    1. Il sistema mantiene la proposta nello stato `INCOMPLETA`, elenca tutti gli errori riscontrati e chiede se il configuratore desidera correggere i campi.
    2. Se il configuratore accetta (`Sì`), corregge il campo selezionato e il flusso torna al passo 8; se rifiuta (`No`), la proposta viene scartata e il caso d'uso termina senza salvataggi.

---

#### UC15 – Pubblicazione di una Proposta valida in Bacheca **`[NUOVO IN V2]`**
* **Attore primario:** Configuratore
* **Descrizione:** Dietro richiesta del configuratore (contestualmente a `UC14` tramite `«extend»` oppure selezionandola dalle proposte valide in attesa nella sessione), una proposta `VALIDA` viene pubblicata in bacheca, passando nello stato `APERTA` e venendo salvata in modo persistente insieme alla data di pubblicazione.
* **Precondizioni:** Il configuratore è autenticato ed esiste almeno una proposta nello stato `VALIDA` nella sessione corrente (appena validata in `UC14` o selezionata dal menu di sessione).
* **Postcondizioni (Successo):**
  * La proposta è passata dallo stato `VALIDA` allo stato **`APERTA`**.
  * È registrata la `dataPubblicazione` pari alla data corrente.
  * La proposta è inserita nella `Bacheca` (archivio persistente delle proposte aperte), rimossa dall'elenco temporaneo delle proposte in attesa di sessione e salvata in forma persistente su `dati_sistema.dat`.
* **Postcondizioni (Fallimento / Annullamento):** La proposta non viene inserita in bacheca.
* **Flusso principale (invocazione dal menu proposte di sessione):**
  1. Dal menu principale il configuratore seleziona *"Gestisci Proposte di Sessione e Pubblica in Bacheca"*.
  2. Il sistema elenca le proposte `VALIDE` create nella sessione corrente e non ancora pubblicate (`0` per tornare indietro).
  3. Il configuratore seleziona la proposta desiderata.
  4. Il sistema mostra la scheda dettagliata della proposta e chiede conferma per la pubblicazione in bacheca (`S/N`).
  5. Il configuratore conferma (`Sì`).
  6. Il sistema rivaluta che il `Termine ultimo di iscrizione` sia ancora strettamente successivo alla data odierna di pubblicazione (**Nota 8**).
  7. Il sistema transiziona la proposta allo stato **`APERTA`**, imposta la data di pubblicazione odierna, la aggiunge alla `Bacheca`, la rimuove dalle proposte temporanee di sessione e salva immediatamente i dati su `dati_sistema.dat`, mostrando conferma a video.
* *(Nota: quando attivato come `«extend»` di `UC14`, il flusso esegue direttamente i passi 5–7 sulla proposta appena validata).*
* **Flussi alternativi:**
  * **2a. Nessuna proposta valida in sessione:** il sistema informa che non vi sono proposte valide in attesa di pubblicazione e termina il caso d'uso.
  * **3a / 5a. Annullamento (`0` o `No` alla conferma):** la proposta rimane nello stato `VALIDA` all'interno della sessione corrente senza essere pubblicata.
  * **6a. Termine ultimo di iscrizione non più successivo alla data di pubblicazione (Nota 8, pag. 23):**
    1. Il sistema rileva che la data di pubblicazione ha raggiunto o superato il `Termine ultimo di iscrizione`.
    2. La proposta passa nello stato `INCOMPLETA`, viene rimossa dall'elenco delle proposte valide di sessione (`proposteValideInSessione`), la pubblicazione in bacheca viene rifiutata e il sistema notifica l'errore al configuratore.

---

#### UC16 – Visualizzazione della Bacheca per Categoria **`[NUOVO IN V2]`**
* **Attore primario:** Configuratore *(in V2 la bacheca è visibile ai soli configuratori; sarà esposta anche ai fruitori a partire da V3)*
* **Descrizione:** Il configuratore visualizza tutte le proposte `APERTE` presenti in bacheca, organizzate categoria per categoria, con possibilità di consultare la scheda completa di ciascuna proposta.
* **Precondizioni:** Il configuratore è autenticato con credenziali personali e i campi base sono fissati.
* **Postcondizioni:** Nessuna modifica allo stato del sistema (*operazione di sola lettura*).
* **Flusso principale:**
  1. Dal menu principale il configuratore seleziona *"Visualizza Bacheca delle Proposte Aperte"*.
  2. Il sistema mostra per ciascuna categoria prevista l'elenco delle proposte `APERTE` ad essa afferenti (indicando titolo, data inizio, termine iscrizioni, data di pubblicazione e autore, oppure segnalando l'assenza di proposte per quella categoria), oltre a un'eventuale sezione per proposte aperte la cui categoria sia stata rimossa successivamente.
  3. Il sistema chiede se il configuratore desidera visualizzare la scheda dettagliata (tutti i valori dei campi base, comuni e specifici e la data di pubblicazione) di una proposta in bacheca (`S/N`).
  4. Se il configuratore accetta (`Sì`), seleziona la proposta dall'elenco numerato (`0` per annullare) e il sistema ne stampa la scheda completa, ripetendo la richiesta finché l'utente risponde `No`.
* **Flussi alternativi:**
  * **2a. Bacheca completamente vuota:** il sistema informa che non è presente alcuna proposta aperta in bacheca e termina il caso d'uso senza chiedere la selezione del dettaglio.

---

## 6. Requisiti Non Funzionali e Checklist "Da Fare" per la Versione 2

### 6.1 Evoluzione dei Requisiti Non Funzionali in V2 (PDF pag. 18)

| ID | Requisito Non Funzionale | Come è soddisfatto/esteso nella Versione 2 |
| :--- | :--- | :--- |
| **RNF1** | **Processo incrementale/iterativo** (estensione senza modifica distruttiva) | Tutte le classi e funzionalità di V1 sono preservate; V2 introduce `Proposta`, `ValoreCampo`, `StatoProposta` e `Bacheca` estendendo `DatiSistema`, `ConfigurazioneController` e `MenuConfiguratore`. |
| **RNF2 / RNF3** | **Java** e architettura esterna **stand-alone** | Utilizzo di `java.time.LocalDate`, `LocalTime`, `ChronoUnit` per l'aritmetica esatta del calendario e dell'orologio di sistema (Nota 6, pag. 22) su singola JVM. |
| **RNF4** | **Architettura interna MVC** (isolamento UI e gestione stato di sessione) | Le proposte `VALIDE` non pubblicate risiedono esclusivamente in `ConfigurazioneController.proposteValideInSessione` (stato applicativo di sessione), mentre `DatiSistema` contiene solo la `Bacheca` persistente: sostituire la CLI con una GUI lascia intatta anche la regola di non-salvataggio di fine sessione. |
| **RNF5** | **Design by Contract e Information Hiding** | Nuovi invarianti formali su `ValoreCampo` (`campo != null && campo.isImmutabile()`), `Proposta` (`(stato == APERTA) <==> (dataPubblicazione != null)`), `Bacheca` (`forall p: p.getStato() == APERTA && p.getDataPubblicazione() != null`) e `DatiSistema`, verificati con `-ea` su 15 test automatici. |
| **RNF6** | **Persistenza dell'archivio proposte aperte senza DBMS** | Serializzazione automatica dell'intera `Bacheca` (valori tipizzati dei campi e `dataPubblicazione`) entro `dati_sistema.dat`, mentre `proposteValideInSessione` non viene serializzata. |

---

### 6.2 Checklist delle "Cose Non Funzionali / Documentali" da fare per chiudere V2 (PDF pag. 28–29)

- [x] **1. Casi d'Uso V2 (diagramma UML + specifica testuale + requisiti aggiuntivi) con evidenza delle modifiche da V1:** completati in questo documento e nei file `documentazione_v2/casi_uso_v2.png` / `.svg` / `.puml`.
- [x] **2. Diagramma UML delle Classi della V2 (con evidenza grafica delle aggiunte rispetto a V1):** completato in `documentazione_v2/classi_v2.png` / `.svg` / `.puml` e descritto in `DIAGRAMMI_UML_CLASSI_E_COMPORTAMENTALI_V2.md`.
- [x] **3. (Opzionale ma consigliato per V2) Diagrammi comportamentali di V2:** completati sia il *Diagramma degli Stati UML di `Proposta`* (`stati_proposta_v2.png`) sia il *Diagramma di Sequenza di Creazione e Pubblicazione in Bacheca* (`sequenza_proposta_bacheca_v2.png`).
- [x] **4. Consegna software V2 (Sorgente + Interpretabile + Eseguibile):** già pronta in `ProgettoIngeSoftwareA-1_v2`:
  * Codice sorgente: `gestione_iniziative_v2/src/main/java/...`
  * Codice interpretabile (`.class`): `gestione_iniziative_v2/out/...`
  * Codice eseguibile (`.jar`): `GestioneIniziative_V2.jar` (`java -ea -jar GestioneIniziative_V2.jar`)
