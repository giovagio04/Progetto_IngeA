# Documentazione Architetturale e UML – Versione 2 (V2)
## Diagramma UML delle Classi (con evidenza delle modifiche da V1) e Diagrammi Comportamentali

> **Insegnamento:** Ingegneria del Software (9 CFU) – A.A. 2025-2026 (Prof.ssa Marina Zanella)  
> **Ambito:** Prima Parte del Progetto – **Versione 2** (Punto 1, pag. 28 del PDF: *rendere evidenti a colpo d'occhio le integrazioni/modifiche apportate al diagramma delle classi della versione precedente per ottenere quello della versione corrente*).

---

## 1. Sintesi delle Modifiche Strutturali da V1 a V2 (16 → 20 tipi)

Nessuna classe della Versione 1 è stata rimossa o snaturata (**RNF1**). L'evoluzione architetturale da V1 a V2 consiste esattamente in **4 nuovi tipi di dominio** (`«NuovoV2»`, evidenziati in **verde**) e **4 classi estese** (`«ModificatoV2»`, evidenziate in **giallo/ambra** con membri marcati **`[+V2]`**):

| Elemento | Package | Stato in V2 | Dettaglio dell'integrazione rispetto a V1 |
| :--- | :--- | :---: | :--- |
| **`Proposta`** | `model` | **`«NuovoV2»`** | Entità centrale che associa `Categoria`, `Configuratore` autore, mappa ordinata di `ValoreCampo`, `StatoProposta` e `dataPubblicazione`; incapsula `validaVincoli(...)` e `pubblicaInBacheca(...)` (con costante parametrica `GIORNI_MINIMI_PREAVVISO = 2`). |
| **`ValoreCampo`** | `model` | **`«NuovoV2»`** | Value-holder tipizzato che lega uno **snapshot immutabile** del `Campo` (`campo.asImmutabile()`) al valore compilato (`Object`), isolando le proposte da qualsiasi futura modifica a categorie o campi. |
| **`StatoProposta`** | `model` | **`«NuovoV2»`** | Enumerazione degli stati del ciclo di vita in V2: `INCOMPLETA`, `VALIDA`, `APERTA`. |
| **`Bacheca`** | `model` | **`«NuovoV2»`** | Archivio persistente delle sole proposte nello stato `APERTA` (con invariante formale e consultazione raggruppata per categoria). |
| **`DatiSistema`** | `storage` | **`«ModificatoV2»`** | Aggiunta composizione `1` verso `bacheca : Bacheca` (serializzata su `dati_sistema.dat`). |
| **`ConfigurazioneController`** | `controller` | **`«ModificatoV2»`** | Aggiunta collezione volatile di sessione `proposteValideInSessione : List<Proposta>` (non serializzata, scartata a fine sessione) e metodi di validazione/pubblicazione/consultazione bacheca. |
| **`MenuConfiguratore`** | `ui` | **`«ModificatoV2»`** | Aggiunto riferimento `autore : Configuratore` e flussi interattivi per creazione proposta, gestione proposte di sessione e visualizzazione bacheca. |
| **`InputDati`** | `ui` | **`«ModificatoV2»`** | Aggiunti metodi di lettura per campi facoltativi (`leggi*Opzionale`) e `leggiValorePerCampo(Campo)`. |
| Tutte le altre 12 classi/enum/interfacce | vari | `Invariato da V1` | Ereditate senza modifiche strutturali dalla Versione 1. |

---

## 2. Diagramma UML delle Classi – Versione 2 (con evidenza modifiche da V1)

![Diagramma UML delle Classi - Versione 2](./classi_v2.png)

### Razionale architetturale delle scelte di V2
* **Separazione netta tra stato persistente (`DatiSistema.bacheca`) e stato di sessione (`ConfigurazioneController.proposteValideInSessione`):** poiché `proposteValideInSessione` appartiene al Controller e non a `DatiSistema`, il requisito di specifica *"Al termine di una sessione di lavoro del configuratore, una proposta valida creata dallo stesso ma non pubblicata in bacheca non viene salvata"* è garantito strutturalmente dall'architettura, indipendentemente dal tipo di interfaccia utente (CLI o futura GUI).
* **Isolamento da modifiche successive tramite composizione su snapshot (`ValoreCampo *-- Campo`):** quando `Proposta.assegnaValore(campo, valore)` istanzia un `ValoreCampo`, quest'ultimo salva `campo.asImmutabile()`. Di conseguenza, cambiare l'obbligatorietà o rimuovere un campo comune/specifico (o persino l'intera `Categoria`) lascia intatte le proposte già create o pubblicate.

---

## 3. Diagrammi UML Comportamentali (Opzionali) – Versione 2

### 3.1 Diagramma degli Stati UML di `Proposta` (`StatoProposta`)
Mostra l'intero ciclo di vita di una proposta nella Versione 2, inclusa l'assegnazione automatica dello stato `VALIDA`, il ritorno a `INCOMPLETA` in caso di scadenza a cavallo della mezzanotte (**Nota 8**, pag. 23), lo scarto a fine sessione e la transizione persistente verso `APERTA`:

![Diagramma degli Stati di Proposta - Versione 2](./stati_proposta_v2.png)

---

### 3.2 Diagramma di Sequenza UML – Creazione, Validazione e Pubblicazione in Bacheca (`UC14` + `UC15`)

![Diagramma di Sequenza Creazione e Pubblicazione Proposta - Versione 2](./sequenza_proposta_bacheca_v2.png)
