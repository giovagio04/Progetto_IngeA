# Documentazione Architetturale e UML – Versione 1 (V1)
## Diagramma UML delle Classi e Diagramma UML di Sequenza (Primo Avvio)

> **Insegnamento:** Ingegneria del Software (9 CFU) – A.A. 2025-2026 (Prof.ssa Marina Zanella)  
> **Ambito:** Prima Parte del Progetto – **Versione 1** (Punto 1, pag. 28 del PDF di specifica).

---

## 1. Architettura Interna a Livelli (MVC + Storage)

Per soddisfare il requisito non funzionale **RNF4** (*isolamento dell'interfaccia utente testuale rispetto a una futura sostituzione con una GUI*, pag. 18 e pag. 25), la Versione 1 è organizzata in **5 package** con dipendenze strettamente monodirezionali dall'esterno verso il dominio:

| Package | Ruolo Architetturale | Classi / Interfacce / Enum (16 tipi totali in V1) |
| :--- | :--- | :--- |
| `it.unibs.ing.iniziative` | Bootstrap applicativo | `Main` |
| `it.unibs.ing.iniziative.ui` | *Presentation Layer* (CLI + Kibo) | `MenuConfiguratore`, `InputDati`, `MyMenu` |
| `it.unibs.ing.iniziative.controller` | *Application / Controller Layer* | `ConfigurazioneController` |
| `it.unibs.ing.iniziative.storage` | *Persistence Layer* | `DatiSistema`, `GestorePersistenza` |
| `it.unibs.ing.iniziative.model` | *Domain Layer* (Puro, con contratti DBC) | `Utente` *(abstract)*, `Configuratore`, `GestoreUtenti`, `ConfigurazioneSistema`, `Categoria`, `Campo`, `ValidatoreNomeCampo` *(interface)*, `TipoCampo` *(enum)*, `RuoloCampoBase` *(enum)* |

---

## 2. Diagramma UML delle Classi – Versione 1

Il diagramma seguente (conforme a UML 2.5, allineato 1:1 alle firme compilate del codice Java di V1) mostra attributi, visibilità, modificatori (`{final}`, `{static}`, `abstract`), metodi principali e relazioni di ereditarietà, realizzazione, composizione, associazione e dipendenza.

![Diagramma UML delle Classi - Versione 1](./classi_v1.png)

### Scelte progettuali chiave evidenziate nel Diagramma delle Classi di V1
1. **Gerarchia estensibile `Utente` → `Configuratore`:** `Utente` è definita fin da V1 come classe astratta dotata di `username` e `password`, predisponendo l'introduzione non distruttiva della sottoclasse `Fruitore` nella futura Versione 3 (**RNF1**).
2. **Immutabilità profonda e Information Hiding sui Campi Base:** `ConfigurazioneSistema` incapsula `campiBase` (`0..8`) restituendo viste non modificabili (`Collections.unmodifiableList`), mentre ogni istanza `Campo` base ha `immutabile = true` (`asImmutabile()`), sollevando `UnsupportedOperationException` su qualsiasi tentativo di mutazione.
3. **Inversione di dipendenza tramite `ValidatoreNomeCampo`:** `Categoria` risiede nel package `model` e non dipende dal package `storage`; tuttavia, per impedire che chiamate dirette a `Categoria.aggiungiCampoSpecifico(...)` violino l'univocità globale dei nomi, `DatiSistema` implementa l'interfaccia di dominio `ValidatoreNomeCampo` e si registra come validatore contestuale della categoria.
4. **Contratti DBC (`checkInvariant()`):** tutte le classi di dominio e `DatiSistema` espongono `checkInvariant()`, invocato nelle asserzioni Java (`-ea`) prima e dopo ogni mutazione di stato.

---

## 3. Diagramma UML Comportamentale (Opzionale) – Sequenza di Primo Avvio (`UC1` + `UC2` + `UC3`)

Il seguente Diagramma di Sequenza UML illustra l'interazione completa tra oggetti al **primo avvio assoluto** dell'applicazione (assenza di `dati_sistema.dat`, login con credenziali predefinite `config`/`config`, registrazione obbligatoria delle credenziali personali e fissaggio automatico e persistente degli 8 Campi Base):

![Diagramma di Sequenza Primo Avvio - Versione 1](./sequenza_primo_avvio_v1.png)
