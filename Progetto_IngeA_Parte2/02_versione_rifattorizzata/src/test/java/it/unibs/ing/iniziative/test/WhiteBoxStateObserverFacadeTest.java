package it.unibs.ing.iniziative.test;

import it.unibs.ing.iniziative.controller.SistemaIniziativeFacade;
import it.unibs.ing.iniziative.model.*;
import it.unibs.ing.iniziative.model.observer.EventoProposta;
import it.unibs.ing.iniziative.model.observer.OsservatoreProposta;
import it.unibs.ing.iniziative.model.stato.*;
import it.unibs.ing.iniziative.service.OrologioFisso;
import it.unibs.ing.iniziative.storage.DatiSistema;
import it.unibs.ing.iniziative.storage.FileRepositoryDati;
import it.unibs.ing.iniziative.storage.InMemoryRepositoryDati;
import it.unibs.ing.iniziative.storage.PersistenzaException;
import it.unibs.ing.iniziative.ui.view.FormattatoreDominio;
import org.junit.jupiter.api.*;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test White-Box (Branch Coverage) sui nuovi componenti architetturali introdotti nella Parte II:
 * - GoF State (tutti i 7 stati concreti e i rami di transizione ammessi/vietati);
 * - GoF Observer (notifica disaccoppiata, rimozione osservatore su disdetta, estendibilità OCP);
 * - GoF Facade + Singleton ({@link SistemaIniziativeFacade});
 * - Pattern Convert Exception e DIP ({@link FileRepositoryDati}, {@link PersistenzaException});
 * - Separazione Modello-Vista ({@link FormattatoreDominio}).
 */
class WhiteBoxStateObserverFacadeTest {

    private static final LocalDate OGGI = LocalDate.of(2026, 7, 1);

    private OrologioFisso orologio;
    private SistemaIniziativeFacade facade;
    private Configuratore cfg;
    private Categoria sport;

    @BeforeEach
    void setUp() throws PersistenzaException {
        SistemaIniziativeFacade.resetInstance();
        orologio = new OrologioFisso(OGGI);
        facade = SistemaIniziativeFacade.inizializza(new InMemoryRepositoryDati(), orologio);
        facade.struttura().inizializzaCampiBasePredefiniti();
        Configuratore def = (Configuratore) facade.autenticazione().login("config", "config");
        cfg = facade.autenticazione().registraNuovoConfiguratore(def, "elena_cfg", "pass");
        facade.struttura().creaCategoria("Sport", "Attività sportive");
        sport = facade.struttura().getCategoria("Sport");
    }

    @AfterEach
    void tearDown() {
        SistemaIniziativeFacade.resetInstance();
    }

    private Proposta propostaCompleta(String titolo, int max, LocalDate termine, LocalDate inizio, LocalDate fine) {
        Proposta p = new Proposta(sport, cfg);
        for (Campo c : facade.struttura().getTuttiICampiCategoria(sport)) {
            switch (c.getNome()) {
                case "Titolo": p.assegnaValore(c, titolo); break;
                case "Numero di partecipanti": p.assegnaValore(c, max); break;
                case "Termine ultimo di iscrizione": p.assegnaValore(c, termine); break;
                case "Luogo": p.assegnaValore(c, "Brescia"); break;
                case "Data": p.assegnaValore(c, inizio); break;
                case "Ora": p.assegnaValore(c, LocalTime.of(18, 0)); break;
                case "Quota individuale": p.assegnaValore(c, 5.0); break;
                case "Data conclusiva": p.assegnaValore(c, fine); break;
            }
        }
        return p;
    }

    @Test
    @DisplayName("WB-01 (GoF State): Copertura di tutti i 7 stati concreti e dei rami vietati")
    void testTuttiGliStatiGoF() {
        Proposta p = propostaCompleta("Corsa", 1, OGGI.plusDays(2), OGGI.plusDays(5), OGGI.plusDays(5));

        // 1. INCOMPLETA
        assertSame(StatoIncompleta.getInstance(), p.getStatoBehavior());
        assertFalse(p.pubblicaInBacheca(OGGI));
        assertFalse(p.conferma(OGGI));
        assertFalse(p.annulla(OGGI));
        assertFalse(p.concludi(OGGI));
        assertFalse(p.ritira(OGGI, "motivo"));
        assertNotNull(p.iscriviFruitore("luca", OGGI));
        assertNotNull(p.disdiciFruitore("luca", OGGI));

        // 2. VALIDA
        assertTrue(p.validaVincoli(OGGI, facade.struttura().getTuttiICampiCategoria(sport)).isEmpty());
        assertSame(StatoValida.getInstance(), p.getStatoBehavior());
        assertFalse(p.pubblicaInBacheca(OGGI.plusDays(2))); // termine non > dataPubb -> torna INCOMPLETA
        assertSame(StatoIncompleta.getInstance(), p.getStatoBehavior());

        assertTrue(p.validaVincoli(OGGI, facade.struttura().getTuttiICampiCategoria(sport)).isEmpty());
        assertTrue(p.pubblicaInBacheca(OGGI));

        // 3. APERTA
        assertSame(StatoAperta.getInstance(), p.getStatoBehavior());
        assertTrue(p.isRitirabile(OGGI.plusDays(4)));  // giorno prima -> true
        assertFalse(p.isRitirabile(OGGI.plusDays(5))); // giorno stesso -> false
        assertTrue(p.validaVincoli(OGGI, List.of()).isEmpty()); // già pubblicata: stato invariato
        assertSame(StatoAperta.getInstance(), p.getStatoBehavior());
        assertFalse(p.concludi(OGGI)); // non si può concludere da APERTA

        // 4. CONFERMATA
        assertNull(p.iscriviFruitore("luca", OGGI));
        assertTrue(p.conferma(OGGI.plusDays(3)));
        assertSame(StatoConfermata.getInstance(), p.getStatoBehavior());
        assertNotNull(p.iscriviFruitore("sara", OGGI));
        assertNotNull(p.disdiciFruitore("luca", OGGI));
        assertTrue(p.isRitirabile(OGGI.plusDays(4)));
        assertFalse(p.isRitirabile(OGGI.plusDays(5)));

        // 5. CONCLUSA (stato terminale)
        assertTrue(p.concludi(OGGI.plusDays(6)));
        assertSame(StatoConclusa.getInstance(), p.getStatoBehavior());
        assertFalse(p.isRitirabile(OGGI));
        assertFalse(p.ritira(OGGI, "tardi"));
        assertFalse(p.conferma(OGGI));

        // 6. ANNULLATA (stato terminale)
        Proposta p2 = propostaCompleta("Nuoto", 3, OGGI.plusDays(2), OGGI.plusDays(5), OGGI.plusDays(5));
        p2.validaVincoli(OGGI, facade.struttura().getTuttiICampiCategoria(sport));
        p2.pubblicaInBacheca(OGGI);
        assertTrue(p2.annulla(OGGI.plusDays(3)));
        assertSame(StatoAnnullata.getInstance(), p2.getStatoBehavior());
        assertFalse(p2.concludi(OGGI.plusDays(6)));

        // 7. RITIRATA (stato terminale)
        Proposta p3 = propostaCompleta("Bici", 3, OGGI.plusDays(2), OGGI.plusDays(5), OGGI.plusDays(5));
        p3.validaVincoli(OGGI, facade.struttura().getTuttiICampiCategoria(sport));
        p3.pubblicaInBacheca(OGGI);
        assertTrue(p3.ritira(OGGI.plusDays(4), "Pioggia"));
        assertSame(StatoRitirata.getInstance(), p3.getStatoBehavior());
        assertFalse(p3.annulla(OGGI.plusDays(5)));
    }

    @Test
    @DisplayName("WB-02 (GoF Observer + OCP): Notifica verso osservatori personalizzati e rimozione osservatore")
    void testObserverDisaccoppiato() {
        List<EventoProposta> eventiRicevuti = new ArrayList<>();
        OsservatoreProposta spyObserver = eventiRicevuti::add;

        Proposta p = propostaCompleta("Escursione", 2, OGGI.plusDays(2), OGGI.plusDays(5), OGGI.plusDays(5));
        p.validaVincoli(OGGI, facade.struttura().getTuttiICampiCategoria(sport));
        p.pubblicaInBacheca(OGGI);

        p.aggiungiOsservatore(spyObserver);
        p.aggiungiOsservatore(spyObserver); // idempotenza: nessun duplicato
        assertEquals(1, p.getOsservatori().size());

        p.ritira(OGGI.plusDays(1), "Allerta meteo");
        assertEquals(1, eventiRicevuti.size());
        assertEquals(StatoProposta.RITIRATA, eventiRicevuti.get(0).getNuovoStato());
        assertEquals("Allerta meteo", eventiRicevuti.get(0).getMotivazione());

        p.rimuoviOsservatore(spyObserver);
        assertTrue(p.getOsservatori().isEmpty());
    }

    @Test
    @DisplayName("WB-03 (GoF Singleton + Facade): Unicità istanza e delega salvaDati")
    void testFacadeSingleton() throws PersistenzaException {
        SistemaIniziativeFacade stessaIstanza = SistemaIniziativeFacade.getInstance();
        assertSame(facade, stessaIstanza);
        assertTrue(facade.checkInvariant());

        InMemoryRepositoryDati repo = new InMemoryRepositoryDati();
        SistemaIniziativeFacade nuova = SistemaIniziativeFacade.inizializza(repo, orologio);
        assertSame(nuova, SistemaIniziativeFacade.getInstance());
        nuova.salvaDati();
        assertEquals(1, repo.getConteggioSalvataggi());
    }

    @Test
    @DisplayName("WB-04 (Convert Exception + Serializzazione State): Round-trip FileRepositoryDati e file corrotto")
    void testFileRepositoryEPersistenzaException() throws Exception {
        Path tmpFile = Files.createTempFile("dati_test_refactored_", ".dat");
        Path fileCorrotto = Files.createTempFile("dati_corrotto_", ".dat");
        try {
            FileRepositoryDati repo = new FileRepositoryDati(tmpFile.toFile());
            Proposta p = propostaCompleta("Maratona", 2, OGGI.plusDays(2), OGGI.plusDays(5), OGGI.plusDays(5));
            facade.proposte().validaERegistraPropostaInSessione(p, OGGI);
            facade.proposte().pubblicaPropostaInBacheca(p, OGGI);
            repo.salva(facade.getDati());

            DatiSistema ricaricato = repo.carica();
            assertEquals(1, ricaricato.getBacheca().getProposteAperte().size());
            Proposta pRicaricata = ricaricato.getBacheca().getProposteAperte().get(0);
            // Verifica readResolve() sui Singleton di State dopo deserializzazione
            assertSame(StatoAperta.getInstance(), pRicaricata.getStatoBehavior());

            // File corrotto -> Convert Exception in PersistenzaException
            Files.writeString(fileCorrotto, "contenuto non serializzato");
            FileRepositoryDati repoCorrotto = new FileRepositoryDati(fileCorrotto.toFile());
            assertThrows(PersistenzaException.class, repoCorrotto::carica);
        } finally {
            Files.deleteIfExists(tmpFile);
            Files.deleteIfExists(fileCorrotto);
        }
    }

    @Test
    @DisplayName("WB-05 (Separazione Modello-Vista): FormattatoreDominio genera schede per configuratore e fruitore")
    void testFormattatoreDominio() {
        Proposta p = propostaCompleta("Torneo Tennis", 4, OGGI.plusDays(2), OGGI.plusDays(5), OGGI.plusDays(5));
        facade.proposte().validaERegistraPropostaInSessione(p, OGGI);
        facade.proposte().pubblicaPropostaInBacheca(p, OGGI);

        String schedaCfg = FormattatoreDominio.schedaPropostaPerConfiguratore(p);
        String schedaFru = FormattatoreDominio.schedaPropostaPerFruitore(p);

        assertTrue(schedaCfg.contains("TORNEO TENNIS"));
        assertTrue(schedaCfg.contains("Cronologia stati"));
        assertTrue(schedaFru.contains("Partecipanti iscritti: 0 / 4"));
    }
}
