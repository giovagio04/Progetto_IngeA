package it.unibs.ing.iniziative.ui;

import it.unibs.ing.iniziative.batch.EsitoImportazione;
import it.unibs.ing.iniziative.controller.BatchController;
import it.unibs.ing.iniziative.controller.ProposteController;
import it.unibs.ing.iniziative.controller.SistemaIniziativeFacade;
import it.unibs.ing.iniziative.controller.StrutturaController;
import it.unibs.ing.iniziative.model.*;
import it.unibs.ing.iniziative.ui.view.FormattatoreDominio;
import it.unibs.ing.iniziative.ui.view.VistaArchivio;
import it.unibs.ing.iniziative.ui.view.VistaBacheca;
import it.unibs.ing.iniziative.ui.view.VistaEsitoImportazione;

import java.io.File;
import java.time.LocalDate;
import java.util.List;

/**
 * Interfaccia console (Presentation Layer) per il Configuratore (Versione Rifattorizzata - Parte II).
 *
 * Rispetta rigorosamente la separazione Modello-Vista:
 * - accede al sistema attraverso {@link SistemaIniziativeFacade} e i Use-Case Controller coesi
 *   ({@link StrutturaController}, {@link ProposteController}, {@link BatchController});
 * - delega il rendering di bacheca, archivio, esito batch e schede alle viste in {@code ui.view}.
 */
public class MenuConfiguratore {

    private final SistemaIniziativeFacade facade;
    private final StrutturaController strutturaController;
    private final ProposteController proposteController;
    private final BatchController batchController;
    private final Configuratore autore;

    private final VistaBacheca vistaBacheca;
    private final VistaArchivio vistaArchivio;
    private final VistaEsitoImportazione vistaEsitoImportazione;

    public MenuConfiguratore(SistemaIniziativeFacade facade, Configuratore autore) {
        assert facade != null : "Precondizione violata: facade non può essere nulla";
        assert autore != null : "Precondizione violata: autore non può essere nullo";
        this.facade = facade;
        this.strutturaController = facade.struttura();
        this.proposteController = facade.proposte();
        this.batchController = facade.batch();
        this.autore = autore;
        this.vistaBacheca = new VistaBacheca();
        this.vistaArchivio = new VistaArchivio();
        this.vistaEsitoImportazione = new VistaEsitoImportazione();
    }

    public void eseguiCaricamentoCampiBaseAutomatico() {
        System.out.println("\n=======================================================");
        System.out.println("   CONFIGURAZIONE INIZIALE DEI CAMPI BASE (PRIMO AVVIO) ");
        System.out.println("=======================================================");
        System.out.println("Al primo avvio vengono caricati automaticamente gli 8 campi base obbligatori");
        System.out.println("e condivisi da tutte le categorie previsti dalla specifica.");
        System.out.println("Attenzione: una volta fissati, i campi base saranno IMMUTABILI per sempre.\n");

        boolean ok = strutturaController.inizializzaCampiBasePredefiniti();
        if (ok) {
            salvaStatoPersistente();
            System.out.println("Campi base caricati e salvati in modo persistente con successo!\n");
        } else {
            System.out.println("Campi base già fissati in precedenza.\n");
        }

        System.out.println("ELENCO DEI CAMPI BASE PREDEFINITI FISSATI:");
        List<Campo> base = strutturaController.getCampiBase();
        for (int i = 0; i < base.size(); i++) {
            Campo c = base.get(i);
            System.out.println(" [" + (i + 1) + "/8] Campo base: " + c.getNome());
            System.out.println("       Significato: " + c.getDescrizione());
            System.out.println("       Tipo di dato: " + c.getTipo().getDescrizione() + " | Obbligatorio: " + (c.isObbligatorio() ? "Sì" : "No"));
        }
        System.out.println("-------------------------------------------------------\n");
    }

    public void esegui() {
        boolean esci = false;
        while (!esci) {
            proposteController.aggiornaStatiEScadenze();
            int inAttesa = proposteController.getProposteValideInSessione().size();
            String[] voci = {
                "Gestione Categorie e Campi (Base, Comuni, Specifici)",
                "Crea nuova Proposta di Iniziativa (Interattiva)",
                "Gestisci Proposte di Sessione e Pubblica in Bacheca (" + inAttesa + " in attesa)",
                "Visualizza Bacheca delle Proposte Aperte",
                "Visualizza Configurazione Globale Campi e Categorie",
                "Visualizza Archivio Proposte (Storico Stati e Aderenti)",
                "Ritira Proposta Aperta o Confermata (Forza Maggiore)",
                "Importazione Dati in Modalità Batch (da File)"
            };
            MyMenu menu = new MyMenu("MENU CONFIGURATORE - Utente: " + autore.getUsername(), voci);
            int scelta = menu.scegli();
            switch (scelta) {
                case 1: menuGestioneStruttura(); break;
                case 2: creaNuovaProposta(); break;
                case 3: gestisciProposteSessione(); break;
                case 4: visualizzaBachecaInterattiva(); break;
                case 5: visualizzaConfigurazioneCompleta(); break;
                case 6: visualizzaArchivioInterattivo(); break;
                case 7: ritiraPropostaForzaMaggiore(); break;
                case 8: importaDatiBatch(); break;
                case 0:
                    if (!proposteController.getProposteValideInSessione().isEmpty()) {
                        System.out.println("\n[AVVISO DI SPECIFICA] Sono presenti "
                                + proposteController.getProposteValideInSessione().size()
                                + " proposta/e valida/e non pubblicata/e in bacheca.");
                        System.out.println("Al termine della sessione, le proposte non pubblicate NON vengono salvate.");
                        proposteController.svuotaProposteInSessione();
                    }
                    esci = true;
                    break;
            }
        }
    }

    // 8. IMPORTAZIONE BATCH
    private void importaDatiBatch() {
        System.out.println("\n=======================================================");
        System.out.println("       IMPORTAZIONE DATI BACK-END IN MODALITÀ BATCH    ");
        System.out.println("=======================================================");
        System.out.println("Inserisci il percorso relativo (es. 'batch_esempi/completo.txt') o assoluto.");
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
            EsitoImportazione esito = batchController.importaDaFileBatch(file, autore, facade.getOrologio().dataCorrente());
            salvaStatoPersistente();
            vistaEsitoImportazione.mostraReport(esito);

            importaAltro = InputDati.yesOrNo("Desideri importare un altro file batch?");
        }
    }

    // 7. RITIRO PROPOSTA
    private void ritiraPropostaForzaMaggiore() {
        System.out.println("\n--- RITIRO PROPOSTA PER FORZA MAGGIORE ---");
        LocalDate oggi = facade.getOrologio().dataCorrente();
        List<Proposta> ritirabili = proposteController.getProposteRitirabili(oggi);

        if (ritirabili.isEmpty()) {
            System.out.println("Nessuna proposta attualmente ritirabile.");
            System.out.println("Nota: il ritiro è ammesso solo per proposte Aperte o Confermate fino alle ore 23:59 del giorno precedente la data di svolgimento.");
            return;
        }

        System.out.println("Proposte attualmente ritirabili:");
        for (int i = 0; i < ritirabili.size(); i++) {
            Proposta p = ritirabili.get(i);
            System.out.println((i + 1) + ". " + p.getTitolo() + " [Cat: " + p.getCategoria().getNome()
                    + " | Stato: " + p.getStato().name()
                    + " | Data svolgimento: " + (p.getDataInizio() != null ? p.getDataInizio().format(ValoreCampo.FORMATTER_DATA) : "-")
                    + " | Aderenti da notificare: " + p.getNumeroAderenti() + "]");
        }

        int sc = InputDati.leggiIntero("Seleziona la proposta da ritirare [1-" + ritirabili.size() + ", 0 per annullare]: ", 0, ritirabili.size());
        if (sc == 0) return;

        Proposta selezionata = ritirabili.get(sc - 1);
        System.out.println("\n" + FormattatoreDominio.schedaPropostaPerConfiguratore(selezionata));

        String motivo = InputDati.leggiStringa("Motivazione o causa di forza maggiore (opzionale): ");
        boolean conferma = InputDati.yesOrNo("Sei sicuro di voler ritirare definitivamente l'iniziativa '" + selezionata.getTitolo() + "'?");

        if (conferma) {
            int aderentiNotificati = selezionata.getNumeroAderenti();
            boolean esito = proposteController.ritiraProposta(selezionata, oggi, motivo);
            if (esito) {
                salvaStatoPersistente();
                System.out.println("\n[SUCCESSO] Proposta '" + selezionata.getTitolo() + "' ritirata con successo!");
                System.out.println("Nuovo stato: RITIRATA. Tutti i " + aderentiNotificati + " aderenti sono stati notificati automaticamente.");
            } else {
                System.out.println("Errore: Impossibile ritirare la proposta.");
            }
        } else {
            System.out.println("Operazione di ritiro annullata.");
        }
    }

    // 6. ARCHIVIO
    private void visualizzaArchivioInterattivo() {
        ArchivioProposte archivio = proposteController.getArchivioProposte();
        vistaArchivio.mostra(archivio);
        if (archivio.isVuoto()) return;

        boolean dettaglio = InputDati.yesOrNo("Desideri visualizzare la scheda completa di una proposta in archivio?");
        while (dettaglio) {
            List<Proposta> tutte = archivio.getProposte();
            int sc = InputDati.leggiIntero("Seleziona proposta [1-" + tutte.size() + ", 0 per annullare]: ", 0, tutte.size());
            if (sc > 0) {
                System.out.println("\n" + FormattatoreDominio.schedaPropostaPerConfiguratore(tutte.get(sc - 1)));
            }
            dettaglio = InputDati.yesOrNo("Desideri esaminare un'altra proposta dell'archivio?");
        }
    }

    // 2. CREAZIONE PROPOSTA
    private void creaNuovaProposta() {
        System.out.println("\n--- CREAZIONE DI UNA NUOVA PROPOSTA DI INIZIATIVA ---");
        List<Categoria> categorie = strutturaController.getCategorie();
        if (categorie.isEmpty()) {
            System.out.println("Nessuna categoria disponibile nel sistema.");
            System.out.println("È necessario definire almeno una categoria (opzione 1 o batch) prima di poter proporre iniziative.");
            return;
        }

        System.out.println("Seleziona la categoria di appartenenza dell'iniziativa:");
        for (int i = 0; i < categorie.size(); i++) {
            System.out.println((i + 1) + ". " + categorie.get(i).getNome()
                    + (!categorie.get(i).getDescrizione().isEmpty() ? " (" + categorie.get(i).getDescrizione() + ")" : ""));
        }
        int sceltaCat = InputDati.leggiIntero("Categoria [1-" + categorie.size() + "]: ", 1, categorie.size());
        Categoria catScelta = categorie.get(sceltaCat - 1);

        List<Campo> tuttiCampi = strutturaController.getTuttiICampiCategoria(catScelta);
        System.out.println("\nStai creando una proposta per la categoria: " + catScelta.getNome().toUpperCase());
        System.out.println("Verranno richiesti i valori per i " + tuttiCampi.size() + " campi previsti:");
        System.out.println(" - " + strutturaController.getCampiBase().size() + " Campi Base");
        System.out.println(" - " + strutturaController.getCampiComuni().size() + " Campi Comuni");
        System.out.println(" - " + catScelta.getCampiSpecifici().size() + " Campi Specifici");
        System.out.println("-----------------------------------------------------------------");

        Proposta nuovaProposta = new Proposta(catScelta, autore);
        LocalDate oggi = facade.getOrologio().dataCorrente();

        for (Campo c : tuttiCampi) {
            acquisisciEAggiornaCampoProposta(nuovaProposta, c, tuttiCampi, oggi);
        }

        mostraRiepilogoCampiCompilati(nuovaProposta, tuttiCampi);

        boolean vuoleModificare = InputDati.yesOrNo("Desideri modificare qualcuno dei campi compilati?");
        while (vuoleModificare) {
            int scCampo = InputDati.leggiIntero("Seleziona il numero del campo da modificare [1-" + tuttiCampi.size() + ", 0 per confermare]: ", 0, tuttiCampi.size());
            if (scCampo == 0) break;
            acquisisciEAggiornaCampoProposta(nuovaProposta, tuttiCampi.get(scCampo - 1), tuttiCampi, oggi);
            mostraRiepilogoCampiCompilati(nuovaProposta, tuttiCampi);
            vuoleModificare = InputDati.yesOrNo("Desideri modificare un altro campo?");
        }

        System.out.println("\nVerifica dei vincoli di validità in corso...");
        List<String> errori = proposteController.validaERegistraPropostaInSessione(nuovaProposta, oggi);

        while (!errori.isEmpty()) {
            System.out.println("\n[ATTENZIONE] La proposta NON rispetta tutti i vincoli stabiliti:");
            for (String err : errori) {
                System.out.println(" X " + err);
            }
            if (!InputDati.yesOrNo("Desideri correggere uno o più campi per rendere valida la proposta?")) {
                System.out.println("La proposta non è valida e non è stata registrata.");
                return;
            }
            mostraRiepilogoCampiCompilati(nuovaProposta, tuttiCampi);
            int scCampo = InputDati.leggiIntero("Campo da correggere [1-" + tuttiCampi.size() + ", 0 per rivalutare]: ", 0, tuttiCampi.size());
            if (scCampo > 0) {
                acquisisciEAggiornaCampoProposta(nuovaProposta, tuttiCampi.get(scCampo - 1), tuttiCampi, oggi);
            }
            errori = proposteController.validaERegistraPropostaInSessione(nuovaProposta, oggi);
        }

        System.out.println("\n[SUCCESSO] La proposta rispetta tutti i vincoli ed è nello stato: VALIDA!");

        if (InputDati.yesOrNo("Desideri pubblicare subito questa proposta in bacheca?")) {
            if (proposteController.pubblicaPropostaInBacheca(nuovaProposta, facade.getOrologio().dataCorrente())) {
                salvaStatoPersistente();
                System.out.println("Proposta pubblicata con successo in bacheca nello stato APERTA!");
                System.out.println("Data di pubblicazione registrata: " + nuovaProposta.getDataPubblicazione().format(ValoreCampo.FORMATTER_DATA));
            } else {
                System.out.println("Errore: impossibile pubblicare la proposta in bacheca.");
            }
        } else {
            System.out.println("Proposta memorizzata nella sessione corrente.");
        }
    }

    private void mostraRiepilogoCampiCompilati(Proposta proposta, List<Campo> tuttiCampi) {
        System.out.println("\n--- RIEPILOGO DATI COMPILATI PER L'INIZIATIVA ---");
        System.out.println("Categoria: " + proposta.getCategoria().getNome());
        for (int i = 0; i < tuttiCampi.size(); i++) {
            Campo c = tuttiCampi.get(i);
            ValoreCampo vc = proposta.getValoreCampo(c.getNome());
            System.out.println((i + 1) + ". " + c.getNome() + ": " + FormattatoreDominio.formattaValore(vc));
        }
        System.out.println("-------------------------------------------------");
    }

    private void acquisisciEAggiornaCampoProposta(Proposta proposta, Campo c, List<Campo> tuttiCampi, LocalDate oggi) {
        if (c.getNome().equalsIgnoreCase(RuoloCampoBase.TERMINE_ISCRIZIONE.getEtichetta())) {
            System.out.println("-> " + c.getNome() + " [" + c.getTipo().getDescrizione() + ", Obbligatorio]");
            if (!c.getDescrizione().isEmpty()) System.out.println("  Nota: " + c.getDescrizione());
            while (true) {
                LocalDate d = InputDati.leggiData("  Data (gg/mm/aaaa): ");
                if (d.isAfter(oggi)) {
                    proposta.assegnaValore(c, d);
                    break;
                }
                System.out.println("Attenzione: il 'Termine ultimo di iscrizione' deve essere strettamente successivo alla data odierna ("
                        + oggi.format(ValoreCampo.FORMATTER_DATA) + "). Riprova.");
            }
            LocalDate dataInizio = proposta.getDataInizio();
            LocalDate nuovoTermine = proposta.getTermineIscrizione();
            if (dataInizio != null && !dataInizio.isAfter(nuovoTermine.plusDays(Proposta.GIORNI_MINIMI_PREAVVISO - 1))) {
                System.out.println("Attenzione: aggiorna la 'Data' di inizio rispetto al nuovo termine di iscrizione:");
                for (Campo altro : tuttiCampi) {
                    if (altro.getNome().equalsIgnoreCase(RuoloCampoBase.DATA.getEtichetta())) {
                        acquisisciEAggiornaCampoProposta(proposta, altro, tuttiCampi, oggi);
                        break;
                    }
                }
            }
        } else if (c.getNome().equalsIgnoreCase(RuoloCampoBase.DATA.getEtichetta())) {
            System.out.println("-> " + c.getNome() + " [" + c.getTipo().getDescrizione() + ", Obbligatorio]");
            if (!c.getDescrizione().isEmpty()) System.out.println("  Nota: " + c.getDescrizione());
            LocalDate termine = proposta.getTermineIscrizione();
            while (true) {
                LocalDate d = InputDati.leggiData("  Data (gg/mm/aaaa): ");
                if (termine == null || d.isAfter(termine.plusDays(Proposta.GIORNI_MINIMI_PREAVVISO - 1))) {
                    proposta.assegnaValore(c, d);
                    break;
                }
                System.out.println("Attenzione: la 'Data' di inizio deve essere successiva di almeno "
                        + Proposta.GIORNI_MINIMI_PREAVVISO + " giorni al termine (" + termine.format(ValoreCampo.FORMATTER_DATA) + "). Riprova.");
            }
            LocalDate dataConc = proposta.getDataConclusiva();
            LocalDate nuovaData = proposta.getDataInizio();
            if (dataConc != null && dataConc.isBefore(nuovaData)) {
                System.out.println("Attenzione: aggiorna la 'Data conclusiva' rispetto alla nuova data di inizio:");
                for (Campo altro : tuttiCampi) {
                    if (altro.getNome().equalsIgnoreCase(RuoloCampoBase.DATA_CONCLUSIVA.getEtichetta())) {
                        acquisisciEAggiornaCampoProposta(proposta, altro, tuttiCampi, oggi);
                        break;
                    }
                }
            }
        } else if (c.getNome().equalsIgnoreCase(RuoloCampoBase.DATA_CONCLUSIVA.getEtichetta())) {
            System.out.println("-> " + c.getNome() + " [" + c.getTipo().getDescrizione() + ", Obbligatorio]");
            if (!c.getDescrizione().isEmpty()) System.out.println("  Nota: " + c.getDescrizione());
            LocalDate dataInizio = proposta.getDataInizio();
            while (true) {
                LocalDate d = InputDati.leggiData("  Data (gg/mm/aaaa): ");
                if (dataInizio == null || !d.isBefore(dataInizio)) {
                    proposta.assegnaValore(c, d);
                    break;
                }
                System.out.println("Attenzione: la 'Data conclusiva' non può precedere la 'Data' di inizio ("
                        + dataInizio.format(ValoreCampo.FORMATTER_DATA) + "). Riprova.");
            }
        } else {
            proposta.assegnaValore(c, InputDati.leggiValorePerCampo(c));
        }
    }

    // 3. PROPOSTE IN SESSIONE
    private void gestisciProposteSessione() {
        System.out.println("\n--- PROPOSTE VALIDE IN SESSIONE (NON ANCORA PUBBLICATE) ---");
        List<Proposta> inSessione = proposteController.getProposteValideInSessione();
        if (inSessione.isEmpty()) {
            System.out.println("Nessuna proposta valida in attesa nella sessione corrente.");
            return;
        }
        for (int i = 0; i < inSessione.size(); i++) {
            Proposta p = inSessione.get(i);
            System.out.println((i + 1) + ". " + p.getTitolo() + " [Cat: " + p.getCategoria().getNome() + "]");
        }
        int sc = InputDati.leggiIntero("Scelta (0 per tornare indietro): ", 0, inSessione.size());
        if (sc == 0) return;

        Proposta selezionata = inSessione.get(sc - 1);
        System.out.println("\n" + FormattatoreDominio.schedaPropostaPerConfiguratore(selezionata));

        if (InputDati.yesOrNo("Vuoi pubblicare questa proposta in bacheca (passaggio allo stato APERTA)?")) {
            if (proposteController.pubblicaPropostaInBacheca(selezionata, facade.getOrologio().dataCorrente())) {
                salvaStatoPersistente();
                System.out.println("Proposta pubblicata in bacheca con successo!");
            } else {
                System.out.println("Attenzione: la proposta non è più valida rispetto alla data odierna di pubblicazione.");
            }
        }
    }

    // 4. BACHECA
    private void visualizzaBachecaInterattiva() {
        Bacheca bacheca = proposteController.getBacheca();
        vistaBacheca.mostraPerConfiguratore(bacheca, strutturaController.getCategorie());
        if (bacheca.isVuota()) return;

        boolean visualizzaDettaglio = InputDati.yesOrNo("Desideri visualizzare la scheda dettagliata di una proposta in bacheca?");
        while (visualizzaDettaglio) {
            List<Proposta> tutte = bacheca.getProposteAperte();
            for (int i = 0; i < tutte.size(); i++) {
                System.out.println((i + 1) + ". " + tutte.get(i).getTitolo() + " (" + tutte.get(i).getCategoria().getNome() + ")");
            }
            int sc = InputDati.leggiIntero("Seleziona proposta [1-" + tutte.size() + ", 0 per annullare]: ", 0, tutte.size());
            if (sc > 0) {
                System.out.println("\n" + FormattatoreDominio.schedaPropostaPerConfiguratore(tutte.get(sc - 1)));
            }
            visualizzaDettaglio = InputDati.yesOrNo("Desideri visualizzare un'altra scheda?");
        }
    }

    // 1. GESTIONE STRUTTURA
    private void menuGestioneStruttura() {
        String[] voci = {
            "Visualizza Campi Base (Immutabili)",
            "Gestisci Campi Comuni",
            "Gestisci Categorie e Campi Specifici"
        };
        MyMenu sottomenu = new MyMenu("GESTIONE STRUTTURA: CAMPI E CATEGORIE", voci);
        boolean indietro = false;
        while (!indietro) {
            switch (sottomenu.scegli()) {
                case 1: visualizzaCampiBase(); break;
                case 2: gestisciCampiComuni(); break;
                case 3: gestisciCategorie(); break;
                case 0: indietro = true; break;
            }
        }
    }

    private void visualizzaCampiBase() {
        System.out.println("\n--- ELENCO CAMPI BASE (CONDIVISI E IMMUTABILI) ---");
        List<Campo> base = strutturaController.getCampiBase();
        for (int i = 0; i < base.size(); i++) {
            System.out.println((i + 1) + ". " + FormattatoreDominio.formattaCampoSenzaDescrizione(base.get(i)));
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
            switch (sottomenu.scegli()) {
                case 1: elencaCampiComuni(); break;
                case 2: aggiungiCampoComune(); break;
                case 3: rimuoviCampoComune(); break;
                case 4: modificaObbligatorietaCampoComune(); break;
                case 0: indietro = true; break;
            }
        }
    }

    private void elencaCampiComuni() {
        System.out.println("\n--- Campi Comuni Attualmente Configurati ---");
        List<Campo> comuni = strutturaController.getCampiComuni();
        if (comuni.isEmpty()) {
            System.out.println("(Nessun campo comune configurato)");
        } else {
            for (int i = 0; i < comuni.size(); i++) {
                System.out.println((i + 1) + ". " + FormattatoreDominio.formattaCampo(comuni.get(i)));
            }
        }
    }

    private void aggiungiCampoComune() {
        System.out.println("\n--- Aggiunta Campo Comune ---");
        String nome = InputDati.leggiStringaNonVuota("Nome del campo: ");
        if (strutturaController.haCampoBase(nome) || strutturaController.haCampoComune(nome)
                || strutturaController.haCampoSpecificoInQualcheCategoria(nome) || strutturaController.esisteCategoria(nome)) {
            System.out.println("Errore: Il nome '" + nome + "' è già utilizzato nel sistema.");
            return;
        }
        String desc = InputDati.leggiStringa("Descrizione o nota (opzionale): ");
        TipoCampo tipo = InputDati.scegliTipoCampo();
        boolean obb = InputDati.yesOrNo("Il campo deve essere obbligatorio?");
        if (strutturaController.aggiungiCampoComune(nome, desc, obb, tipo)) {
            salvaStatoPersistente();
            System.out.println("Campo comune '" + nome + "' aggiunto con successo.");
        } else {
            System.out.println("Errore durante l'aggiunta del campo comune.");
        }
    }

    private void rimuoviCampoComune() {
        List<Campo> comuni = strutturaController.getCampiComuni();
        if (comuni.isEmpty()) {
            System.out.println("Nessun campo comune disponibile da rimuovere.");
            return;
        }
        elencaCampiComuni();
        int sc = InputDati.leggiIntero("Seleziona campo da rimuovere [1-" + comuni.size() + ", 0 per annullare]: ", 0, comuni.size());
        if (sc == 0) return;
        String nome = comuni.get(sc - 1).getNome();
        if (strutturaController.rimuoviCampoComune(nome)) {
            salvaStatoPersistente();
            System.out.println("Campo comune '" + nome + "' rimosso con successo.");
        }
    }

    private void modificaObbligatorietaCampoComune() {
        List<Campo> comuni = strutturaController.getCampiComuni();
        if (comuni.isEmpty()) {
            System.out.println("Nessun campo comune configurato.");
            return;
        }
        elencaCampiComuni();
        int sc = InputDati.leggiIntero("Seleziona campo da modificare [1-" + comuni.size() + ", 0 per annullare]: ", 0, comuni.size());
        if (sc == 0) return;
        Campo campo = comuni.get(sc - 1);
        System.out.println("Stato attuale: " + (campo.isObbligatorio() ? "Obbligatorio" : "Facoltativo"));
        boolean nuovoStato = InputDati.yesOrNo("Nuovo stato: Deve essere obbligatorio?");
        strutturaController.modificaObbligatorietaCampoComune(campo.getNome(), nuovoStato);
        salvaStatoPersistente();
        System.out.println("Obbligatorietà aggiornata.");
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
            switch (sottomenu.scegli()) {
                case 1: elencaCategorie(); break;
                case 2: creaNuovaCategoria(); break;
                case 3: rimuoviCategoria(); break;
                case 4: aggiungiCampoSpecifico(); break;
                case 5: rimuoviCampoSpecifico(); break;
                case 6: modificaObbligatorietaCampoSpecifico(); break;
                case 0: indietro = true; break;
            }
        }
    }

    private void elencaCategorie() {
        System.out.println("\n--- Categorie Registrate ---");
        List<Categoria> cats = strutturaController.getCategorie();
        if (cats.isEmpty()) {
            System.out.println("(Nessuna categoria presente)");
        } else {
            for (int i = 0; i < cats.size(); i++) {
                Categoria cat = cats.get(i);
                System.out.println((i + 1) + ". " + cat.getNome()
                        + (!cat.getDescrizione().isEmpty() ? " (" + cat.getDescrizione() + ")" : "")
                        + " [Campi specifici: " + cat.getCampiSpecifici().size() + "]");
            }
        }
    }

    private void creaNuovaCategoria() {
        String nome = InputDati.leggiStringaNonVuota("Nome della nuova categoria: ");
        if (strutturaController.esisteCategoria(nome) || strutturaController.haCampoBase(nome)
                || strutturaController.haCampoComune(nome) || strutturaController.haCampoSpecificoInQualcheCategoria(nome)) {
            System.out.println("Attenzione: il nome '" + nome + "' è già in uso.");
            return;
        }
        String desc = InputDati.leggiStringa("Descrizione della categoria (opzionale): ");
        Categoria nuovaCat = new Categoria(nome, desc);

        boolean aggiungiSubito = InputDati.yesOrNo("Desideri inserire subito dei campi specifici per questa categoria?");
        while (aggiungiSubito) {
            String nomeCampo = InputDati.leggiStringaNonVuota("Nome campo specifico: ");
            if (strutturaController.isNomeCampoPresenteInCategoria(nuovaCat, nomeCampo)) {
                System.out.println("Attenzione: il nome '" + nomeCampo + "' è già usato.");
            } else {
                String descCampo = InputDati.leggiStringa("Descrizione del campo specifico: ");
                TipoCampo tipo = InputDati.scegliTipoCampo();
                boolean obb = InputDati.yesOrNo("Il campo specifico deve essere obbligatorio?");
                nuovaCat.aggiungiCampoSpecifico(new Campo(nomeCampo, descCampo, obb, tipo));
            }
            aggiungiSubito = InputDati.yesOrNo("Desideri aggiungere un altro campo specifico?");
        }

        if (strutturaController.aggiungiCategoria(nuovaCat)) {
            salvaStatoPersistente();
            System.out.println("Categoria '" + nome + "' creata e salvata con successo!");
        } else {
            System.out.println("Errore: impossibile creare la categoria.");
        }
    }

    private void rimuoviCategoria() {
        List<Categoria> cats = strutturaController.getCategorie();
        if (cats.isEmpty()) {
            System.out.println("Nessuna categoria presente da rimuovere.");
            return;
        }
        elencaCategorie();
        int sc = InputDati.leggiIntero("Seleziona categoria da rimuovere [1-" + cats.size() + ", 0 per annullare]: ", 0, cats.size());
        if (sc == 0) return;
        String nome = cats.get(sc - 1).getNome();
        if (InputDati.yesOrNo("Confermi la rimozione della categoria '" + nome + "'?")) {
            if (strutturaController.rimuoviCategoria(nome)) {
                salvaStatoPersistente();
                System.out.println("Categoria '" + nome + "' rimossa con successo.");
            }
        }
    }

    private void aggiungiCampoSpecifico() {
        List<Categoria> cats = strutturaController.getCategorie();
        if (cats.isEmpty()) {
            System.out.println("Nessuna categoria presente.");
            return;
        }
        elencaCategorie();
        int sc = InputDati.leggiIntero("Seleziona categoria [1-" + cats.size() + ", 0 per annullare]: ", 0, cats.size());
        if (sc == 0) return;
        Categoria cat = cats.get(sc - 1);

        String nomeCampo = InputDati.leggiStringaNonVuota("Nome del campo specifico: ");
        if (strutturaController.isNomeCampoPresenteInCategoria(cat, nomeCampo)) {
            System.out.println("Errore: nome già utilizzato.");
            return;
        }
        String desc = InputDati.leggiStringa("Descrizione del campo specifico: ");
        TipoCampo tipo = InputDati.scegliTipoCampo();
        boolean obb = InputDati.yesOrNo("Il campo specifico deve essere obbligatorio?");
        if (strutturaController.aggiungiCampoSpecifico(cat.getNome(), nomeCampo, desc, obb, tipo)) {
            salvaStatoPersistente();
            System.out.println("Campo specifico aggiunto con successo.");
        }
    }

    private void rimuoviCampoSpecifico() {
        List<Categoria> cats = strutturaController.getCategorie();
        if (cats.isEmpty()) return;
        elencaCategorie();
        int scCat = InputDati.leggiIntero("Seleziona categoria [1-" + cats.size() + ", 0 per annullare]: ", 0, cats.size());
        if (scCat == 0) return;
        Categoria cat = cats.get(scCat - 1);
        List<Campo> specifici = cat.getCampiSpecifici();
        if (specifici.isEmpty()) {
            System.out.println("Nessun campo specifico presente.");
            return;
        }
        for (int i = 0; i < specifici.size(); i++) {
            System.out.println((i + 1) + ". " + FormattatoreDominio.formattaCampo(specifici.get(i)));
        }
        int scCampo = InputDati.leggiIntero("Seleziona campo da rimuovere [1-" + specifici.size() + ", 0 per annullare]: ", 0, specifici.size());
        if (scCampo == 0) return;
        if (strutturaController.rimuoviCampoSpecifico(cat.getNome(), specifici.get(scCampo - 1).getNome())) {
            salvaStatoPersistente();
            System.out.println("Campo specifico rimosso.");
        }
    }

    private void modificaObbligatorietaCampoSpecifico() {
        List<Categoria> cats = strutturaController.getCategorie();
        if (cats.isEmpty()) return;
        elencaCategorie();
        int scCat = InputDati.leggiIntero("Seleziona categoria [1-" + cats.size() + ", 0 per annullare]: ", 0, cats.size());
        if (scCat == 0) return;
        Categoria cat = cats.get(scCat - 1);
        List<Campo> specifici = cat.getCampiSpecifici();
        if (specifici.isEmpty()) {
            System.out.println("Nessun campo specifico presente.");
            return;
        }
        for (int i = 0; i < specifici.size(); i++) {
            System.out.println((i + 1) + ". " + FormattatoreDominio.formattaCampo(specifici.get(i)));
        }
        int scCampo = InputDati.leggiIntero("Seleziona campo [1-" + specifici.size() + ", 0 per annullare]: ", 0, specifici.size());
        if (scCampo == 0) return;
        Campo campo = specifici.get(scCampo - 1);
        boolean nuovoStato = InputDati.yesOrNo("Nuovo stato: Deve essere obbligatorio?");
        strutturaController.modificaObbligatorietaCampoSpecifico(cat.getNome(), campo.getNome(), nuovoStato);
        salvaStatoPersistente();
        System.out.println("Obbligatorietà aggiornata.");
    }

    // 5. CONFIGURAZIONE COMPLETA
    private void visualizzaConfigurazioneCompleta() {
        System.out.println("\n=======================================================");
        System.out.println("           CONFIGURAZIONE COMPLESSIVA SISTEMA          ");
        System.out.println("=======================================================");

        System.out.println("\n[1] CAMPI BASE:");
        List<Campo> base = strutturaController.getCampiBase();
        for (Campo c : base) {
            System.out.println("   * " + FormattatoreDominio.formattaCampo(c));
        }

        System.out.println("\n[2] CAMPI COMUNI:");
        List<Campo> comuni = strutturaController.getCampiComuni();
        if (comuni.isEmpty()) {
            System.out.println("   (Nessun campo comune configurato)");
        } else {
            for (Campo c : comuni) {
                System.out.println("   * " + FormattatoreDominio.formattaCampo(c));
            }
        }

        System.out.println("\n[3] CATEGORIE E RELATIVE SCHEDE CAMPI:");
        List<Categoria> categorie = strutturaController.getCategorie();
        if (categorie.isEmpty()) {
            System.out.println("   (Nessuna categoria attualmente configurata)");
        } else {
            for (Categoria cat : categorie) {
                System.out.println("\n-------------------------------------------------------");
                System.out.println("CATEGORIA: " + cat.getNome().toUpperCase());
                if (!cat.getDescrizione().isEmpty()) System.out.println("Descrizione: " + cat.getDescrizione());
                System.out.println("  Campi specifici (" + cat.getCampiSpecifici().size() + "):");
                for (Campo cs : cat.getCampiSpecifici()) {
                    System.out.println("     - " + FormattatoreDominio.formattaCampo(cs));
                }
            }
            System.out.println("-------------------------------------------------------");
        }
    }

    private void salvaStatoPersistente() {
        try {
            facade.salvaDati();
        } catch (Exception e) {
            System.out.println("Avviso: impossibile salvare lo stato su disco: " + e.getMessage());
        }
    }
}
