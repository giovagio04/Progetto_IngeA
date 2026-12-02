package it.unibs.ing.iniziative.test;

import it.unibs.ing.iniziative.batch.EsitoImportazione;
import it.unibs.ing.iniziative.controller.ConfigurazioneController;
import it.unibs.ing.iniziative.model.*;
import it.unibs.ing.iniziative.storage.DatiSistema;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Suite di test BLACK-BOX (Equivalence Partitioning + Boundary Value Analysis)
 * sulla Versione 5 pre-refactoring, a copertura degli scenari principali
 * dei casi d'uso più importanti prima di avviare gli interventi di rifattorizzazione.
 */
@DisplayName("Black-Box Test Suite - Casi d'Uso Principali (V5 Pre-Refactoring)")
class BlackBoxCasiUsoV5Test {

    private DatiSistema dati;
    private ConfigurazioneController controller;
    private Configuratore cfg;
    private Categoria catSport;
    private LocalDate oggi;

    @BeforeEach
    void setUp() {
        dati = new DatiSistema();
        controller = new ConfigurazioneController(dati);
        oggi = LocalDate.of(2026, 6, 1);

        // UC1 + UC2: Login predefinito -> registrazione configuratore personale
        Configuratore def = (Configuratore) controller.login("config", "config");
        assertNotNull(def);
        assertTrue(def.isUsaCredenzialiPredefinite());
        cfg = controller.registraNuovoConfiguratore(def, "marco_cfg", "pass123");
        assertNotNull(cfg);

        // UC3: Fissaggio 8 campi base
        assertTrue(controller.inizializzaCampiBasePredefiniti());

        // UC4 + UC7 + UC8: Struttura minima (1 campo comune + 1 categoria + 1 campo specifico)
        assertTrue(controller.aggiungiCampoComune("Note", "Note aggiuntive", false, TipoCampo.STRINGA));
        assertTrue(controller.creaCategoria("Sport", "Attività sportive"));
        assertTrue(controller.aggiungiCampoSpecifico("Sport", "Certificato medico", "Idoneità", true, TipoCampo.BOOLEANO));
        catSport = controller.getCategoria("Sport");
    }

    private Proposta creaPropostaBase(String titolo, int partecipanti, LocalDate termine,
                                      LocalDate dataInizio, LocalDate dataFine, double quota, Boolean cert) {
        Proposta p = new Proposta(catSport, cfg);
        for (Campo c : controller.getTuttiICampiCategoria(catSport)) {
            switch (c.getNome()) {
                case "Titolo": p.assegnaValore(c, titolo); break;
                case "Numero di partecipanti": p.assegnaValore(c, partecipanti); break;
                case "Termine ultimo di iscrizione": p.assegnaValore(c, termine); break;
                case "Luogo": p.assegnaValore(c, "Centro Sportivo Brescia"); break;
                case "Data": p.assegnaValore(c, dataInizio); break;
                case "Ora": p.assegnaValore(c, LocalTime.of(10, 0)); break;
                case "Quota individuale": p.assegnaValore(c, quota); break;
                case "Data conclusiva": p.assegnaValore(c, dataFine); break;
                case "Certificato medico": if (cert != null) p.assegnaValore(c, cert); break;
                default: break;
            }
        }
        return p;
    }

    @Test
    @DisplayName("UC1/UC2/UC3/UC18 - Credenziali univoche globali e immutabilità Campi Base")
    void testAutenticazioneEImmutabilitaCampiBase() {
        assertNull(controller.registraFruitore("MARCO_CFG", "pwd"));
        assertNull(controller.registraFruitore("config", "pwd"));

        Fruitore f = controller.registraFruitore("luca_fru", "pass");
        assertNotNull(f);
        assertEquals(f, controller.login("luca_fru", "pass"));
        assertNull(controller.login("luca_fru", "errata"));

        assertEquals(8, controller.getCampiBase().size());
        assertFalse(controller.inizializzaCampiBasePredefiniti());
        assertThrows(UnsupportedOperationException.class, () -> controller.getCampiBase().get(0).setObbligatorio(false));
    }

    @Test
    @DisplayName("UC14 (BVA) - Confini di validità su date, partecipanti e quota")
    void testValidazionePropostaValoriLimite() {
        // Confine valido esatto: termine = oggi+1, data = termine+2, dataFine = data, partecipanti = 1, quota = 0.0
        Proposta valida = creaPropostaBase("Torneo Valido", 1, oggi.plusDays(1), oggi.plusDays(3), oggi.plusDays(3), 0.0, true);
        assertTrue(controller.validaERegistraPropostaInSessione(valida, oggi).isEmpty());
        assertEquals(StatoProposta.VALIDA, valida.getStato());

        // Confine invalido: termine == oggi (non strettamente futuro)
        Proposta termineOggi = creaPropostaBase("Termine Oggi", 5, oggi, oggi.plusDays(2), oggi.plusDays(2), 0.0, true);
        assertFalse(controller.validaERegistraPropostaInSessione(termineOggi, oggi).isEmpty());
        assertEquals(StatoProposta.INCOMPLETA, termineOggi.getStato());

        // Confine invalido: scarto Data - Termine == 1 giorno (< 2)
        Proposta scarto1 = creaPropostaBase("Scarto 1", 5, oggi.plusDays(1), oggi.plusDays(2), oggi.plusDays(2), 10.0, true);
        assertFalse(controller.validaERegistraPropostaInSessione(scarto1, oggi).isEmpty());

        // Confine invalido: partecipanti = 0, quota = -0.01, dataFine < dataInizio, campo specifico obbligatorio mancante
        Proposta multiErrore = creaPropostaBase("Invalida", 0, oggi.plusDays(2), oggi.plusDays(5), oggi.plusDays(4), -0.01, null);
        List<String> errori = controller.validaERegistraPropostaInSessione(multiErrore, oggi);
        assertTrue(errori.size() >= 4);
        assertEquals(StatoProposta.INCOMPLETA, multiErrore.getStato());
    }

    @Test
    @DisplayName("UC15 + Nota 8 - Pubblicazione in bacheca e rifiuto a mezzanotte superata")
    void testPubblicazioneENota8() {
        Proposta p = creaPropostaBase("Partita Volley", 2, oggi.plusDays(1), oggi.plusDays(3), oggi.plusDays(3), 5.0, true);
        assertTrue(controller.validaERegistraPropostaInSessione(p, oggi).isEmpty());

        // Nota 8: se la pubblicazione avviene nel giorno del termine, deve fallire e tornare INCOMPLETA
        assertFalse(controller.pubblicaPropostaInBacheca(p, oggi.plusDays(1)));
        assertEquals(StatoProposta.INCOMPLETA, p.getStato());
        assertTrue(controller.getProposteValideInSessione().isEmpty());

        // Nuova proposta pubblicata regolarmente oggi
        Proposta p2 = creaPropostaBase("Corsa al Parco", 2, oggi.plusDays(2), oggi.plusDays(5), oggi.plusDays(5), 0.0, true);
        assertTrue(controller.validaERegistraPropostaInSessione(p2, oggi).isEmpty());
        assertTrue(controller.pubblicaPropostaInBacheca(p2, oggi));
        assertEquals(StatoProposta.APERTA, p2.getStato());
        assertEquals(1, controller.getBacheca().getNumeroProposteAperte());
        assertEquals(1, controller.getArchivioProposte().getNumeroProposte());
    }

    @Test
    @DisplayName("UC19/UC24/UC22/UC21/UC23 - Iscrizione, disdetta, re-iscrizione, scadenza CONFERMATA/CONCLUSA e notifiche")
    void testCicloCompletoFruitoreEScadenze() {
        Fruitore f1 = controller.registraFruitore("luca", "p1");
        Fruitore f2 = controller.registraFruitore("sara", "p2");

        Proposta p = creaPropostaBase("Tennis Doppio", 2, oggi.plusDays(2), oggi.plusDays(5), oggi.plusDays(5), 12.50, true);
        controller.validaERegistraPropostaInSessione(p, oggi);
        controller.pubblicaPropostaInBacheca(p, oggi);

        // Iscrizione, rifiuto doppia iscrizione, disdetta, re-iscrizione
        assertNull(controller.iscriviFruitoreAProposta(p, "luca", oggi));
        assertNotNull(controller.iscriviFruitoreAProposta(p, "luca", oggi));
        assertNull(controller.disdiciIscrizioneFruitore(p, "luca", oggi.plusDays(2))); // entro le 23:59 del termine
        assertFalse(p.isIscritto("luca"));
        assertNull(controller.iscriviFruitoreAProposta(p, "luca", oggi.plusDays(2)));
        assertNull(controller.iscriviFruitoreAProposta(p, "sara", oggi.plusDays(2)));
        assertTrue(p.isAlCompleto());

        // Scadenza mezzanotte del termine (oggi+3) -> CONFERMATA + Promemoria
        assertTrue(controller.aggiornaStatiEScadenze(oggi.plusDays(3)));
        assertEquals(StatoProposta.CONFERMATA, p.getStato());
        assertTrue(controller.getBacheca().isVuota());
        assertEquals(1, f1.getSpazioPersonale().getNumeroNotifiche());
        assertEquals(1, f2.getSpazioPersonale().getNumeroNotifiche());
        assertTrue(f1.getSpazioPersonale().getNotifiche().get(0).getTesto().contains("CONFERMATA"));

        // Cancellazione selettiva notifica (UC23)
        int idNotifica = f1.getSpazioPersonale().getNotifiche().get(0).getId();
        assertTrue(controller.rimuoviNotificaFruitore(f1, idNotifica));
        assertTrue(f1.getSpazioPersonale().isVuoto());

        // Giorno successivo a Data conclusiva (oggi+6) -> CONCLUSA
        assertTrue(controller.aggiornaStatiEScadenze(oggi.plusDays(6)));
        assertEquals(StatoProposta.CONCLUSA, p.getStato());
    }

    @Test
    @DisplayName("UC25 - Ritiro per forza maggiore (su APERTA e CONFERMATA) e blocco nel giorno di Data")
    void testRitiroForzaMaggiore() {
        Fruitore f1 = controller.registraFruitore("paolo", "p1");
        Proposta p = creaPropostaBase("Arrampicata", 2, oggi.plusDays(2), oggi.plusDays(5), oggi.plusDays(5), 20.0, true);
        controller.validaERegistraPropostaInSessione(p, oggi);
        controller.pubblicaPropostaInBacheca(p, oggi);
        controller.iscriviFruitoreAProposta(p, "paolo", oggi);

        // Nel giorno di svolgimento (oggi+5) non è ritirabile
        assertFalse(p.isRitirabile(oggi.plusDays(5)));

        // Il giorno prima del termine (oggi+1) è ritirabile -> RITIRATA, rimossa da Bacheca, notifica a paolo
        assertTrue(controller.ritiraProposta(p, oggi.plusDays(1), "Maltempo"));
        assertEquals(StatoProposta.RITIRATA, p.getStato());
        assertTrue(controller.getBacheca().isVuota());
        assertEquals(1, p.getNumeroAderenti()); // aderenti congelati
        assertEquals(1, f1.getSpazioPersonale().getNumeroNotifiche());
        assertTrue(f1.getSpazioPersonale().getNotifiche().get(0).getTesto().contains("RITIRATA"));
    }

    @Test
    @DisplayName("UC26 - Importazione batch da file con campi, categorie e proposte")
    void testImportazioneBatch(@TempDir Path tempDir) throws Exception {
        String contenuto = String.join("\n",
                "[CAMPO_COMUNE]",
                "nome: Sponsor",
                "descrizione: Partner",
                "obbligatorio: false",
                "tipo: STRINGA",
                "",
                "[CATEGORIA]",
                "nome: Ciclismo",
                "descrizione: Gite in bici",
                "",
                "[CAMPO_SPECIFICO]",
                "nome: Casco",
                "descrizione: Obbligo casco",
                "obbligatorio: true",
                "tipo: BOOLEANO",
                "",
                "[PROPOSTA]",
                "categoria: Ciclismo",
                "pubblica_subito: true",
                "Titolo: Giro Lago",
                "Numero di partecipanti: 10",
                "Termine ultimo di iscrizione: 10/06/2026",
                "Luogo: Iseo",
                "Data: 15/06/2026",
                "Ora: 09:00",
                "Quota individuale: 5.00",
                "Data conclusiva: 15/06/2026",
                "Casco: true",
                "Sponsor: BikeBS"
        );
        File f = tempDir.resolve("import_test.txt").toFile();
        Files.writeString(f.toPath(), contenuto, StandardCharsets.UTF_8);

        EsitoImportazione esito = controller.importaDaFileBatch(f, cfg, oggi);
        assertFalse(esito.haErrori());
        assertEquals(1, esito.getCampiComuniImportati());
        assertEquals(1, esito.getCategorieImportate());
        assertEquals(1, esito.getCampiSpecificiImportati());
        assertEquals(1, esito.getProposteValideCreate());
        assertEquals(1, esito.getPropostePubblicateInBacheca());
        assertEquals(1, controller.getBacheca().getNumeroProposteAperte());
    }
}
