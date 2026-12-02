package it.unibs.ing.iniziative.ui;

import it.unibs.ing.iniziative.controller.ConfigurazioneController;
import it.unibs.ing.iniziative.model.Campo;
import it.unibs.ing.iniziative.model.Categoria;
import it.unibs.ing.iniziative.model.TipoCampo;
import it.unibs.ing.iniziative.storage.DatiSistema;

import java.util.List;

/**
 * Gestisce la vista (interfaccia utente da console) per il configuratore.
 * Fa parte del Presentation Layer e delega l'intera logica applicativa
 * e di gestione dello stato al ConfigurazioneController.
 */
public class MenuConfiguratore {

    private final ConfigurazioneController controller;

    /**
     * Costruttore primario che riceve il controller.
     * @param controller il controller applicativo
     */
    public MenuConfiguratore(ConfigurazioneController controller) {
        assert controller != null : "Precondizione violata: il controller non può essere nullo";
        this.controller = controller;
    }

    /**
     * Costruttore di retrocompatibilità che accetta direttamente DatiSistema.
     * @param dati il contenitore dei dati di sistema
     */
    public MenuConfiguratore(DatiSistema dati) {
        this(new ConfigurazioneController(dati));
    }

    /**
     * Procedura di primo avvio: carica automaticamente gli 8 campi base obbligatori previsti
     * dalla specifica (Titolo, Numero di partecipanti, Termine ultimo di iscrizione, Luogo,
     * Data, Ora, Quota individuale, Data conclusiva) e li fissa in modo immutabile e persistente,
     * mostrando all'utente la conferma e il riepilogo.
     */
    public void eseguiCaricamentoCampiBaseAutomatico() {
        System.out.println("\n=======================================================");
        System.out.println("   CONFIGURAZIONE INIZIALE DEI CAMPI BASE (PRIMO AVVIO) ");
        System.out.println("=======================================================");
        System.out.println("Al primo avvio vengono caricati automaticamente gli 8 campi base obbligatori");
        System.out.println("e condivisi da tutte le categorie previsti dalla specifica.");
        //System.out.println("Attenzione: una volta fissati, i campi base saranno IMMUTABILI per sempre.\n");

        boolean ok = controller.inizializzaCampiBasePredefiniti();
        if (ok) {
            try {
                controller.salvaDati();
                System.out.println("Campi base caricati e salvati in modo persistente con successo!\n");
            } catch (Exception e) {
                System.out.println("Attenzione: errore nel salvataggio dei campi base: " + e.getMessage());
            }
        } else {
            System.out.println("Campi base già fissati in precedenza.\n");
        }

        System.out.println("ELENCO DEI CAMPI BASE PREDEFINITI FISSATI:");
        List<Campo> base = controller.getCampiBase();
        for (int i = 0; i < base.size(); i++) {
            Campo c = base.get(i);
            System.out.println(" [" + (i + 1) + "/8] Campo base: " + c.getNome());
            System.out.println("       Significato: " + c.getDescrizione());
            System.out.println("       Tipo di dato: " + c.getTipo().getDescrizione() + " | Obbligatorio: " + (c.isObbligatorio() ? "Sì" : "No"));
        }
        System.out.println("-------------------------------------------------------\n");
    }

    public void esegui() {
        String[] voci = {
            "Visualizza Campi Base (Immutabili)",
            "Gestisci Campi Comuni",
            "Gestisci Categorie e Campi Specifici",
            "Visualizza Configurazione Completa"
        };
        MyMenu menu = new MyMenu("MENU CONFIGURATORE", voci);
        boolean esci = false;
        while (!esci) {
            int scelta = menu.scegli();
            switch (scelta) {
                case 1:
                    visualizzaCampiBase();
                    break;
                case 2:
                    gestisciCampiComuni();
                    break;
                case 3:
                    gestisciCategorie();
                    break;
                case 4:
                    visualizzaConfigurazioneCompleta();
                    break;
                case 0:
                    esci = true;
                    break;
            }
        }
    }

    // -------------------------------------------------------------
    // GESTIONE CAMPI BASE
    // -------------------------------------------------------------
    private void visualizzaCampiBase() {
        System.out.println("\n--- ELENCO CAMPI BASE (CONDIVISI E IMMUTABILI) ---");
        System.out.println("Nota: I campi base sono fissati al primo avvio e non modificabili.");
        List<Campo> base = controller.getCampiBase();
        for (int i = 0; i < base.size(); i++) {
            System.out.println((i + 1) + ". " + base.get(i).toStringSenzaDescrizione());
        }
    }

    // -------------------------------------------------------------
    // GESTIONE CAMPI COMUNI
    // -------------------------------------------------------------
    private void gestisciCampiComuni() {
        String[] voci = {
            "Visualizza campi comuni",
            "Aggiungi nuovo campo comune",
            "Rimuovi campo comune",
            "Modifica obbligatorietà campo comune"
        };
        MyMenu menu = new MyMenu("GESTIONE CAMPI COMUNI", voci);
        boolean indietro = false;
        while (!indietro) {
            int sc = menu.scegli();
            switch (sc) {
                case 1:
                    elencaCampiComuni();
                    break;
                case 2:
                    aggiungiCampoComune();
                    break;
                case 3:
                    rimuoviCampoComune();
                    break;
                case 4:
                    modificaObbligatorietaCampoComune();
                    break;
                case 0:
                    indietro = true;
                    break;
            }
        }
    }

    private void elencaCampiComuni() {
        System.out.println("\n--- Campi Comuni Attualmente Configurate ---");
        List<Campo> comuni = controller.getCampiComuni();
        if (comuni.isEmpty()) {
            System.out.println("(Nessun campo comune configurato)");
        } else {
            for (int i = 0; i < comuni.size(); i++) {
                System.out.println((i + 1) + ". " + comuni.get(i).toString());
            }
        }
    }

    private void salvaStatoPersistente() {
        try {
            controller.salvaDati();
        } catch (Exception e) {
            System.out.println("Avviso: Impossibile salvare immediatamente le modifiche: " + e.getMessage());
        }
    }

    private void aggiungiCampoComune() {
        System.out.println("\n--- Aggiunta Campo Comune ---");
        String nome = InputDati.leggiStringaNonVuota("Nome del campo: ");

        if (controller.haCampoBase(nome)) {
            System.out.println("Errore: Il nome '" + nome + "' coincide con un campo base già esistente.");
            return;
        }
        if (controller.haCampoComune(nome)) {
            System.out.println("Errore: Un campo comune con il nome '" + nome + "' esiste già.");
            return;
        }
        if (controller.haCampoSpecificoInQualcheCategoria(nome)) {
            System.out.println("Errore: Il nome '" + nome + "' è già utilizzato come campo specifico in una categoria esistente.");
            return;
        }
        if (controller.esisteCategoria(nome)) {
            System.out.println("Errore: Il nome '" + nome + "' coincide con il nome di una categoria già esistente.");
            return;
        }

        String desc = InputDati.leggiStringa("Descrizione o nota (opzionale): ");
        TipoCampo tipo = InputDati.scegliTipoCampo();
        boolean obb = InputDati.yesOrNo("Il campo deve essere obbligatorio?");

        if (controller.aggiungiCampoComune(nome, desc, obb, tipo)) {
            salvaStatoPersistente();
            System.out.println("Campo comune '" + nome + "' aggiunto con successo.");
        } else {
            System.out.println("Errore durante l'aggiunta del campo comune.");
        }
    }

    private void rimuoviCampoComune() {
        System.out.println("\n--- Rimozione Campo Comune ---");
        List<Campo> comuni = controller.getCampiComuni();
        if (comuni.isEmpty()) {
            System.out.println("Nessun campo comune disponibile da rimuovere.");
            return;
        }
        elencaCampiComuni();
        int sc = InputDati.leggiIntero("Seleziona il numero del campo comune da rimuovere [1-" + comuni.size() + ", 0 per annullare]: ", 0, comuni.size());
        if (sc == 0) {
            return;
        }
        String nome = comuni.get(sc - 1).getNome();
        if (controller.rimuoviCampoComune(nome)) {
            salvaStatoPersistente();
            System.out.println("Campo comune '" + nome + "' rimosso con successo.");
        } else {
            System.out.println("Campo comune non trovato.");
        }
    }

    private void modificaObbligatorietaCampoComune() {
        System.out.println("\n--- Modifica Obbligatorietà Campo Comune ---");
        List<Campo> comuni = controller.getCampiComuni();
        if (comuni.isEmpty()) {
            System.out.println("Nessun campo comune configurato.");
            return;
        }
        elencaCampiComuni();
        int sc = InputDati.leggiIntero("Seleziona il numero del campo comune da modificare [1-" + comuni.size() + ", 0 per annullare]: ", 0, comuni.size());
        if (sc == 0) {
            return;
        }
        Campo campo = comuni.get(sc - 1);
        String nome = campo.getNome();
        System.out.println("Stato attuale: " + (campo.isObbligatorio() ? "Obbligatorio" : "Facoltativo"));
        boolean nuovoStato = InputDati.yesOrNo("Nuovo stato: Deve essere obbligatorio?");
        if (controller.modificaObbligatorietaCampoComune(nome, nuovoStato)) {
            salvaStatoPersistente();
            System.out.println("Obbligatorietà del campo '" + campo.getNome() + "' aggiornata a: " + (nuovoStato ? "Obbligatorio" : "Facoltativo"));
        } else {
            System.out.println("Errore durante la modifica dell'obbligatorietà.");
        }
    }

    // -------------------------------------------------------------
    // GESTIONE CATEGORIE E CAMPI SPECIFICI
    // -------------------------------------------------------------
    private void gestisciCategorie() {
        String[] voci = {
            "Visualizza elenco categorie",
            "Crea nuova categoria",
            "Rimuovi categoria",
            "Aggiungi campo specifico a una categoria",
            "Rimuovi campo specifico da una categoria",
            "Modifica obbligatorietà campo specifico"
        };
        MyMenu menu = new MyMenu("GESTIONE CATEGORIE E CAMPI SPECIFICI", voci);
        boolean indietro = false;
        while (!indietro) {
            int sc = menu.scegli();
            switch (sc) {
                case 1:
                    elencaCategorie();
                    break;
                case 2:
                    creaNuovaCategoria();
                    break;
                case 3:
                    rimuoviCategoria();
                    break;
                case 4:
                    aggiungiCampoSpecifico();
                    break;
                case 5:
                    rimuoviCampoSpecifico();
                    break;
                case 6:
                    modificaObbligatorietaCampoSpecifico();
                    break;
                case 0:
                    indietro = true;
                    break;
            }
        }
    }

    private void elencaCategorie() {
        System.out.println("\n--- Categorie Registrate ---");
        List<Categoria> cats = controller.getCategorie();
        if (cats.isEmpty()) {
            System.out.println("(Nessuna categoria presente)");
        } else {
            for (int i = 0; i < cats.size(); i++) {
                Categoria cat = cats.get(i);
                System.out.println((i + 1) + ". " + cat.getNome() + 
                        (!cat.getDescrizione().isEmpty() ? " (" + cat.getDescrizione() + ")" : "") +
                        " [Campi specifici: " + cat.getCampiSpecifici().size() + "]");
            }
        }
    }

    private void creaNuovaCategoria() {
        System.out.println("\n--- Creazione Nuova Categoria ---");
        String nome = InputDati.leggiStringaNonVuota("Nome della nuova categoria: ");
        if (controller.esisteCategoria(nome)) {
            System.out.println("Attenzione: esiste già una categoria con il nome '" + nome + "'.");
            return;
        }
        if (controller.haCampoBase(nome) || controller.haCampoComune(nome) || controller.haCampoSpecificoInQualcheCategoria(nome)) {
            System.out.println("Attenzione: il nome '" + nome + "' è già utilizzato da un campo (base, comune o specifico). Ogni nome deve essere univoco.");
            return;
        }

        String desc = InputDati.leggiStringa("Descrizione della categoria (opzionale): ");
        Categoria nuovaCat = new Categoria(nome, desc);

        // Possibilità di definire campi specifici contestualmente alla creazione
        boolean aggiungiSubito = InputDati.yesOrNo("Desideri inserire subito dei campi specifici per questa categoria?");
        while (aggiungiSubito) {
            String nomeCampo = InputDati.leggiStringaNonVuota("Nome campo specifico: ");
            if (controller.isNomeCampoPresenteInCategoria(nuovaCat, nomeCampo)) {
                System.out.println("Attenzione: il nome '" + nomeCampo + "' è già usato come campo base, comune o specifico.");
            } else {
                String descCampo = InputDati.leggiStringa("Descrizione del campo specifico: ");
                TipoCampo tipo = InputDati.scegliTipoCampo();
                boolean obb = InputDati.yesOrNo("Il campo specifico deve essere obbligatorio?");
                nuovaCat.aggiungiCampoSpecifico(new Campo(nomeCampo, descCampo, obb, tipo));
                System.out.println("Campo specifico '" + nomeCampo + "' aggiunto alla nuova categoria.");
            }
            aggiungiSubito = InputDati.yesOrNo("Desideri aggiungere un altro campo specifico per questa categoria?");
        }

        if (controller.aggiungiCategoria(nuovaCat)) {
            salvaStatoPersistente();
            System.out.println("Categoria '" + nome + "' creata e salvata con successo!");
        } else {
            System.out.println("Errore: impossibile creare la categoria.");
        }
    }

    private void rimuoviCategoria() {
        System.out.println("\n--- Rimozione Categoria ---");
        List<Categoria> cats = controller.getCategorie();
        if (cats.isEmpty()) {
            System.out.println("Nessuna categoria presente da rimuovere.");
            return;
        }
        elencaCategorie();
        int sc = InputDati.leggiIntero("Seleziona il numero della categoria da rimuovere [1-" + cats.size() + ", 0 per annullare]: ", 0, cats.size());
        if (sc == 0) {
            return;
        }
        String nome = cats.get(sc - 1).getNome();

        boolean conferma = InputDati.yesOrNo("Sei sicuro di voler rimuovere la categoria '" + nome + 
                "' e tutti i suoi campi specifici?");
        if (conferma) {
            if (controller.rimuoviCategoria(nome)) {
                salvaStatoPersistente();
                System.out.println("Categoria '" + nome + "' e relativi campi specifici rimossi con successo.");
            } else {
                System.out.println("Errore durante la rimozione della categoria.");
            }
        } else {
            System.out.println("Operazione annullata.");
        }
    }

    private void aggiungiCampoSpecifico() {
        System.out.println("\n--- Aggiungi Campo Specifico a Categoria ---");
        List<Categoria> cats = controller.getCategorie();
        if (cats.isEmpty()) {
            System.out.println("Nessuna categoria presente. Creane prima una.");
            return;
        }
        elencaCategorie();
        int sc = InputDati.leggiIntero("Seleziona il numero della categoria a cui aggiungere il campo [1-" + cats.size() + ", 0 per annullare]: ", 0, cats.size());
        if (sc == 0) {
            return;
        }
        Categoria cat = cats.get(sc - 1);
        String catNome = cat.getNome();

        String nomeCampo = InputDati.leggiStringaNonVuota("Nome del campo specifico: ");
        if (controller.isNomeCampoPresenteInCategoria(cat, nomeCampo)) {
            System.out.println("Errore: Il nome '" + nomeCampo + "' è già utilizzato in questa categoria (come campo base, comune o specifico).");
            return;
        }

        String desc = InputDati.leggiStringa("Descrizione del campo specifico: ");
        TipoCampo tipo = InputDati.scegliTipoCampo();
        boolean obb = InputDati.yesOrNo("Il campo specifico deve essere obbligatorio?");

        if (controller.aggiungiCampoSpecifico(catNome, nomeCampo, desc, obb, tipo)) {
            salvaStatoPersistente();
            System.out.println("Campo specifico '" + nomeCampo + "' aggiunto alla categoria '" + cat.getNome() + "'.");
        } else {
            System.out.println("Errore durante l'aggiunta del campo specifico.");
        }
    }

    private void rimuoviCampoSpecifico() {
        System.out.println("\n--- Rimuovi Campo Specifico da Categoria ---");
        List<Categoria> cats = controller.getCategorie();
        if (cats.isEmpty()) {
            System.out.println("Nessuna categoria presente.");
            return;
        }
        elencaCategorie();
        int scCat = InputDati.leggiIntero("Seleziona il numero della categoria [1-" + cats.size() + ", 0 per annullare]: ", 0, cats.size());
        if (scCat == 0) {
            return;
        }
        Categoria cat = cats.get(scCat - 1);
        String catNome = cat.getNome();

        List<Campo> specifici = cat.getCampiSpecifici();
        if (specifici.isEmpty()) {
            System.out.println("La categoria '" + cat.getNome() + "' non possiede campi specifici.");
            return;
        }

        System.out.println("Campi specifici presenti in '" + cat.getNome() + "':");
        for (int i = 0; i < specifici.size(); i++) {
            System.out.println((i + 1) + ". " + specifici.get(i).toString());
        }

        int scCampo = InputDati.leggiIntero("Seleziona il numero del campo specifico da rimuovere [1-" + specifici.size() + ", 0 per annullare]: ", 0, specifici.size());
        if (scCampo == 0) {
            return;
        }
        String nomeCampo = specifici.get(scCampo - 1).getNome();
        if (controller.rimuoviCampoSpecifico(catNome, nomeCampo)) {
            salvaStatoPersistente();
            System.out.println("Campo specifico '" + nomeCampo + "' rimosso con successo dalla categoria '" + cat.getNome() + "'.");
        } else {
            System.out.println("Campo specifico non trovato.");
        }
    }

    private void modificaObbligatorietaCampoSpecifico() {
        System.out.println("\n--- Modifica Obbligatorietà Campo Specifico ---");
        List<Categoria> cats = controller.getCategorie();
        if (cats.isEmpty()) {
            System.out.println("Nessuna categoria presente.");
            return;
        }
        elencaCategorie();
        int scCat = InputDati.leggiIntero("Seleziona il numero della categoria [1-" + cats.size() + ", 0 per annullare]: ", 0, cats.size());
        if (scCat == 0) {
            return;
        }
        Categoria cat = cats.get(scCat - 1);
        String catNome = cat.getNome();

        List<Campo> specifici = cat.getCampiSpecifici();
        if (specifici.isEmpty()) {
            System.out.println("La categoria '" + cat.getNome() + "' non possiede campi specifici.");
            return;
        }

        System.out.println("Campi specifici di '" + cat.getNome() + "':");
        for (int i = 0; i < specifici.size(); i++) {
            System.out.println((i + 1) + ". " + specifici.get(i).toString());
        }

        int scCampo = InputDati.leggiIntero("Seleziona il numero del campo specifico da modificare [1-" + specifici.size() + ", 0 per annullare]: ", 0, specifici.size());
        if (scCampo == 0) {
            return;
        }
        Campo campo = specifici.get(scCampo - 1);
        String nomeCampo = campo.getNome();
        System.out.println("Stato attuale: " + (campo.isObbligatorio() ? "Obbligatorio" : "Facoltativo"));
        boolean nuovoStato = InputDati.yesOrNo("Nuovo stato: Deve essere obbligatorio?");
        if (controller.modificaObbligatorietaCampoSpecifico(catNome, nomeCampo, nuovoStato)) {
            salvaStatoPersistente();
            System.out.println("Obbligatorietà del campo '" + campo.getNome() + "' aggiornata a: " + (nuovoStato ? "Obbligatorio" : "Facoltativo"));
        } else {
            System.out.println("Errore durante la modifica dell'obbligatorietà.");
        }
    }

    // -------------------------------------------------------------
    // VISUALIZZAZIONE COMPLETA
    // -------------------------------------------------------------
    private void visualizzaConfigurazioneCompleta() {
        System.out.println("\n=======================================================");
        System.out.println("           CONFIGURAZIONE COMPLESSIVA SISTEMA          ");
        System.out.println("=======================================================");

        System.out.println("\n[1] CAMPI BASE (Comuni a tutte le categorie, Obbligatori e Immutabili):");
        List<Campo> base = controller.getCampiBase();
        for (Campo c : base) {
            System.out.println("   * " + c.getNome() + " [" + c.getTipo().getDescrizione() + ", Obbligatorio]");
            if (!c.getDescrizione().isEmpty()) {
                System.out.println("     Significato: " + c.getDescrizione());
            }
        }

        System.out.println("\n[2] CAMPI COMUNI (Condivisi da tutte le categorie):");
        List<Campo> comuni = controller.getCampiComuni();
        if (comuni.isEmpty()) {
            System.out.println("   (Nessun campo comune configurato)");
        } else {
            for (Campo c : comuni) {
                System.out.println("   * " + c.getNome() + " [" + c.getTipo().getDescrizione() + ", " + 
                        (c.isObbligatorio() ? "Obbligatorio" : "Facoltativo") + "]");
                if (!c.getDescrizione().isEmpty()) {
                    System.out.println("     Descrizione: " + c.getDescrizione());
                }
            }
        }

        System.out.println("\n[3] CATEGORIE E RELATIVE SCHEDE CAMPI:");
        List<Categoria> categorie = controller.getCategorie();
        if (categorie.isEmpty()) {
            System.out.println("   (Nessuna categoria attualmente configurata)");
        } else {
            for (Categoria cat : categorie) {
                System.out.println("\n-------------------------------------------------------");
                System.out.println("CATEGORIA: " + cat.getNome().toUpperCase());
                if (!cat.getDescrizione().isEmpty()) {
                    System.out.println("Descrizione: " + cat.getDescrizione());
                }
                System.out.println("Composizione campi per le iniziative di questa categoria:");
                
                System.out.println("  a) Campi Base (" + controller.getCampiBase().size() + "):");
                for (Campo cb : controller.getCampiBase()) {
                    System.out.println("     - " + cb.getNome() + " [Obbligatorio, " + cb.getTipo().getDescrizione() + "]");
                }

                System.out.println("  b) Campi Comuni (" + comuni.size() + "):");
                if (comuni.isEmpty()) {
                    System.out.println("     (Nessun campo comune presente)");
                } else {
                    for (Campo cc : comuni) {
                        System.out.println("     - " + cc.getNome() + " [" + (cc.isObbligatorio() ? "Obbligatorio" : "Facoltativo") + 
                                ", " + cc.getTipo().getDescrizione() + "]");
                    }
                }

                System.out.println("  c) Campi Specifici (" + cat.getCampiSpecifici().size() + "):");
                if (cat.getCampiSpecifici().isEmpty()) {
                    System.out.println("     (Nessun campo specifico per questa categoria)");
                } else {
                    for (Campo cs : cat.getCampiSpecifici()) {
                        System.out.println("     - " + cs.getNome() + " [" + (cs.isObbligatorio() ? "Obbligatorio" : "Facoltativo") + 
                                ", " + cs.getTipo().getDescrizione() + "]" + 
                                (!cs.getDescrizione().isEmpty() ? " -> " + cs.getDescrizione() : ""));
                    }
                }
            }
            System.out.println("-------------------------------------------------------");
        }
    }
}
