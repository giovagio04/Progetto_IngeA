package it.unibs.ing.iniziative.ui;

import it.unibs.ing.iniziative.controller.FruitoreController;
import it.unibs.ing.iniziative.controller.ProposteController;
import it.unibs.ing.iniziative.controller.SistemaIniziativeFacade;
import it.unibs.ing.iniziative.controller.StrutturaController;
import it.unibs.ing.iniziative.model.Bacheca;
import it.unibs.ing.iniziative.model.Fruitore;
import it.unibs.ing.iniziative.model.Proposta;
import it.unibs.ing.iniziative.model.SpazioPersonale;
import it.unibs.ing.iniziative.model.ValoreCampo;
import it.unibs.ing.iniziative.ui.view.FormattatoreDominio;
import it.unibs.ing.iniziative.ui.view.VistaBacheca;
import it.unibs.ing.iniziative.ui.view.VistaSpazioPersonale;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Interfaccia console (Presentation Layer) per il Fruitore (Versione Rifattorizzata - Parte II).
 *
 * Accede al sistema tramite {@link SistemaIniziativeFacade} e delega il rendering
 * a {@link VistaBacheca}, {@link VistaSpazioPersonale} e {@link FormattatoreDominio}.
 */
public class MenuFruitore {

    private final SistemaIniziativeFacade facade;
    private final StrutturaController strutturaController;
    private final ProposteController proposteController;
    private final FruitoreController fruitoreController;
    private final Fruitore fruitore;

    private final VistaBacheca vistaBacheca;
    private final VistaSpazioPersonale vistaSpazioPersonale;

    public MenuFruitore(SistemaIniziativeFacade facade, Fruitore fruitore) {
        assert facade != null : "Precondizione violata: facade non può essere nulla";
        assert fruitore != null : "Precondizione violata: fruitore non può essere nullo";
        this.facade = facade;
        this.strutturaController = facade.struttura();
        this.proposteController = facade.proposte();
        this.fruitoreController = facade.fruitore();
        this.fruitore = fruitore;
        this.vistaBacheca = new VistaBacheca();
        this.vistaSpazioPersonale = new VistaSpazioPersonale();
    }

    public void esegui() {
        boolean esci = false;
        while (!esci) {
            proposteController.aggiornaStatiEScadenze();
            SpazioPersonale sp = fruitore.getSpazioPersonale();
            int numNotifiche = sp.getNumeroNotifiche();

            String[] voci = {
                "Visualizza Bacheca Proposte Aperte (per Categoria)",
                "Aderisci a una Proposta Aperta",
                "Disdici Iscrizione a una Proposta Aperta",
                "Visualizza Iniziative a cui sei Iscritto",
                "Accedi allo Spazio Personale (Notifiche: " + numNotifiche + ")"
            };
            String titoloMenu = "MENU FRUITORE - Utente: " + fruitore.getUsername()
                    + (numNotifiche > 0 ? " [" + numNotifiche + " notifica/e]" : "");
            MyMenu menu = new MyMenu(titoloMenu, voci);

            switch (menu.scegli()) {
                case 1: visualizzaBacheca(); break;
                case 2: aderisciAProposta(); break;
                case 3: disdiciIscrizione(); break;
                case 4: visualizzaMieIscrizioni(); break;
                case 5: gestisciSpazioPersonale(); break;
                case 0: esci = true; break;
            }
        }
    }

    private void visualizzaBacheca() {
        Bacheca bacheca = proposteController.getBacheca();
        vistaBacheca.mostraPerFruitore(bacheca, strutturaController.getCategorie(), fruitore.getUsername());
        if (bacheca.isVuota()) return;

        boolean visualizzaDettaglio = InputDati.yesOrNo("Desideri visualizzare la scheda dettagliata di una proposta?");
        while (visualizzaDettaglio) {
            List<Proposta> aperte = bacheca.getProposteAperte();
            for (int i = 0; i < aperte.size(); i++) {
                Proposta p = aperte.get(i);
                System.out.println((i + 1) + ". " + p.getTitolo() + " (" + p.getCategoria().getNome() + ")"
                        + (p.isIscritto(fruitore.getUsername()) ? " [SEI ISCRITTO]" : ""));
            }
            int sc = InputDati.leggiIntero("Seleziona proposta [1-" + aperte.size() + ", 0 per annullare]: ", 0, aperte.size());
            if (sc > 0) {
                System.out.println("\n" + FormattatoreDominio.schedaPropostaPerFruitore(aperte.get(sc - 1)));
            }
            visualizzaDettaglio = InputDati.yesOrNo("Desideri visualizzare un'altra scheda?");
        }
    }

    private void aderisciAProposta() {
        System.out.println("\n--- ADESIONE A UN'INIZIATIVA APERTA ---");
        List<Proposta> aperte = proposteController.getBacheca().getProposteAperte();
        if (aperte.isEmpty()) {
            System.out.println("Attualmente non ci sono proposte aperte in bacheca.");
            return;
        }

        for (int i = 0; i < aperte.size(); i++) {
            Proposta p = aperte.get(i);
            String statoIscritto = p.isIscritto(fruitore.getUsername()) ? " -> [SEI GIÀ ISCRITTO]" : "";
            System.out.println((i + 1) + ". " + p.getTitolo() + " [Cat: " + p.getCategoria().getNome()
                    + " | Posti: " + p.getNumeroAderenti() + "/" + p.getNumeroPartecipanti()
                    + " | Termine: " + (p.getTermineIscrizione() != null ? p.getTermineIscrizione().format(ValoreCampo.FORMATTER_DATA) : "-")
                    + "]" + statoIscritto);
        }

        int sc = InputDati.leggiIntero("Seleziona la proposta a cui aderire [1-" + aperte.size() + ", 0 per annullare]: ", 0, aperte.size());
        if (sc == 0) return;

        Proposta scelta = aperte.get(sc - 1);
        System.out.println("\n" + FormattatoreDominio.schedaPropostaPerFruitore(scelta));

        if (scelta.isIscritto(fruitore.getUsername())) {
            System.out.println("Risulti già iscritto a questa proposta.");
            return;
        }
        if (scelta.isAlCompleto()) {
            System.out.println("La proposta ha già raggiunto la capienza massima (" + scelta.getNumeroPartecipanti() + ").");
            return;
        }

        if (InputDati.yesOrNo("Confermi la tua adesione all'iniziativa '" + scelta.getTitolo() + "'?")) {
            String errore = fruitoreController.iscriviFruitoreAProposta(scelta, fruitore.getUsername(), facade.getOrologio().dataCorrente());
            if (errore != null) {
                System.out.println("Errore: " + errore);
            } else {
                salvaStatoPersistente();
                System.out.println("\n[SUCCESSO] Iscrizione registrata! Partecipanti: "
                        + scelta.getNumeroAderenti() + " / " + scelta.getNumeroPartecipanti());
            }
        }
    }

    private void disdiciIscrizione() {
        System.out.println("\n--- DISDETTA ISCRIZIONE DA UN'INIZIATIVA APERTA ---");
        List<Proposta> mieAperte = new ArrayList<>();
        for (Proposta p : proposteController.getBacheca().getProposteAperte()) {
            if (p.isIscritto(fruitore.getUsername())) {
                mieAperte.add(p);
            }
        }

        if (mieAperte.isEmpty()) {
            System.out.println("Non risulti attualmente iscritto ad alcuna proposta aperta in bacheca.");
            return;
        }

        for (int i = 0; i < mieAperte.size(); i++) {
            Proposta p = mieAperte.get(i);
            System.out.println((i + 1) + ". " + p.getTitolo() + " [Cat: " + p.getCategoria().getNome()
                    + " | Termine: " + (p.getTermineIscrizione() != null ? p.getTermineIscrizione().format(ValoreCampo.FORMATTER_DATA) : "-")
                    + " | Aderenti: " + p.getNumeroAderenti() + "/" + p.getNumeroPartecipanti() + "]");
        }

        int sc = InputDati.leggiIntero("Seleziona la proposta da cui disdire [1-" + mieAperte.size() + ", 0 per annullare]: ", 0, mieAperte.size());
        if (sc == 0) return;

        Proposta scelta = mieAperte.get(sc - 1);
        if (InputDati.yesOrNo("Confermi la cancellazione della tua iscrizione a '" + scelta.getTitolo() + "'?")) {
            String errore = fruitoreController.disdiciIscrizioneFruitore(scelta, fruitore.getUsername(), facade.getOrologio().dataCorrente());
            if (errore != null) {
                System.out.println("Errore: " + errore);
            } else {
                salvaStatoPersistente();
                System.out.println("\n[SUCCESSO] Iscrizione cancellata! Posti occupati: "
                        + scelta.getNumeroAderenti() + " / " + scelta.getNumeroPartecipanti());
            }
        }
    }

    private void visualizzaMieIscrizioni() {
        System.out.println("\n=======================================================");
        System.out.println("           LE MIE ISCRIZIONI ALLE INIZIATIVE           ");
        System.out.println("=======================================================");

        List<Proposta> mie = fruitoreController.getPropostePerFruitore(fruitore.getUsername());
        if (mie.isEmpty()) {
            System.out.println("Non risulti attualmente iscritto ad alcuna iniziativa.");
        } else {
            for (int i = 0; i < mie.size(); i++) {
                Proposta p = mie.get(i);
                System.out.println("[" + (i + 1) + "] " + p.getTitolo() + " (Categoria: " + p.getCategoria().getNome() + ")");
                System.out.println("    Stato: " + p.getStato().getDescrizione());
                System.out.println("    Data Inizio: " + (p.getDataInizio() != null ? p.getDataInizio().format(ValoreCampo.FORMATTER_DATA) : "-")
                        + " | Ora: " + (p.getOra() != null ? p.getOra().format(ValoreCampo.FORMATTER_ORA) : "-"));
                System.out.println("    Luogo: " + (p.getLuogo() != null ? p.getLuogo() : "-"));
                System.out.println("    Quota individuale: "
                        + (p.getQuotaIndividuale() != null ? String.format(Locale.ITALY, "%.2f €", p.getQuotaIndividuale()) : "-"));
                System.out.println("    Aderenti: " + p.getNumeroAderenti() + " / " + p.getNumeroPartecipanti());
            }
        }
        System.out.println("=======================================================");
    }

    private void gestisciSpazioPersonale() {
        SpazioPersonale sp = fruitore.getSpazioPersonale();
        boolean indietro = false;
        while (!indietro) {
            vistaSpazioPersonale.mostra(sp);
            if (sp.isVuoto()) break;

            String[] voci = { "Cancella selettivamente una notifica" };
            MyMenu menuSpazio = new MyMenu("OPZIONI SPAZIO PERSONALE", voci);
            if (menuSpazio.scegli() == 1) {
                int id = InputDati.leggiInteroConMinimo("Inserisci il numero (#ID) della notifica da cancellare (0 per annullare): ", 0);
                if (id > 0) {
                    if (fruitoreController.rimuoviNotificaFruitore(fruitore, id)) {
                        salvaStatoPersistente();
                        System.out.println("Notifica #" + id + " rimossa con successo.");
                    } else {
                        System.out.println("Nessuna notifica trovata con ID #" + id + ".");
                    }
                }
            } else {
                indietro = true;
            }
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
