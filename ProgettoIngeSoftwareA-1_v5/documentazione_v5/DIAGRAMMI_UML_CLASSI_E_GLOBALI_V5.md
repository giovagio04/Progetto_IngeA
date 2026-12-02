# Documentazione Architetturale e UML – Versione 5 (V5)
## Diagrammi Evolutivi (V4 → V5) e Diagrammi UML Globali (Punto 2, pag. 28)

> **Insegnamento:** Ingegneria del Software (9 CFU) – A.A. 2025-2026 (Prof.ssa Marina Zanella)  
> **Ambito:** Prima Parte del Progetto – **Versione 5 (Versione Finale)** (Punti 1 e 2 di pag. 28 del PDF di specifica).

---

## 1. Parte A – Evoluzione Strutturale da V4 a V5 (da 26 a 28 tipi)

La Versione 5 introduce un nuovo package dedicato **`it.unibs.ing.iniziative.batch`** contenente **2 nuove classi** (`«NuovoV5»`, in verde) e integra soltanto **2 classi esistenti** (`«ModificatoV5»`, in giallo/ambra), lasciando completamente intatti tutti i **24 tipi** di dominio, storage e *front-end* ereditati da V1–V4:

| Tipo | Package | Stato in V5 | Integrazione rispetto a V4 |
| :--- | :--- | :---: | :--- |
| **`GestoreImportBatch`** | `batch` *(nuovo package)* | **`«NuovoV5»`** | Motore di parsing ed elaborazione file batch (`[CAMPO_COMUNE]`, `[CATEGORIA]`, `[CAMPO_SPECIFICO]`, `[PROPOSTA]`), con parsing rigoroso `ResolverStyle.STRICT` e rispetto di tutti i vincoli di dominio e DBC. |
| **`EsitoImportazione`** | `batch` *(nuovo package)* | **`«NuovoV5»`** | Oggetto di riepilogo con contatori per tipologia, lista `nuoveProposteValide`, elenco errori/avvisi per riga e metodo `stampaReport()`. |
| **`ConfigurazioneController`** | `controller` | **`«ModificatoV5»`** | Aggiunto `importaDaFileBatch(File, Configuratore, LocalDate) : EsitoImportazione` con inserimento automatico in `proposteValideInSessione` delle proposte valide non pubblicate subito. |
| **`MenuConfiguratore`** | `ui` | **`«ModificatoV5»`** | Aggiunta voce 8 del menu e metodo `importaDatiBatch()` con supporto all'importazione sequenziale di uno o più file. |
| Altri 24 tipi (`model`, `storage`, `ui`, `Main`) | vari | `Invariati da V1–V4` | Nessuna modifica strutturale. |

### 1.1 Diagramma UML delle Classi – Versione 5 (con evidenza modifiche da V4)
![Diagramma UML delle Classi - Versione 5](./classi_v5.png)

### 1.2 Diagramma di Sequenza UML – Importazione Batch Multi-File (`UC26`) *(Opzionale)*
![Diagramma di Sequenza Importazione Batch - Versione 5](./sequenza_import_batch_v5.png)

---

## 2. Parte B – Diagrammi UML GLOBALI del Sistema Completo (V1–V5)
*(Richiesti esplicitamente dal **Punto 2 di pag. 28** del PDF: relativi a tutte le funzionalità progressivamente aggiunte versione dopo versione, **senza** evidenziare le integrazioni/modifiche apportate tra versioni).*

### 2.1 Diagramma UML Globale dei Casi d'Uso (`UC1` – `UC26`)
Rappresenta in stile grafico uniforme tutti i **26 Casi d'Uso** e i **2 Attori** (`Configuratore` e `Fruitore`) della piattaforma completa:

![Diagramma UML Globale dei Casi d'Uso - V1..V5](./casi_uso_globale_v5.png)

---

### 2.2 Diagramma UML Globale delle Classi (28 tipi in 6 package)
Rappresenta in stile grafico uniforme l'intera architettura finale a 6 package (`it.unibs.ing.iniziative`, `ui`, `controller`, `batch`, `storage`, `model`) comprensiva di tutti i **28 tipi** di produzione e delle loro relazioni:

![Diagramma UML Globale delle Classi - V1..V5](./classi_globale_v5.png)
