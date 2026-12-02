# Documentazione Architetturale e UML – Versione 4 (V4)
## Diagramma UML delle Classi (con evidenza delle modifiche da V3) e Diagrammi Comportamentali

> **Insegnamento:** Ingegneria del Software (9 CFU) – A.A. 2025-2026 (Prof.ssa Marina Zanella)  
> **Ambito:** Prima Parte del Progetto – **Versione 4** (Punto 1, pag. 28 del PDF: *evidenza a colpo d'occhio delle integrazioni/modifiche apportate al diagramma delle classi della Versione 3 per ottenere quello della Versione 4*).

---

## 1. Sintesi delle Modifiche Strutturali da V3 a V4 (26 → 26 tipi)

La Versione 4 costituisce una conferma diretta della solidità dell'architettura incrementale (**RNF1**): **non è stata necessaria alcuna nuova classe** (`0` nuovi tipi). Tutte le nuove funzionalità sono state implementate estendendo esattamente **7 tipi esistenti** (`«ModificatoV4»`, in giallo/ambra con firme marcate `[+V4]`), mentre i restanti **19 tipi** sono rimasti invariati rispetto a V1–V3:

| Tipo | Package | Stato in V4 | Integrazione rispetto a V3 |
| :--- | :--- | :---: | :--- |
| **`StatoProposta`** | `model` | **`«ModificatoV4»`** | Aggiunto il valore enumerativo **`RITIRATA`**. |
| **`Proposta`** | `model` | **`«ModificatoV4»`** | Aggiunti `disdiciFruitore(String, LocalDate)`, `isRitirabile(LocalDate)`, `ritira(LocalDate)` e aggiornato `checkInvariant()` per `RITIRATA`. |
| **`ArchivioProposte`** | `model` | **`«ModificatoV4»`** | Aggiunto `getProposteRitirabili(LocalDate)`. |
| **`DatiSistema`** | `storage` | **`«ModificatoV4»`** | Aggiunto `ritiraProposta(Proposta, LocalDate, String)` (sincronizza scadenze, rimuove da `Bacheca` se aperta, transiziona a `RITIRATA`, invia notifiche agli aderenti). |
| **`ConfigurazioneController`** | `controller` | **`«ModificatoV4»`** | Aggiunti `disdiciIscrizioneFruitore(...)`, `getProposteRitirabili(...)` e `ritiraProposta(...)`. |
| **`MenuFruitore`** | `ui` | **`«ModificatoV4»`** | Aggiunta voce 3 del menu e metodo `disdiciIscrizione()`. |
| **`MenuConfiguratore`** | `ui` | **`«ModificatoV4»`** | Aggiunta voce 7 del menu e metodo `ritiraPropostaForzaMaggiore()`. |
| Altri 19 tipi | vari | `Invariati da V1–V3` | Nessuna modifica strutturale. |

---

## 2. Diagramma UML delle Classi – Versione 4 (con evidenza modifiche da V3)

![Diagramma UML delle Classi - Versione 4](./classi_v4.png)

---

## 3. Diagrammi UML Comportamentali (Opzionali) – Versione 4

### 3.1 Diagramma degli Stati UML di `Proposta` – Versione 4 (Ciclo di Vita Completo)
Evidenzia in verde il nuovo stato terminale `RITIRATA` (raggiungibile sia da `APERTA` sia da `CONFERMATA` entro il giorno precedente `Data`) e la nuova auto-transizione di disdetta `disdiciFruitore` su `APERTA`:

![Diagramma degli Stati di Proposta - Versione 4](./stati_proposta_v4.png)

---

### 3.2 Diagramma di Sequenza UML – Disdetta Fruitore (`UC24`) e Ritiro Configuratore (`UC25`)

![Diagramma di Sequenza Disdetta e Ritiro - Versione 4](./sequenza_disdetta_ritiro_v4.png)
