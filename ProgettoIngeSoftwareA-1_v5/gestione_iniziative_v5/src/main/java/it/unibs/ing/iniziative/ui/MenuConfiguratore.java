package it.unibs.ing.iniziative.ui;

import it.unibs.ing.iniziative.batch.EsitoImportazione;
import it.unibs.ing.iniziative.controller.ConfigurazioneController;
import it.unibs.ing.iniziative.model.Bacheca;
import it.unibs.ing.iniziative.model.Campo;
import it.unibs.ing.iniziative.model.Categoria;
import it.unibs.ing.iniziative.model.Configuratore;
import it.unibs.ing.iniziative.model.Proposta;
import it.unibs.ing.iniziative.model.RuoloCampoBase;
import it.unibs.ing.iniziative.model.TipoCampo;
import it.unibs.ing.iniziative.model.ValoreCampo;
import it.unibs.ing.iniziative.storage.DatiSistema;

import java.io.File;
import java.time.LocalDate;
import java.util.List;

/**
 * Gestisce l'interfaccia a riga di comando (Presentation Layer) per il configuratore nella Versione 5.
 * Costruisce direttamente sulla base di V1, V2, V3 e V4, delegando la logica al {@link ConfigurazioneController}
 * (Architettura MVC), utilizzando {@link MyMenu} e {@link InputDati} (libreria Kibo) e aggiungendo
 * l'importazione in modalità batch (attraverso uno o più file di input) degli ingressi del back-end
 * (categorie, campi e nuove proposte), pur mantenendo interamente operativa la modalità interattiva.
 */
public class MenuConfiguratore {

    private final ConfigurazioneController controller;
    private final Configuratore autore;

    public MenuConfiguratore(ConfigurazioneController controller, Configuratore autore) {
        assert controller != null : "Precondizione violata: il controller non può essere nullo";
        assert autore != null : "Precondizione violata: l'autore non può essere nullo";
        this.controller = controller;
        this.autore = autore;
    }

    public MenuConfiguratore(DatiSistema dati, Configuratore autore) {
        this(new ConfigurazioneController(dati), autore);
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
        System.out.println("Attenzione: una volta fissati, i campi base saranno IMMUTABILI per sempre.\n");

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

    /**
     * Avvia il menu principale del configuratore per la Versione 5 tramite MyMenu (libreria Kibo).
     */
    public void esegui() {
        boolean esci = false;
        while (!esci) {
            controller.aggiornaStatiEScadenze(LocalDate.now());
            int inAttesa = controller.getProposteValideInSessione().size();
            String[] voci = {
                "Gestione Categorie e Campi (Base, Comuni, Specifici)",
                "Crea nuova Proposta di Iniziativa (Interattiva)",
                "Gestisci Proposte di Sessione e Pubblica in Bacheca (" + inAttesa + " in attesa)",
                "Visualizza Bacheca delle Proposte Aperte",
                "Visualizza Configurazione Globale Campi e Categorie",
                "Visualizza Archivio Proposte (Storico Stati e Aderenti)",
                "Ritira Proposta Aperta o Confermata (Forza Maggiore - V4)",
                "Importazione Dati in Modalità Batch (da File - V5)"
            };
            MyMenu menu = new MyMenu("MENU CONFIGURATORE (VERSIONE 5) - Utente: " + autore.getUsername(), voci);
            int scelta = menu.scegli();
            switch (scelta) {
                case 1:
                    menuGestioneStruttura();
                    break;
                case 2:
                    creaNuovaProposta();
                    break;
                case 3:
                    gestisciProposteSessione();
                    break;
                case 4:
                    visualizzaBachecaInterattiva();
                    break;
                case 5:
                    visualizzaConfigurazioneCompleta();
                    break;
                case 6:
                    visualizzaArchivioInterattivo();
                    break;
                case 7:
                    ritiraPropostaForzaMaggiore();
                    break;
                case 8:
                    importaDatiBatch();
                    break;
                case 0:
                    if (!controller.getProposteValideInSessione().isEmpty()) {
                        System.out.println("\n[AVVISO DI SPECIFICA] Sono presenti " + controller.getProposteValideInSessione().size() + 
                                " proposta/e valida/e non pubblicata/e in bacheca.");
                        System.out.println("Al termine della sessione, le proposte non pubblicate NON vengono salvate.");
                        controller.svuotaProposteInSessione();
                    }
                    esci = true;
                    break;
            }
        }
    }

    // =========================================================================
    // 8. IMPORTAZIONE BATCH DA UNO O PIÙ FILE (V5)
    // =========================================================================
    private void importaDatiBatch() {
        System.out.println("\n=======================================================");
        System.out.println("       IMPORTAZIONE DATI BACK-END IN MODALITÀ BATCH    ");
        System.out.println("=======================================================");
        System.out.println("Questa modalità consente di importare categorie, campi comuni,");
        System.out.println("campi specifici e nuove proposte da uno o più file di input.");
        System.out.println("È possibile inserire il percorso relativo (es. 'batch_esempi/completo.txt')");
        System.out.println("o assoluto del file da importare.");
        System.out.println("-------------------------------------------------------");

        boolean importaAltro = true;
        while (importaAltro) {
            String path = InputDati.leggiStringaNonVuota("Percorso del file batch da importare (o 'annulla'): ");
            if (path.equalsIgnoreCase("annulla") || path.equalsIgnoreCase("0")) {
                System.out.println("Operazione di importazione annullata.");
                return;
            }

            File file = new File(path);
            if (!file.exists() || !file.isFile()) {
                File alt = new File(System.getProperty("user.dir"), path);
                if (alt.exists() && alt.isFile()) {
                    file = alt;
                } else {
                    System.out.println("Errore: Il file specificato non esiste o non è un file valido (" + file.getAbsolutePath() + ").");
                    importaAltro = InputDati.yesOrNo("Desideri specificare un altro file batch da importare?");
                    continue;
                }
            }

            System.out.println("\nLettura ed elaborazione del file batch: " + file.getName() + " in corso...");
            EsitoImportazione esito = controller.importaDaFileBatch(file, autore, LocalDate.now());
            salvaStatoPersistente();
            esito.stampaReport();

            importaAltro = InputDati.yesOrNo("Desideri importare un altro file batch?");
        }
    }

    // =========================================================================
    // 7. RITIRO PROPOSTA PER FORZA MAGGIORE (V4)
    // =========================================================================
    private void ritiraPropostaForzaMaggiore() {
        System.out.println("\n--- RITIRO PROPOSTA PER FORZA MAGGIORE (V4) ---");
        LocalDate oggi = LocalDate.now();
        List<Proposta> ritirabili = controller.getProposteRitirabili(oggi);

        if (ritirabili.isEmpty()) {
            System.out.println("Nessuna proposta attualmente ritirabile.");
            System.out.println("Nota: il ritiro è ammesso solo per proposte Aperte o Confermate fino alle ore 23:59 del giorno precedente la data di svolgimento.");
            return;
        }

        System.out.println("Proposte attualmente ritirabili:");
        for (int i = 0; i < ritirabili.size(); i++) {
            Proposta p = ritirabili.get(i);
            System.out.println((i + 1) + ". " + p.getTitolo() + " [Cat: " + p.getCategoria().getNome() + 
                    " | Stato: " + p.getStato().name() + 
                    " | Data svolgimento: " + (p.getDataInizio() != null ? p.getDataInizio().format(ValoreCampo.FORMATTER_DATA) : "-") + 
                    " | Aderenti da notificare: " + p.getNumeroAderenti() + "]");
        }

        int sc = InputDati.leggiIntero("Seleziona la proposta da ritirare [1-" + ritirabili.size() + ", 0 per annullare]: ", 0, ritirabili.size());
        if (sc == 0) return;

        Proposta selezionata = ritirabili.get(sc - 1);
        System.out.println("\n" + selezionata.schedaDettagliata());

        String motivo = InputDati.leggiStringa("Motivazione o causa di forza maggiore (opzionale): ");
        boolean conferma = InputDati.yesOrNo("Sei sicuro di voler ritirare definitivamente l'iniziativa '" + selezionata.getTitolo() + "'?");

        if (conferma) {
            int aderentiNotificati = selezionata.getNumeroAderenti();
            boolean esito = controller.ritiraProposta(selezionata, oggi, motivo);
            if (esito) {
                salvaStatoPersistente();
                System.out.println("\n[SUCCESSO] Proposta '" + selezionata.getTitolo() + "' ritirata con successo!");
                System.out.println("Nuovo stato: RITIRATA. La proposta è stata rimossa dalla bacheca se era aperta.");
                System.out.println("Tutti i " + aderentiNotificati + " aderenti sono stati automaticamente avvisati nel loro Spazio Personale.");
            } else {
                System.out.println("Errore: Impossibile ritirare la proposta.");
            }
        } else {
            System.out.println("Operazione di ritiro annullata.");
        }
    }

    // =========================================================================
    // 6. VISUALIZZAZIONE ARCHIVIO STORICO DELLE PROPOSTE (V3)
    // =========================================================================
    private void visualizzaArchivioInterattivo() {
        controller.getArchivioProposte().visualizzaArchivio();
        if (controller.getArchivioProposte().isVuoto()) return;

        boolean dettaglio = InputDati.yesOrNo("Desideri visualizzare la scheda completa di una proposta in archivio?");
        while (dettaglio) {
            List<Proposta> tutte = controller.getArchivioProposte().getProposte();
            int sc = InputDati.leggiIntero("Seleziona proposta [1-" + tutte.size() + ", 0 per annullare]: ", 0, tutte.size());
            if (sc > 0) {
                System.out.println("\n" + tutte.get(sc - 1).schedaDettagliata());
            }
            dettaglio = InputDati.yesOrNo("Desideri esaminare un'altra proposta dell'archivio?");
        }
    }

    // =========================================================================
    // 2. CREAZIONE NUOVA PROPOSTA DI INIZIATIVA (INTERATTIVA - V2)
    // =========================================================================
    private void creaNuovaProposta() {
        System.out.println("\n--- CREAZIONE DI UNA NUOVA PROPOSTA DI INIZIATIVA ---");
        List<Categoria> categorie = controller.getCategorie();
        if (categorie.isEmpty()) {
            System.out.println("Nessuna categoria disponibile nel sistema.");
            System.out.println("È necessario definire almeno una categoria (opzione 1 o batch) prima di poter proporre iniziative.");
            return;
        }

        System.out.println("Seleziona la categoria di appartenenza dell'iniziativa:");
        for (int i = 0; i < categorie.size(); i++) {
            System.out.println((i + 1) + ". " + categorie.get(i).getNome() + 
                    (!categorie.get(i).getDescrizione().isEmpty() ? " (" + categorie.get(i).getDescrizione() + ")" : ""));
        }
        int sceltaCat = InputDati.leggiIntero("Categoria [1-" + categorie.size() + "]: ", 1, categorie.size());
        Categoria catScelta = categorie.get(sceltaCat - 1);

        List<Campo> tuttiCampi = controller.getTuttiICampiCategoria(catScelta);
        System.out.println("\nStai creando una proposta per la categoria: " + catScelta.getNome().toUpperCase());
        System.out.println("Verranno richiesti i valori per i " + tuttiCampi.size() + " campi previsti:");
        System.out.println(" - " + controller.getCampiBase().size() + " Campi Base (comuni e obbligatori)");
        System.out.println(" - " + controller.getCampiComuni().size() + " Campi Comuni");
        System.out.println(" - " + catScelta.getCampiSpecifici().size() + " Campi Specifici");
        System.out.println("-----------------------------------------------------------------");

        Proposta nuovaProposta = new Proposta(catScelta, autore);
        LocalDate oggi = LocalDate.now();

        for (Campo c : tuttiCampi) {
            acquisisciEAggiornaCampoProposta(nuovaProposta, c, tuttiCampi, oggi);
        }

        mostraRiepilogoCampiCompilati(nuovaProposta, tuttiCampi);

        boolean vuoleModificare = InputDati.yesOrNo("Desideri modificare qualcuno dei campi compilati?");
        while (vuoleModificare) {
            int scCampo = InputDati.leggiIntero("Seleziona il numero del campo da modificare [1-" + tuttiCampi.size() + ", 0 per confermare i dati attuali]: ", 0, tuttiCampi.size());
            if (scCampo == 0) {
                break;
            }
            Campo c = tuttiCampi.get(scCampo - 1);
            acquisisciEAggiornaCampoProposta(nuovaProposta, c, tuttiCampi, oggi);
            mostraRiepilogoCampiCompilati(nuovaProposta, tuttiCampi);
            vuoleModificare = InputDati.yesOrNo("Desideri modificare un altro campo?");
        }

        System.out.println("\nVerifica dei vincoli di validità in corso...");
        List<String> errori = controller.validaERegistraPropostaInSessione(nuovaProposta, oggi);

        while (!errori.isEmpty()) {
            System.out.println("\n[ATTENZIONE] La proposta NON rispetta tutti i vincoli stabiliti:");
            for (String err : errori) {
                System.out.println(" X " + err);
            }
            boolean correggi = InputDati.yesOrNo("Desideri correggere uno o più campi per rendere valida la proposta?");
            if (!correggi) {
                System.out.println("La proposta non è valida e non è stata registrata.");
                return;
            }
            mostraRiepilogoCampiCompilati(nuovaProposta, tuttiCampi);
            int scCampo = InputDati.leggiIntero("Campo da correggere [1-" + tuttiCampi.size() + ", 0 per rivalutare]: ", 0, tuttiCampi.size());
            if (scCampo > 0) {
                Campo c = tuttiCampi.get(scCampo - 1);
                acquisisciEAggiornaCampoProposta(nuovaProposta, c, tuttiCampi, oggi);
            }
            errori = controller.validaERegistraPropostaInSessione(nuovaProposta, oggi);
        }

        System.out.println("\n[SUCCESSO] La proposta rispetta tutti i vincoli ed è nello stato: VALIDA!");

        boolean pubblicaSubito = InputDati.yesOrNo("Desideri pubblicare subito questa proposta in bacheca?");
        if (pubblicaSubito) {
            if (controller.pubblicaPropostaInBacheca(nuovaProposta, LocalDate.now())) {
                salvaStatoPersistente();
                System.out.println("Proposta pubblicata con successo in bacheca nello stato APERTA!");
                System.out.println("Data di pubblicazione registrata: " + nuovaProposta.getDataPubblicazione().format(ValoreCampo.FORMATTER_DATA));
            } else {
                System.out.println("Errore: impossibile pubblicare la proposta in bacheca.");
            }
        } else {
            System.out.println("Proposta memorizzata nella sessione corrente.");
            System.out.println("Potrai pubblicarla in bacheca in un secondo momento tramite l'opzione 3.");
        }
    }

    private void mostraRiepilogoCampiCompilati(Proposta proposta, List<Campo> tuttiCampi) {
        System.out.println("\n--- RIEPILOGO DATI COMPILATI PER L'INIZIATIVA ---");
        System.out.println("Categoria: " + proposta.getCategoria().getNome());
        for (int i = 0; i < tuttiCampi.size(); i++) {
            Campo c = tuttiCampi.get(i);
            ValoreCampo vc = proposta.getValoreCampo(c.getNome());
            String valStr = (vc != null && vc.getValore() != null) ? vc.getValoreFormattato() : "(non compilato)";
            System.out.println((i + 1) + ". " + c.getNome() + ": " + valStr);
        }
        System.out.println("-------------------------------------------------");
    }

    private void acquisisciEAggiornaCampoProposta(Proposta proposta, Campo c, List<Campo> tuttiCampi, LocalDate oggi) {
        if (c.getNome().equalsIgnoreCase(RuoloCampoBase.TERMINE_ISCRIZIONE.getEtichetta())) {
            System.out.println("-> " + c.getNome() + " [" + c.getTipo().getDescrizione() + ", Obbligatorio]");
            if (!c.getDescrizione().isEmpty()) {
                System.out.println("  Nota: " + c.getDescrizione());
            }
            while (true) {
                LocalDate d = InputDati.leggiData("  Data (gg/mm/aaaa): ");
                if (d.isAfter(oggi)) {
                    proposta.assegnaValore(c, d);
                    break;
                }
                System.out.println("Attenzione: il 'Termine ultimo di iscrizione' deve essere strettamente successivo alla data odierna (" +
                        oggi.format(ValoreCampo.FORMATTER_DATA) + "). Riprova.");
            }
            LocalDate dataInizio = proposta.getDataInizio();
            LocalDate nuovoTermine = proposta.getTermineIscrizione();
            if (dataInizio != null && !dataInizio.isAfter(nuovoTermine.plusDays(Proposta.GIORNI_MINIMI_PREAVVISO - 1))) {
                System.out.println("Attenzione: la 'Data' di inizio (" + dataInizio.format(ValoreCampo.FORMATTER_DATA) +
                        ") non è più successiva di almeno " + Proposta.GIORNI_MINIMI_PREAVVISO + " giorni al nuovo Termine ultimo di iscrizione. Aggiorna la 'Data':");
                for (Campo altro : tuttiCampi) {
                    if (altro.getNome().equalsIgnoreCase(RuoloCampoBase.DATA.getEtichetta())) {
                        acquisisciEAggiornaCampoProposta(proposta, altro, tuttiCampi, oggi);
                        break;
                    }
                }
            }
        } else if (c.getNome().equalsIgnoreCase(RuoloCampoBase.DATA.getEtichetta())) {
            System.out.println("-> " + c.getNome() + " [" + c.getTipo().getDescrizione() + ", Obbligatorio]");
            if (!c.getDescrizione().isEmpty()) {
                System.out.println("  Nota: " + c.getDescrizione());
            }
            LocalDate termine = proposta.getTermineIscrizione();
            while (true) {
                LocalDate d = InputDati.leggiData("  Data (gg/mm/aaaa): ");
                if (termine == null || d.isAfter(termine.plusDays(Proposta.GIORNI_MINIMI_PREAVVISO - 1))) {
                    proposta.assegnaValore(c, d);
                    break;
                }
                System.out.println("Attenzione: la 'Data' di inizio deve essere successiva di almeno " + Proposta.GIORNI_MINIMI_PREAVVISO + " giorni rispetto al 'Termine ultimo di iscrizione' (" +
                        termine.format(ValoreCampo.FORMATTER_DATA) + "). Riprova.");
            }
            LocalDate dataConc = proposta.getDataConclusiva();
            LocalDate nuovaData = proposta.getDataInizio();
            if (dataConc != null && dataConc.isBefore(nuovaData)) {
                System.out.println("Attenzione: la 'Data conclusiva' (" + dataConc.format(ValoreCampo.FORMATTER_DATA) +
                        ") precede la nuova 'Data' di inizio. Aggiorna la 'Data conclusiva':");
                for (Campo altro : tuttiCampi) {
                    if (altro.getNome().equalsIgnoreCase(RuoloCampoBase.DATA_CONCLUSIVA.getEtichetta())) {
                        acquisisciEAggiornaCampoProposta(proposta, altro, tuttiCampi, oggi);
                        break;
                    }
                }
            }
        } else if (c.getNome().equalsIgnoreCase(RuoloCampoBase.DATA_CONCLUSIVA.getEtichetta())) {
            System.out.println("-> " + c.getNome() + " [" + c.getTipo().getDescrizione() + ", Obbligatorio]");
            if (!c.getDescrizione().isEmpty()) {
                System.out.println("  Nota: " + c.getDescrizione());
            }
            LocalDate dataInizio = proposta.getDataInizio();
            while (true) {
                LocalDate d = InputDati.leggiData("  Data (gg/mm/aaaa): ");
                if (dataInizio == null || !d.isBefore(dataInizio)) {
                    proposta.assegnaValore(c, d);
                    break;
                }
                System.out.println("Attenzione: la 'Data conclusiva' non può essere precedente alla 'Data' di inizio (" +
                        dataInizio.format(ValoreCampo.FORMATTER_DATA) + "). Riprova.");
            }
        } else {
            Object valore = InputDati.leggiValorePerCampo(c);
            proposta.assegnaValore(c, valore);
        }
    }

    // =========================================================================
    // 3. GESTIONE PROPOSTE DI SESSIONE E PUBBLICAZIONE (V2)
    // =========================================================================
    private void gestisciProposteSessione() {
        System.out.println("\n--- PROPOSTE VALIDE IN SESSIONE (NON ANCORA PUBBLICATE) ---");
        List<Proposta> inSessione = controller.getProposteValideInSessione();
        if (inSessione.isEmpty()) {
            System.out.println("Nessuna proposta valida in attesa nella sessione corrente.");
            return;
        }

        for (int i = 0; i < inSessione.size(); i++) {
            Proposta p = inSessione.get(i);
            System.out.println((i + 1) + ". " + p.getTitolo() + " [Cat: " + p.getCategoria().getNome() + "]");
        }

        System.out.println("\nOpzioni:");
        System.out.println("Inserisci il numero della proposta da esaminare/pubblicare (0 per tornare indietro):");
        int sc = InputDati.leggiIntero("Scelta: ", 0, inSessione.size());
        if (sc == 0) return;

        Proposta selezionata = inSessione.get(sc - 1);
        System.out.println("\n" + selezionata.schedaDettagliata());

        boolean pubblica = InputDati.yesOrNo("Vuoi pubblicare questa proposta in bacheca (passaggio allo stato APERTA)?");
        if (pubblica) {
            if (controller.pubblicaPropostaInBacheca(selezionata, LocalDate.now())) {
                salvaStatoPersistente();
                System.out.println("Proposta pubblicata in bacheca con successo!");
                System.out.println("Data di pubblicazione: " + selezionata.getDataPubblicazione().format(ValoreCampo.FORMATTER_DATA));
            } else {
                System.out.println("Attenzione: la proposta non è più valida rispetto alla data odierna di pubblicazione.");
            }
        } else {
            System.out.println("Proposta lasciata in sessione.");
        }
    }

    // =========================================================================
    // 4. VISUALIZZAZIONE BACHECA INTERATTIVA PER CATEGORIA (V2)
    // =========================================================================
    private void visualizzaBachecaInterattiva() {
        Bacheca bacheca = controller.getBacheca();
        bacheca.visualizzaBacheca(controller.getCategorie());

        if (bacheca.isVuota()) return;

        boolean visualizzaDettaglio = InputDati.yesOrNo("Desideri visualizzare la scheda dettagliata di una proposta in bacheca?");
        while (visualizzaDettaglio) {
            List<Proposta> tutte = bacheca.getProposteAperte();
            for (int i = 0; i < tutte.size(); i++) {
                System.out.println((i + 1) + ". " + tutte.get(i).getTitolo() + " (" + tutte.get(i).getCategoria().getNome() + ")");
            }
            int sc = InputDati.leggiIntero("Seleziona proposta [1-" + tutte.size() + ", 0 per annullare]: ", 0, tutte.size());
            if (sc > 0) {
                System.out.println("\n" + tutte.get(sc - 1).schedaDettagliata());
            }
            visualizzaDettaglio = InputDati.yesOrNo("Desideri visualizzare un'altra scheda?");
        }
    }

    // =========================================================================
    // 1. SOTTOMENU GESTIONE STRUTTURA (CATEGORIE E CAMPI - V1)
    // =========================================================================
    private void menuGestioneStruttura() {
        String[] voci = {
            "Visualizza Campi Base (Immutabili)",
            "Gestisci Campi Comuni",
            "Gestisci Categorie e Campi Specifici"
        };
        MyMenu sottomenu = new MyMenu("GESTIONE STRUTTURA: CAMPI E CATEGORIE", voci);
        boolean indietro = false;
        while (!indietro) {
            int sc = sottomenu.scegli();
            switch (sc) {
                case 1:
                    visualizzaCampiBase();
                    break;
                case 2:
                    gestisciCampiComuni();
                    break;
                case 3:
                    gestisciCategorie();
                    break;
                case 0:
                    indietro = true;
                    break;
            }
        }
    }

    private void visualizzaCampiBase() {
        System.out.println("\n--- ELENCO CAMPI BASE (CONDIVISI E IMMUTABILI) ---");
        System.out.println("Nota: I campi base sono fissati al primo avvio e non modificabili.");
        List<Campo> base = controller.getCampiBase();
        for (int i = 0; i < base.size(); i++) {
            System.out.println((i + 1) + ". " + base.get(i).toStringSenzaDescrizione());
        }
    }

    private void gestisciCampiComuni() {
        String[] voci = {
            "Visualizza campi comuni",
            "Aggiungi nuovo campo comune",
            "Rimuovi campo comune",
            "Modifica obbligatorietà campo comune"
        };
        MyMenu sottomenu = new MyMenu("GESTIONE CAMPI COMUNI", voci);
        boolean indietro = false;
        while (!indietro) {
            int sc = sottomenu.scegli();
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
        System.out.println("\n--- Campi Comuni Attualmente Configurati ---");
        List<Campo> comuni = controller.getCampiComuni();
        if (comuni.isEmpty()) {
            System.out.println("(Nessun campo comune configurato)");
        } else {
            for (int i = 0; i < comuni.size(); i++) {
                System.out.println((i + 1) + ". " + comuni.get(i).toString());
            }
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
        controller.modificaObbligatorietaCampoComune(nome, nuovoStato);
        salvaStatoPersistente();
        System.out.println("Obbligatorietà del campo '" + campo.getNome() + "' aggiornata a: " + (nuovoStato ? "Obbligatorio" : "Facoltativo"));
    }

    private void gestisciCategorie() {
        String[] voci = {
            "Visualizza elenco categorie",
            "Crea nuova categoria",
            "Rimuovi categoria",
            "Aggiungi campo specifico a una categoria",
            "Rimuovi campo specifico da una categoria",
            "Modifica obbligatorietà campo specifico"
        };
        MyMenu sottomenu = new MyMenu("GESTIONE CATEGORIE E CAMPI SPECIFICI", voci);
        boolean indietro = false;
        while (!indietro) {
            int sc = sottomenu.scegli();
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
        controller.modificaObbligatorietaCampoSpecifico(catNome, nomeCampo, nuovoStato);
        salvaStatoPersistente();
        System.out.println("Obbligatorietà del campo '" + campo.getNome() + "' aggiornata a: " + (nuovoStato ? "Obbligatorio" : "Facoltativo"));
    }

    // =========================================================================
    // 5. VISUALIZZAZIONE CONFIGURAZIONE COMPLETA (V1)
    // =========================================================================
    private void visualizzaConfigurazioneCompleta() {
        System.out.println("\n=======================================================");
        System.out.println("           CONFIGURAZIONE COMPLESSIVA SISTEMA          ");
        System.out.println("=======================================================");

        System.out.println("\n[1] CAMPI BASE (Comuni a tutte le categorie, Obbligatori e Immutabili):");
        List<Campo> base = controller.getCampiBase();
        for (Campo c : base) {
            System.out.println("   * " + c.toString());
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
                
                System.out.println("  a) Campi Base (" + base.size() + "):");
                for (Campo cb : base) {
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

    private void salvaStatoPersistente() {
        try {
            controller.salvaDati();
        } catch (Exception e) {
            System.out.println("Avviso: impossibile salvare lo stato su disco: " + e.getMessage());
        }
    }
}
