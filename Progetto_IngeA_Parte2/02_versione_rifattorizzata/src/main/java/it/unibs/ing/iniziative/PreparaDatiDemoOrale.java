package it.unibs.ing.iniziative;

import it.unibs.ing.iniziative.controller.SistemaIniziativeFacade;
import it.unibs.ing.iniziative.model.*;
import it.unibs.ing.iniziative.service.OrologioReale;
import it.unibs.ing.iniziative.storage.FileRepositoryDati;
import it.unibs.ing.iniziative.storage.PersistenzaException;

import java.io.File;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Utility per generare il dataset dimostrativo persistente (dati_sistema.dat)
 * nella versione rifattorizzata, passando integralmente attraverso {@link SistemaIniziativeFacade},
 * i 5 Use-Case Controller e i pattern GoF State & Observer.
 */
public class PreparaDatiDemoOrale {

    public static void main(String[] args) throws PersistenzaException {
        File fileDati = new File(FileRepositoryDati.FILE_DATI_DEFAULT);
        if (fileDati.exists()) {
            fileDati.delete();
        }

        LocalDate oggi = LocalDate.now();
        SistemaIniziativeFacade facade = SistemaIniziativeFacade.inizializza(
                new FileRepositoryDati(fileDati), new OrologioReale());

        facade.struttura().inizializzaCampiBasePredefiniti();

        // 1. 2 Configuratori personali (più config/config)
        Configuratore def1 = (Configuratore) facade.autenticazione().login("config", "config");
        Configuratore cfg1 = facade.autenticazione().registraNuovoConfiguratore(def1, "marco_cfg", "pass123");
        Configuratore def2 = (Configuratore) facade.autenticazione().login("config", "config");
        Configuratore cfg2 = facade.autenticazione().registraNuovoConfiguratore(def2, "elena_cfg", "pass123");

        // 2. 3 Fruitori
        facade.autenticazione().registraFruitore("luca_fru", "pass123");
        facade.autenticazione().registraFruitore("sara_fru", "pass123");
        facade.autenticazione().registraFruitore("paolo_fru", "pass123");

        // 3. Campi Comuni e 2 Categorie con Campi Specifici
        facade.struttura().aggiungiCampoComune("Note", "Informazioni aggiuntive sull'iniziativa", false, TipoCampo.STRINGA);
        facade.struttura().aggiungiCampoComune("Compreso nella quota", "Voci di spesa incluse nella quota individuale", false, TipoCampo.STRINGA);

        facade.struttura().creaCategoria("Gite", "Escursioni, visite guidate e gite fuori porta");
        facade.struttura().aggiungiCampoSpecifico("Gite", "Mezzo di trasporto", "Mezzo previsto per lo spostamento", true, TipoCampo.STRINGA);

        facade.struttura().creaCategoria("Sport", "Tornei ed eventi sportivi amatoriali");
        facade.struttura().aggiungiCampoSpecifico("Sport", "Certificato medico", "Obbligo di certificato medico non agonistico", true, TipoCampo.BOOLEANO);

        Categoria gite = facade.struttura().getCategoria("Gite");
        Categoria sport = facade.struttura().getCategoria("Sport");

        // A) 1 Proposta CONCLUSA
        LocalDate dPassata = oggi.minusDays(20);
        Proposta pConclusa = creaEPubblica(facade, gite, cfg1,
                "Gita Storica sul Lago di Garda", 2, "Stazione FS Brescia", 18.00,
                dPassata, oggi.minusDays(15), oggi.minusDays(10), oggi.minusDays(10),
                "Pullman GT", null, "Biglietto battello incluso");
        facade.fruitore().iscriviFruitoreAProposta(pConclusa, "luca_fru", dPassata.plusDays(1));
        facade.fruitore().iscriviFruitoreAProposta(pConclusa, "sara_fru", dPassata.plusDays(2));

        // B) 1 Proposta ANNULLATA
        Proposta pAnnullata = creaEPubblica(facade, sport, cfg2,
                "Torneo Amatoriale di Pallavolo", 4, "Palazzetto San Filippo", 5.00,
                dPassata, oggi.minusDays(15), oggi.minusDays(8), oggi.minusDays(8),
                null, true, "Acqua e spogliatoi");
        facade.fruitore().iscriviFruitoreAProposta(pAnnullata, "paolo_fru", dPassata.plusDays(1));

        facade.proposte().aggiornaStatiEScadenze(oggi.minusDays(14));
        facade.proposte().aggiornaStatiEScadenze(oggi.minusDays(9));

        // C) 2 Proposte CONFERMATE (future, quindi anche ritirabili)
        LocalDate dRecente = oggi.minusDays(8);
        Proposta pConf1 = creaEPubblica(facade, gite, cfg1,
                "Visita Mostra Guido Crepax", 2, "Museo di Santa Giulia, Brescia", 12.00,
                dRecente, oggi.minusDays(3), oggi.plusDays(4), oggi.plusDays(4),
                "A piedi (ritrovo in biglietteria)", null, "Ingresso mostra + audioguida");
        facade.fruitore().iscriviFruitoreAProposta(pConf1, "luca_fru", dRecente.plusDays(1));
        facade.fruitore().iscriviFruitoreAProposta(pConf1, "sara_fru", dRecente.plusDays(2));

        Proposta pConf2 = creaEPubblica(facade, sport, cfg2,
                "Corsa Podistica delle Colline", 2, "Parco delle Colline, Collebeato", 8.00,
                dRecente, oggi.minusDays(2), oggi.plusDays(6), oggi.plusDays(6),
                null, true, "Pacco gara e ristoro finale");
        facade.fruitore().iscriviFruitoreAProposta(pConf2, "sara_fru", dRecente.plusDays(1));
        facade.fruitore().iscriviFruitoreAProposta(pConf2, "paolo_fru", dRecente.plusDays(2));

        facade.proposte().aggiornaStatiEScadenze(oggi);

        // D) 1 Proposta RITIRATA
        LocalDate dRitiroOrig = oggi.minusDays(4);
        Proposta pRitirata = creaEPubblica(facade, gite, cfg1,
                "Serata Astronomica alla Specola Cidnea", 5, "Castello di Brescia", 0.00,
                dRitiroOrig, oggi.plusDays(2), oggi.plusDays(5), oggi.plusDays(5),
                "Mezzi propri", null, "Ingresso gratuito");
        facade.fruitore().iscriviFruitoreAProposta(pRitirata, "luca_fru", dRitiroOrig.plusDays(1));
        facade.fruitore().iscriviFruitoreAProposta(pRitirata, "paolo_fru", dRitiroOrig.plusDays(1));
        facade.proposte().ritiraProposta(pRitirata, oggi, "Chiusura straordinaria per manutenzione telescopio");

        // E) 3 Proposte APERTE
        Proposta pAperta1 = creaEPubblica(facade, gite, cfg1,
                "Gita a Montisola", 10, "Sulzano - Imbarcadero", 15.00,
                oggi, oggi.plusDays(5), oggi.plusDays(9), oggi.plusDays(9),
                "Traghetto di linea", null, "Traghetto A/R");
        facade.fruitore().iscriviFruitoreAProposta(pAperta1, "luca_fru", oggi);

        Proposta pAperta2 = creaEPubblica(facade, sport, cfg2,
                "Pomeriggio Scacchistico e Torneo Lampo", 8, "Circolo Culturale Cittadino", 0.00,
                oggi, oggi.plusDays(7), oggi.plusDays(11), oggi.plusDays(11),
                null, false, null);
        facade.fruitore().iscriviFruitoreAProposta(pAperta2, "sara_fru", oggi);
        facade.fruitore().iscriviFruitoreAProposta(pAperta2, "paolo_fru", oggi);

        Proposta pAperta3 = creaEPubblica(facade, sport, cfg1,
                "Trekking di Due Giorni in Valcamonica", 6, "Edolo - Piazzale Stazione", 65.00,
                oggi, oggi.plusDays(10), oggi.plusDays(14), oggi.plusDays(15),
                null, true, "Mezza pensione in rifugio");
        facade.fruitore().iscriviFruitoreAProposta(pAperta3, "luca_fru", oggi);

        assert facade.checkInvariant() : "Invariante violato nella generazione del dataset demo";
        facade.salvaDati();

        System.out.println("=================================================================");
        System.out.println(" DATASET DEMO (PARTE II RIFATTORIZZATA) SALVATO IN dati_sistema.dat");
        System.out.println("=================================================================");
        System.out.println("Configuratori : marco_cfg / pass123  |  elena_cfg / pass123  (+ config/config)");
        System.out.println("Fruitori      : luca_fru / pass123   |  sara_fru / pass123   |  paolo_fru / pass123");
        System.out.println("Proposte      : 3 APERTE, 2 CONFERMATE, 1 CONCLUSA, 1 ANNULLATA, 1 RITIRATA");
        System.out.println("=================================================================");
    }

    private static Proposta creaEPubblica(SistemaIniziativeFacade facade, Categoria cat, Configuratore autore,
                                          String titolo, int partecipanti, String luogo, double quota,
                                          LocalDate dataPubb, LocalDate termine, LocalDate inizio, LocalDate fine,
                                          String mezzoTrasporto, Boolean certificatoMedico, String compresoQuota) {
        Proposta p = new Proposta(cat, autore);
        for (Campo c : facade.struttura().getTuttiICampiCategoria(cat)) {
            switch (c.getNome()) {
                case "Titolo": p.assegnaValore(c, titolo); break;
                case "Numero di partecipanti": p.assegnaValore(c, partecipanti); break;
                case "Termine ultimo di iscrizione": p.assegnaValore(c, termine); break;
                case "Luogo": p.assegnaValore(c, luogo); break;
                case "Data": p.assegnaValore(c, inizio); break;
                case "Ora": p.assegnaValore(c, LocalTime.of(9, 30)); break;
                case "Quota individuale": p.assegnaValore(c, quota); break;
                case "Data conclusiva": p.assegnaValore(c, fine); break;
                case "Mezzo di trasporto":
                    if (mezzoTrasporto != null) p.assegnaValore(c, mezzoTrasporto);
                    break;
                case "Certificato medico":
                    if (certificatoMedico != null) p.assegnaValore(c, certificatoMedico);
                    break;
                case "Compreso nella quota":
                    if (compresoQuota != null) p.assegnaValore(c, compresoQuota);
                    break;
            }
        }
        List<String> errori = facade.proposte().validaERegistraPropostaInSessione(p, dataPubb);
        if (!errori.isEmpty()) {
            throw new IllegalStateException("Errore proposta demo '" + titolo + "': " + errori);
        }
        if (!facade.proposte().pubblicaPropostaInBacheca(p, dataPubb)) {
            throw new IllegalStateException("Impossibile pubblicare proposta demo '" + titolo + "'");
        }
        return p;
    }
}
