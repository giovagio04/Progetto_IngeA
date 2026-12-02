package it.unibs.ing.iniziative;

import it.unibs.ing.iniziative.controller.ConfigurazioneController;
import it.unibs.ing.iniziative.model.*;
import it.unibs.ing.iniziative.storage.DatiSistema;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Utility per generare e salvare in modo persistente (dati_sistema.dat) il dataset
 * dimostrativo richiesto per la prova orale (Punto 6, pag. 30 del PDF):
 * - credenziali di almeno 2 configuratori (marco_cfg / pass123, elena_cfg / pass123, oltre a config / config);
 * - credenziali di almeno 3 fruitori (luca_fru / pass123, sara_fru / pass123, paolo_fru / pass123);
 * - almeno 2 categorie di iniziative (Gite, Sport) con campi comuni e specifici;
 * - almeno 3 proposte APERTE, 2 CONFERMATE, 1 CONCLUSA, 1 ANNULLATA (cancellata) e 1 RITIRATA.
 *
 * Tutte le date vengono generate dinamicamente rispetto a LocalDate.now(), così da poter
 * rieseguire questa classe il giorno stesso della prova orale mantenendo intatti gli stati all'avvio.
 */
public class PreparaDatiDemoOrale {

    public static void main(String[] args) throws IOException {
        LocalDate oggi = LocalDate.now();
        DatiSistema ds = new DatiSistema();
        ds.getConfigurazioneSistema().inizializzaCampiBasePredefiniti();
        ConfigurazioneController controller = new ConfigurazioneController(ds);

        // 1. Almeno 2 Configuratori personali (più 'config'/'config' disponibile per nuovi accessi)
        Configuratore def1 = (Configuratore) controller.login("config", "config");
        Configuratore cfg1 = controller.registraNuovoConfiguratore(def1, "marco_cfg", "pass123");
        Configuratore def2 = (Configuratore) controller.login("config", "config");
        Configuratore cfg2 = controller.registraNuovoConfiguratore(def2, "elena_cfg", "pass123");

        // 2. Almeno 3 Fruitori
        controller.registraFruitore("luca_fru", "pass123");
        controller.registraFruitore("sara_fru", "pass123");
        controller.registraFruitore("paolo_fru", "pass123");

        // 3. Campi Comuni e almeno 2 Categorie con Campi Specifici
        controller.aggiungiCampoComune("Note", "Informazioni aggiuntive sull'iniziativa", false, TipoCampo.STRINGA);
        controller.aggiungiCampoComune("Compreso nella quota", "Voci di spesa incluse nella quota individuale", false, TipoCampo.STRINGA);

        controller.creaCategoria("Gite", "Escursioni, visite guidate e gite fuori porta");
        controller.aggiungiCampoSpecifico("Gite", "Mezzo di trasporto", "Mezzo previsto per lo spostamento", true, TipoCampo.STRINGA);

        controller.creaCategoria("Sport", "Tornei ed eventi sportivi amatoriali");
        controller.aggiungiCampoSpecifico("Sport", "Certificato medico", "Obbligo di certificato medico non agonistico", true, TipoCampo.BOOLEANO);

        Categoria gite = controller.getCategoria("Gite");
        Categoria sport = controller.getCategoria("Sport");

        // 4. Creazione storica delle proposte:
        // A) 1 Proposta CONCLUSA (pubblicata a oggi-20, termine oggi-15, svolta a oggi-10)
        LocalDate dPassata = oggi.minusDays(20);
        Proposta pConclusa = creaEPubblica(controller, gite, cfg1,
                "Gita Storica sul Lago di Garda", 2, "Stazione FS Brescia", 18.00,
                dPassata, oggi.minusDays(15), oggi.minusDays(10), oggi.minusDays(10),
                "Pullman GT", null, "Biglietto battello incluso");
        controller.iscriviFruitoreAProposta(pConclusa, "luca_fru", dPassata.plusDays(1));
        controller.iscriviFruitoreAProposta(pConclusa, "sara_fru", dPassata.plusDays(2));

        // B) 1 Proposta ANNULLATA / CANCELLATA (pubblicata a oggi-20, termine oggi-15, richiesti 4 ma solo 1 iscritto)
        Proposta pAnnullata = creaEPubblica(controller, sport, cfg2,
                "Torneo Amatoriale di Pallavolo", 4, "Palazzetto San Filippo", 5.00,
                dPassata, oggi.minusDays(15), oggi.minusDays(8), oggi.minusDays(8),
                null, true, "Acqua e spogliatoi");
        controller.iscriviFruitoreAProposta(pAnnullata, "paolo_fru", dPassata.plusDays(1));

        // Scadenza a oggi-14 (pConclusa -> CONFERMATA, pAnnullata -> ANNULLATA) e conclusione a oggi-9 (pConclusa -> CONCLUSA)
        controller.aggiornaStatiEScadenze(oggi.minusDays(14));
        controller.aggiornaStatiEScadenze(oggi.minusDays(9));

        // C) 2 Proposte CONFERMATE (pubblicate a oggi-8, termine oggi-3, data inizio futura così sono anche ritirabili!)
        LocalDate dRecente = oggi.minusDays(8);
        Proposta pConf1 = creaEPubblica(controller, gite, cfg1,
                "Visita Mostra Guido Crepax", 2, "Museo di Santa Giulia, Brescia", 12.00,
                dRecente, oggi.minusDays(3), oggi.plusDays(4), oggi.plusDays(4),
                "A piedi (ritrovo in biglietteria)", null, "Ingresso mostra + audioguida");
        controller.iscriviFruitoreAProposta(pConf1, "luca_fru", dRecente.plusDays(1));
        controller.iscriviFruitoreAProposta(pConf1, "sara_fru", dRecente.plusDays(2));

        Proposta pConf2 = creaEPubblica(controller, sport, cfg2,
                "Corsa Podistica delle Colline", 2, "Parco delle Colline, Collebeato", 8.00,
                dRecente, oggi.minusDays(2), oggi.plusDays(6), oggi.plusDays(6),
                null, true, "Pacco gara e ristoro finale");
        controller.iscriviFruitoreAProposta(pConf2, "sara_fru", dRecente.plusDays(1));
        controller.iscriviFruitoreAProposta(pConf2, "paolo_fru", dRecente.plusDays(2));

        controller.aggiornaStatiEScadenze(oggi);

        // D) 1 Proposta RITIRATA (pubblicata a oggi-4, iscritti luca_fru e paolo_fru, ritirata oggi per forza maggiore)
        LocalDate dRitiroOrig = oggi.minusDays(4);
        Proposta pRitirata = creaEPubblica(controller, gite, cfg1,
                "Serata Astronomica alla Specola Cidnea", 5, "Castello di Brescia", 0.00,
                dRitiroOrig, oggi.plusDays(2), oggi.plusDays(5), oggi.plusDays(5),
                "Mezzi propri", null, "Ingresso gratuito");
        controller.iscriviFruitoreAProposta(pRitirata, "luca_fru", dRitiroOrig.plusDays(1));
        controller.iscriviFruitoreAProposta(pRitirata, "paolo_fru", dRitiroOrig.plusDays(1));
        controller.ritiraProposta(pRitirata, oggi, "Chiusura straordinaria per manutenzione telescopio");

        // E) 3 Proposte APERTE in Bacheca
        Proposta pAperta1 = creaEPubblica(controller, gite, cfg1,
                "Gita a Montisola", 10, "Sulzano - Imbarcadero", 15.00,
                oggi, oggi.plusDays(5), oggi.plusDays(9), oggi.plusDays(9),
                "Traghetto di linea", null, "Traghetto A/R");
        controller.iscriviFruitoreAProposta(pAperta1, "luca_fru", oggi);

        Proposta pAperta2 = creaEPubblica(controller, sport, cfg2,
                "Pomeriggio Scacchistico e Torneo Lampo", 8, "Circolo Culturale Cittadino", 0.00,
                oggi, oggi.plusDays(7), oggi.plusDays(11), oggi.plusDays(11),
                null, false, null);
        controller.iscriviFruitoreAProposta(pAperta2, "sara_fru", oggi);
        controller.iscriviFruitoreAProposta(pAperta2, "paolo_fru", oggi);

        Proposta pAperta3 = creaEPubblica(controller, sport, cfg1,
                "Trekking di Due Giorni in Valcamonica", 6, "Edolo - Piazzale Stazione", 65.00,
                oggi, oggi.plusDays(10), oggi.plusDays(14), oggi.plusDays(15),
                null, true, "Mezza pensione in rifugio");
        controller.iscriviFruitoreAProposta(pAperta3, "luca_fru", oggi);

        assert controller.checkInvariant() : "Invariante violato nella generazione del dataset demo";
        controller.salvaDati();

        System.out.println("=================================================================");
        System.out.println(" DATASET DIMOSTRATIVO PROVA ORALE SALVATO IN 'dati_sistema.dat' ");
        System.out.println("=================================================================");
        System.out.println("Configuratori : marco_cfg / pass123  |  elena_cfg / pass123  (più config / config)");
        System.out.println("Fruitori      : luca_fru / pass123   |  sara_fru / pass123   |  paolo_fru / pass123");
        System.out.println("Categorie     : Gite, Sport");
        System.out.println("Proposte      : 3 APERTE, 2 CONFERMATE, 1 CONCLUSA, 1 ANNULLATA, 1 RITIRATA");
        System.out.println("=================================================================");
    }

    private static Proposta creaEPubblica(ConfigurazioneController controller, Categoria cat, Configuratore autore,
                                          String titolo, int partecipanti, String luogo, double quota,
                                          LocalDate dataPubb, LocalDate termine, LocalDate inizio, LocalDate fine,
                                          String mezzoTrasporto, Boolean certificatoMedico, String compresoQuota) {
        Proposta p = new Proposta(cat, autore);
        for (Campo c : controller.getTuttiICampiCategoria(cat)) {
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
        List<String> errori = controller.validaERegistraPropostaInSessione(p, dataPubb);
        if (!errori.isEmpty()) {
            throw new IllegalStateException("Errore creazione proposta demo '" + titolo + "': " + errori);
        }
        if (!controller.pubblicaPropostaInBacheca(p, dataPubb)) {
            throw new IllegalStateException("Impossibile pubblicare proposta demo '" + titolo + "'");
        }
        return p;
    }
}
