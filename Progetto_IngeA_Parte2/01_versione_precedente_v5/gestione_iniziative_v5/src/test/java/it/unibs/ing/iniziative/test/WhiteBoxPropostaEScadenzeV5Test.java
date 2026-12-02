package it.unibs.ing.iniziative.test;

import it.unibs.ing.iniziative.controller.ConfigurazioneController;
import it.unibs.ing.iniziative.model.*;
import it.unibs.ing.iniziative.storage.DatiSistema;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Suite di test WHITE-BOX (Statement & Branch Coverage) sui metodi critici
 * oggetto di rifattorizzazione nella Seconda Parte:
 * - Proposta.iscriviFruitore / disdiciFruitore (tutti i branch di guardia e stato)
 * - DatiSistema.aggiornaStatiEScadenze (branch CONFERMATA, ANNULLATA, CONCLUSA, nessuna modifica)
 * - DatiSistema.ritiraProposta (branch null, scaduta prima del ritiro, APERTA, CONFERMATA)
 */
@DisplayName("White-Box Test Suite - Copertura Branch Metodi Target Refactoring (V5)")
class WhiteBoxPropostaEScadenzeV5Test {

    private DatiSistema dati;
    private ConfigurazioneController controller;
    private Configuratore cfg;
    private Categoria cat;
    private LocalDate oggi;

    @BeforeEach
    void setUp() {
        dati = new DatiSistema();
        controller = new ConfigurazioneController(dati);
        oggi = LocalDate.of(2026, 7, 1);
        Configuratore def = (Configuratore) controller.login("config", "config");
        cfg = controller.registraNuovoConfiguratore(def, "admin", "pwd");
        controller.inizializzaCampiBasePredefiniti();
        controller.creaCategoria("Arte", "Mostre");
        cat = controller.getCategoria("Arte");
    }

    private Proposta creaPropostaValida(int maxPartecipanti, LocalDate termine, LocalDate inizio, LocalDate fine) {
        Proposta p = new Proposta(cat, cfg);
        for (Campo c : controller.getTuttiICampiCategoria(cat)) {
            switch (c.getNome()) {
                case "Titolo": p.assegnaValore(c, "Mostra"); break;
                case "Numero di partecipanti": p.assegnaValore(c, maxPartecipanti); break;
                case "Termine ultimo di iscrizione": p.assegnaValore(c, termine); break;
                case "Luogo": p.assegnaValore(c, "Museo"); break;
                case "Data": p.assegnaValore(c, inizio); break;
                case "Ora": p.assegnaValore(c, LocalTime.of(15, 0)); break;
                case "Quota individuale": p.assegnaValore(c, 10.0); break;
                case "Data conclusiva": p.assegnaValore(c, fine); break;
                default: break;
            }
        }
        assertTrue(controller.validaERegistraPropostaInSessione(p, oggi).isEmpty());
        return p;
    }

    @Test
    @DisplayName("White-Box Proposta.iscriviFruitore & disdiciFruitore - tutti i branch")
    void testBranchesIscriviEDisdici() {
        Proposta p = creaPropostaValida(1, oggi.plusDays(2), oggi.plusDays(5), oggi.plusDays(5));

        // Branch 1: username null / vuoto
        assertNotNull(p.iscriviFruitore(null, oggi));
        assertNotNull(p.iscriviFruitore("   ", oggi));
        assertNotNull(p.disdiciFruitore(null, oggi));

        // Branch 2: stato != APERTA (qui è VALIDA)
        assertNotNull(p.iscriviFruitore("u1", oggi));
        assertNotNull(p.disdiciFruitore("u1", oggi));

        assertTrue(controller.pubblicaPropostaInBacheca(p, oggi));

        // Branch 3: dataCorrente > termineIscrizione
        assertNotNull(p.iscriviFruitore("u1", oggi.plusDays(3)));
        assertNotNull(p.disdiciFruitore("u1", oggi.plusDays(3)));

        // Branch 4: disdetta di utente non iscritto
        assertNotNull(p.disdiciFruitore("u1", oggi));

        // Branch 5: iscrizione valida + doppia iscrizione + al completo
        assertNull(p.iscriviFruitore("u1", oggi));
        assertNotNull(p.iscriviFruitore("u1", oggi));
        assertNotNull(p.iscriviFruitore("u2", oggi));

        // Branch 6: disdetta valida
        assertNull(p.disdiciFruitore("u1", oggi));
        assertEquals(0, p.getNumeroAderenti());
    }

    @Test
    @DisplayName("White-Box DatiSistema.aggiornaStatiEScadenze - branch ANNULLATA e nessuna modifica")
    void testBranchesScadenzeAnnullataENoOp() {
        Fruitore f1 = controller.registraFruitore("sara", "pwd");
        Proposta p = creaPropostaValida(3, oggi.plusDays(1), oggi.plusDays(4), oggi.plusDays(4));
        controller.pubblicaPropostaInBacheca(p, oggi);
        p.iscriviFruitore("sara", oggi);

        // Branch no-op: prima della scadenza restituisce false
        assertFalse(dati.aggiornaStatiEScadenze(oggi.plusDays(1)));
        assertEquals(StatoProposta.APERTA, p.getStato());

        // Branch ANNULLATA: 1/3 iscritti alla scadenza -> ANNULLATA + notifica cancellazione
        assertTrue(dati.aggiornaStatiEScadenze(oggi.plusDays(2)));
        assertEquals(StatoProposta.ANNULLATA, p.getStato());
        assertEquals(1, f1.getSpazioPersonale().getNumeroNotifiche());
        assertTrue(f1.getSpazioPersonale().getNotifiche().get(0).getTesto().contains("ANNULLATA"));
    }

    @Test
    @DisplayName("White-Box DatiSistema.ritiraProposta - branch proposta scaduta, CONFERMATA e null")
    void testBranchesRitiraProposta() {
        assertFalse(dati.ritiraProposta(null, oggi, ""));

        Fruitore f1 = controller.registraFruitore("luca", "pwd");
        Proposta p = creaPropostaValida(1, oggi.plusDays(1), oggi.plusDays(4), oggi.plusDays(4));
        controller.pubblicaPropostaInBacheca(p, oggi);
        p.iscriviFruitore("luca", oggi);

        // Chiamando ritiraProposta al giorno oggi+2 (dopo il termine, prima di Data):
        // prima aggiornaScadenze -> CONFERMATA (1 notifica promemoria), poi ritira -> RITIRATA (2a notifica)
        assertTrue(dati.ritiraProposta(p, oggi.plusDays(2), "Chiusura museo"));
        assertEquals(StatoProposta.RITIRATA, p.getStato());
        assertEquals(2, f1.getSpazioPersonale().getNumeroNotifiche());
    }
}
