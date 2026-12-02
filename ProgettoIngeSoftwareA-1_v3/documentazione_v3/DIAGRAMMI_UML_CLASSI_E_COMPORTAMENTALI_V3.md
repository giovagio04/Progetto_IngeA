# Documentazione Architetturale e UML – Versione 3 (V3)
## Diagramma UML delle Classi (con evidenza delle modifiche da V2) e Diagrammi Comportamentali

> **Insegnamento:** Ingegneria del Software (9 CFU) – A.A. 2025-2026 (Prof.ssa Marina Zanella)  
> **Ambito:** Prima Parte del Progetto – **Versione 3** (Punto 1, pag. 28 del PDF: *evidenza a colpo d'occhio delle integrazioni/modifiche apportate al diagramma delle classi della Versione 2 per ottenere quello della Versione 3*).

---

## 1. Sintesi delle Modifiche Strutturali da V2 a V3 (20 → 26 tipi)

Passando dalla Versione 2 alla Versione 3, il sistema passa da **20** a **26 tipi complessivi**, suddivisi in:
* **6 nuove classi (`«NuovoV3»`, in verde):** `MenuFruitore` (`ui`), `Fruitore`, `SpazioPersonale`, `Notifica`, `ArchivioProposte`, `TransizioneStato` (`model`);
* **8 tipi estesi (`«ModificatoV3»`, in giallo/ambra con membri marcati `[+V3]`):** `Main`, `MenuConfiguratore`, `ConfigurazioneController`, `DatiSistema`, `GestoreUtenti`, `Bacheca`, `Proposta`, `StatoProposta`;
* **12 tipi invariati da V1/V2 (in grigio chiaro):** `InputDati`, `MyMenu`, `GestorePersistenza`, `Utente`, `Configuratore`, `ConfigurazioneSistema`, `Categoria`, `Campo`, `ValidatoreNomeCampo`, `TipoCampo`, `RuoloCampoBase`, `ValoreCampo`.

| Tipo | Package | Stato in V3 | Dettaglio dell'integrazione rispetto a V2 |
| :--- | :--- | :---: | :--- |
| **`Fruitore`** | `model` | **`«NuovoV3»`** | Sottoclasse concreta di `Utente`; possiede per composizione (`1`) il proprio `SpazioPersonale`. |
| **`SpazioPersonale`** | `model` | **`«NuovoV3»`** | Contenitore privato e persistente delle notifiche ricevute dal fruitore, con generatore progressivo di `#ID` e rimozione selettiva. |
| **`Notifica`** | `model` | **`«NuovoV3»`** | Messaggio immutabile (`id`, `testo`, `dataRicezione`) recapitato automaticamente a seguito dei passaggi di stato. |
| **`ArchivioProposte`** | `model` | **`«NuovoV3»`** | Archivio storico persistente di tutte le proposte pubblicate (`APERTE`, `CONFERMATE`, `CONCLUSE`, `ANNULLATE`). |
| **`TransizioneStato`** | `model` | **`«NuovoV3»`** | Coppia immutabile `(StatoProposta, dataAssunzione)` per registrare ogni cambio di stato senza sovrascrivere i precedenti. |
| **`MenuFruitore`** | `ui` | **`«NuovoV3»`** | Interfaccia CLI del *front-end* riservata al `Fruitore` (bacheca, adesione, iscrizioni, spazio personale). |
| **`StatoProposta`** | `model` | **`«ModificatoV3»`** | Aggiunti i 3 nuovi stati `CONFERMATA`, `ANNULLATA` e `CONCLUSA`. |
| **`Proposta`** | `model` | **`«ModificatoV3»`** | Aggiunti `usernameAderenti : List<String>`, `cronologiaStati : List<TransizioneStato>`, `iscriviFruitore(...)`, `conferma(...)`, `annulla(...)`, `concludi(...)` e `schedaPerFruitore()`. |
| **`Bacheca`** | `model` | **`«ModificatoV3»`** | Aggiunti `rimuoviProposta(...)` (per rimozione automatica alla mezzanotte di scadenza) e `visualizzaBachecaPerUtente(...)`. |
| **`GestoreUtenti`** | `model` | **`«ModificatoV3»`** | Aggiunti `registraFruitore(...)` e `getFruitore(...)` sulla medesima mappa `utenti` *case-insensitive*, garantendo disgiunzione globale tra username di configuratori e fruitori. |
| **`DatiSistema`** | `storage` | **`«ModificatoV3»`** | Aggiunta composizione `1` verso `archivioProposte : ArchivioProposte` e metodo `aggiornaStatiEScadenze(LocalDate)`. |
| **`ConfigurazioneController`** | `controller` | **`«ModificatoV3»`** | Aggiunti i metodi di facciata per registrazione fruitori, adesioni, spazio personale, archivio proposte, scadenze e `svuotaProposteInSessione()`. |
| **`Main` / `MenuConfiguratore`** | `iniziative` / `ui` | **`«ModificatoV3»`** | Introdotto ciclo multi-utente in `Main` e consultazione interattiva dell'archivio in `MenuConfiguratore`. |

---

## 2. Diagramma UML delle Classi – Versione 3 (con evidenza modifiche da V2)

*(Nota di lettura: per mantenere leggibilità ottimale su 26 classi, sulle classi ereditate invariate da V1/V2 sono riportati gli attributi e i metodi chiave di contratto, mentre tutte le classi nuove o estese in V3 espongono l'elenco completo delle nuove firme `[+V3]`).*

![Diagramma UML delle Classi - Versione 3](./classi_v3.png)

---

## 3. Diagrammi UML Comportamentali (Opzionali) – Versione 3

### 3.1 Diagramma degli Stati UML di `Proposta` – Versione 3 (con evidenza modifiche da V2)
Evidenzia in verde i nuovi stati persistenti (`CONFERMATA`, `ANNULLATA`, `CONCLUSA`) e le transizioni automatiche allo scadere della mezzanotte:

![Diagramma degli Stati di Proposta - Versione 3](./stati_proposta_v3.png)

---

### 3.2 Diagramma di Sequenza UML – Adesione Fruitore, Scadenza Mezzanotte e Notifiche nello Spazio Personale (`UC19` + `UC22` + `UC21`/`UC23`)

![Diagramma di Sequenza Scadenze e Notifiche - Versione 3](./sequenza_scadenze_notifiche_v3.png)
