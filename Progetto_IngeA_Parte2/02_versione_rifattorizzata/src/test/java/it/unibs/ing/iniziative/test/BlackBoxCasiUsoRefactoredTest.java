package it.unibs.ing.iniziative.test;

import it.unibs.ing.iniziative.batch.EsitoImportazione;
import it.unibs.ing.iniziative.controller.SistemaIniziativeFacade;
import it.unibs.ing.iniziative.model.*;
import it.unibs.ing.iniziative.service.OrologioFisso;
import it.unibs.ing.iniziative.storage.InMemoryRepositoryDati;
import it.unibs.ing.iniziative.storage.PersistenzaException;
import org.junit.jupiter.api.*;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test Black-Box di regressione sui Casi d'Uso (Versione Rifattorizzata - Parte II).
 *
 * Verifica tramite Equivalenza (EP) e Analisi ai Valori Limite (BVA) che tutti i casi d'uso
 * di V1-V5 conservino esattamente il comportamento funzionale dopo il refactoring verso
 * Facade/Singleton, Use-Case Controller coesi, GoF State, GoF Observer e DIP (OrologioFisso/InMemoryRepository).
 */
class BlackBoxCasiUsoRefactoredTest {

    private static final LocalDate OGGI = LocalDate.of(2026, 6, 10);

    private OrologioFisso orologio;
    private InMemoryRepositoryDati repository;
    private SistemaIniziativeFacade facade;
    private Configuratore cfg;
    private Categoria gite;

    @BeforeEach
    void setUp() throws PersistenzaException {
        SistemaIniziativeFacade.resetInstance();
        orologio = new OrologioFisso(OGGI);
        repository = new InMemoryRepositoryDati();
        facade = SistemaIniziativeFacade.inizializza(repository, orologio);

        facade.struttura().inizializzaCampiBasePredefiniti();
        Configuratore def = (Configuratore) facade.autenticazione().login("config", "config");
        cfg = facade.autenticazione().registraNuovoConfiguratore(def, "marco_cfg", "pass123");
        facade.struttura().creaCategoria("Gite", "Gite fuori porta");
        gite = facade.struttura().getCategoria("Gite");
    }

    @AfterEach
    void tearDown() {
        SistemaIniziativeFacade.resetInstance();
    }

    private Proposta creaPropostaBase(String titolo, int partecipanti, LocalDate termine, LocalDate inizio, LocalDate fine) {
        Proposta p = new Proposta(gite, cfg);
        for (Campo c : facade.struttura().getTuttiICampiCategoria(gite)) {
            switch (c.getNome()) {
                case "Titolo": p.assegnaValore(c, titolo); break;
                case "Numero di partecipanti": p.assegnaValore(c, partecipanti); break;
                case "Termine ultimo di iscrizione": p.assegnaValore(c, termine); break;
                case "Luogo": p.assegnaValore(c, "Brescia"); break;
                case "Data": p.assegnaValore(c, inizio); break;
                case "Ora": p.assegnaValore(c, LocalTime.of(9, 0)); break;
                case "Quota individuale": p.assegnaValore(c, 15.0); break;
                case "Data conclusiva": p.assegnaValore(c, fine); break;
            }
        }
        return p;
    }

    @Test
    @DisplayName("BB-01: Autenticazione, unicità username e struttura campi/categorie")
    void testAutenticazioneEStruttura() {
        assertNull(facade.autenticazione().login("marco_cfg", "errata"));
        assertNotNull(facade.autenticazione().login("marco_cfg", "pass123"));
        assertNotNull(facade.autenticazione().registraFruitore("luca_fru", "pwd"));
        assertNull(facade.autenticazione().registraFruitore("luca_fru", "altra"));

        assertFalse(facade.struttura().aggiungiCampoComune("Titolo", "duplicato", false, TipoCampo.STRINGA));
        assertFalse(facade.struttura().aggiungiCampoComune("Gite", "collisione categoria", false, TipoCampo.STRINGA));
        assertTrue(facade.struttura().aggiungiCampoComune("Note", "facoltativo", false, TipoCampo.STRINGA));
    }

    @Test
    @DisplayName("BB-02 (BVA): Vincoli temporali validazione proposta (scarto 1 vs 2 giorni)")
    void testBvaVincoliTemporali() {
        Proposta pScarto1 = creaPropostaBase("Scarto1", 2, OGGI.plusDays(3), OGGI.plusDays(4), OGGI.plusDays(4));
        assertFalse(facade.proposte().validaERegistraPropostaInSessione(pScarto1, OGGI).isEmpty());
        assertEquals(StatoProposta.INCOMPLETA, pScarto1.getStato());

        Proposta pScarto2 = creaPropostaBase("Scarto2", 2, OGGI.plusDays(3), OGGI.plusDays(5), OGGI.plusDays(5));
        assertTrue(facade.proposte().validaERegistraPropostaInSessione(pScarto2, OGGI).isEmpty());
        assertEquals(StatoProposta.VALIDA, pScarto2.getStato());
        assertTrue(facade.proposte().pubblicaPropostaInBacheca(pScarto2, OGGI));
        assertEquals(StatoProposta.APERTA, pScarto2.getStato());
    }

    @Test
    @DisplayName("BB-03: Iscrizione, capienza massima, conferma a scadenza e conclusione automatica")
    void testCicloConfermaEConclusione() {
        Fruitore luca = facade.autenticazione().registraFruitore("luca_fru", "p1");
        Fruitore sara = facade.autenticazione().registraFruitore("sara_fru", "p2");
        facade.autenticazione().registraFruitore("paolo_fru", "p3");

        Proposta p = creaPropostaBase("Gita Garda", 2, OGGI.plusDays(2), OGGI.plusDays(4), OGGI.plusDays(5));
        assertTrue(facade.proposte().validaERegistraPropostaInSessione(p, OGGI).isEmpty());
        assertTrue(facade.proposte().pubblicaPropostaInBacheca(p, OGGI));

        assertNull(facade.fruitore().iscriviFruitoreAProposta(p, "luca_fru", OGGI));
        assertNotNull(facade.fruitore().iscriviFruitoreAProposta(p, "luca_fru", OGGI)); // duplicata
        assertNull(facade.fruitore().iscriviFruitoreAProposta(p, "sara_fru", OGGI));
        assertNotNull(facade.fruitore().iscriviFruitoreAProposta(p, "paolo_fru", OGGI)); // al completo

        orologio.impostaData(OGGI.plusDays(3));
        assertTrue(facade.proposte().aggiornaStatiEScadenze());
        assertEquals(StatoProposta.CONFERMATA, p.getStato());
        assertEquals(1, luca.getSpazioPersonale().getNumeroNotifiche());
        assertEquals(1, sara.getSpazioPersonale().getNumeroNotifiche());

        orologio.impostaData(OGGI.plusDays(6));
        assertTrue(facade.proposte().aggiornaStatiEScadenze());
        assertEquals(StatoProposta.CONCLUSA, p.getStato());
    }

    @Test
    @DisplayName("BB-04: Scadenza con posti scoperti -> ANNULLATA con notifica automatica Observer")
    void testAnnullamentoAScadenza() {
        Fruitore luca = facade.autenticazione().registraFruitore("luca_fru", "p1");
        Proposta p = creaPropostaBase("Torneo", 3, OGGI.plusDays(2), OGGI.plusDays(4), OGGI.plusDays(4));
        facade.proposte().validaERegistraPropostaInSessione(p, OGGI);
        facade.proposte().pubblicaPropostaInBacheca(p, OGGI);
        assertNull(facade.fruitore().iscriviFruitoreAProposta(p, "luca_fru", OGGI));

        orologio.impostaData(OGGI.plusDays(3));
        assertTrue(facade.proposte().aggiornaStatiEScadenze());
        assertEquals(StatoProposta.ANNULLATA, p.getStato());
        assertEquals(1, luca.getSpazioPersonale().getNumeroNotifiche());
        assertTrue(luca.getSpazioPersonale().getNotifiche().get(0).getTesto().contains("ANNULLATA"));
    }

    @Test
    @DisplayName("BB-05: Disdetta entro il termine e ritiro per forza maggiore entro il giorno precedente")
    void testDisdettaERitiro() {
        Fruitore luca = facade.autenticazione().registraFruitore("luca_fru", "p1");
        Fruitore sara = facade.autenticazione().registraFruitore("sara_fru", "p2");

        Proposta p = creaPropostaBase("Specola", 4, OGGI.plusDays(2), OGGI.plusDays(5), OGGI.plusDays(5));
        facade.proposte().validaERegistraPropostaInSessione(p, OGGI);
        facade.proposte().pubblicaPropostaInBacheca(p, OGGI);

        assertNull(facade.fruitore().iscriviFruitoreAProposta(p, "luca_fru", OGGI));
        assertNull(facade.fruitore().iscriviFruitoreAProposta(p, "sara_fru", OGGI));
        assertNull(facade.fruitore().disdiciIscrizioneFruitore(p, "luca_fru", OGGI.plusDays(1)));
        assertFalse(p.isIscritto("luca_fru"));

        assertTrue(facade.proposte().ritiraProposta(p, OGGI.plusDays(2), "Maltempo"));
        assertEquals(StatoProposta.RITIRATA, p.getStato());
        assertEquals(0, luca.getSpazioPersonale().getNumeroNotifiche());
        assertEquals(1, sara.getSpazioPersonale().getNumeroNotifiche());
    }

    @Test
    @DisplayName("BB-06: Importazione batch da file strutturato (categorie, campi, proposte)")
    void testImportazioneBatch() throws Exception {
        String contenuto = String.join("\n",
                "[CAMPO_COMUNE]",
                "nome: Difficolta",
                "descrizione: Livello impegno",
                "obbligatorio: false",
                "tipo: STRINGA",
                "",
                "[CATEGORIA]",
                "nome: Cultura",
                "descrizione: Eventi culturali",
                "[CAMPO_SPECIFICO]",
                "nome: Guida",
                "obbligatorio: true",
                "tipo: BOOLEANO",
                "",
                "[PROPOSTA]",
                "categoria: Cultura",
                "Titolo: Visita Museo",
                "Numero di partecipanti: 5",
                "Termine ultimo di iscrizione: 15/06/2026",
                "Luogo: Santa Giulia",
                "Data: 18/06/2026",
                "Ora: 10:30",
                "Quota individuale: 10.0",
                "Data conclusiva: 18/06/2026",
                "Guida: si",
                "pubblica_subito: true"
        );
        Path tmp = Files.createTempFile("batch_refactored_", ".txt");
        try {
            Files.writeString(tmp, contenuto, StandardCharsets.UTF_8);
            EsitoImportazione esito = facade.batch().importaDaFileBatch(new File(tmp.toUri()), cfg, OGGI);
            assertFalse(esito.haErrori());
            assertEquals(1, esito.getCampiComuniImportati());
            assertEquals(1, esito.getCategorieImportate());
            assertEquals(1, esito.getCampiSpecificiImportati());
            assertEquals(1, esito.getPropostePubblicateInBacheca());
            assertEquals(1, facade.proposte().getBacheca().getProposteAperte().size());
        } finally {
            Files.deleteIfExists(tmp);
        }
    }
}
