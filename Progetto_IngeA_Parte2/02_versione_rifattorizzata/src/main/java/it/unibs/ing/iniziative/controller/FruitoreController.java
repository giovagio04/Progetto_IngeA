package it.unibs.ing.iniziative.controller;

import it.unibs.ing.iniziative.model.Fruitore;
import it.unibs.ing.iniziative.model.Proposta;
import it.unibs.ing.iniziative.service.OrologioSistema;
import it.unibs.ing.iniziative.storage.DatiSistema;

import java.time.LocalDate;
import java.util.List;

/**
 * Use-Case Controller dedicato alle operazioni del Fruitore:
 * iscrizione, disdetta, consultazione delle proprie adesioni e gestione notifiche
 * (GRASP - Controller & High Cohesion, SOLID - SRP).
 *
 * Integra il pattern GoF Observer registrando/rimuovendo automaticamente il {@link Fruitore}
 * come osservatore della {@link Proposta} all'atto dell'iscrizione e della disdetta.
 */
public class FruitoreController {

    private final DatiSistema dati;
    private final OrologioSistema orologio;

    public FruitoreController(DatiSistema dati, OrologioSistema orologio) {
        assert dati != null : "Precondizione violata: dati non può essere nullo";
        assert orologio != null : "Precondizione violata: orologio non può essere nullo";
        this.dati = dati;
        this.orologio = orologio;
    }

    /**
     * Iscrive un fruitore a una proposta aperta e lo registra come {@code OsservatoreProposta}.
     * @return null in caso di successo, messaggio di errore altrimenti
     */
    public String iscriviFruitoreAProposta(Proposta proposta, String usernameFruitore, LocalDate dataCorrente) {
        if (proposta == null) return "Proposta non valida.";
        LocalDate data = (dataCorrente != null) ? dataCorrente : orologio.dataCorrente();
        String errore = proposta.iscriviFruitore(usernameFruitore, data);
        if (errore == null) {
            Fruitore f = dati.getGestoreUtenti().getFruitore(usernameFruitore);
            if (f != null) {
                proposta.aggiungiOsservatore(f);
            }
        }
        return errore;
    }

    /**
     * Disdice l'iscrizione di un fruitore da una proposta aperta e lo rimuove dagli osservatori.
     * @return null in caso di successo, messaggio di errore altrimenti
     */
    public String disdiciIscrizioneFruitore(Proposta proposta, String usernameFruitore, LocalDate dataCorrente) {
        if (proposta == null) return "Proposta non valida.";
        LocalDate data = (dataCorrente != null) ? dataCorrente : orologio.dataCorrente();
        String errore = proposta.disdiciFruitore(usernameFruitore, data);
        if (errore == null) {
            Fruitore f = dati.getGestoreUtenti().getFruitore(usernameFruitore);
            if (f != null) {
                proposta.rimuoviOsservatore(f);
            }
        }
        return errore;
    }

    public List<Proposta> getPropostePerFruitore(String usernameFruitore) {
        return dati.getArchivioProposte().getPropostePerFruitore(usernameFruitore);
    }

    public boolean rimuoviNotificaFruitore(Fruitore fruitore, int idNotifica) {
        if (fruitore == null) return false;
        return fruitore.getSpazioPersonale().rimuoviNotifica(idNotifica);
    }
}
