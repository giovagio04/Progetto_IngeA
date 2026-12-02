package it.unibs.ing.iniziative.service;

import it.unibs.ing.iniziative.model.Proposta;
import it.unibs.ing.iniziative.model.StatoProposta;
import it.unibs.ing.iniziative.storage.DatiSistema;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Servizio applicativo estratto da {@link DatiSistema} (Refactoring: Extract Class, SOLID - SRP).
 * Gestisce le transizioni temporali automatiche (scadenza iscrizioni e conclusione iniziative)
 * e il ritiro di una proposta da parte di un configuratore.
 *
 * Grazie ai pattern GoF State e GoF Observer applicati su {@link Proposta}:
 * - la validità delle transizioni è incapsulata negli stati concreti;
 * - l'invio delle notifiche agli aderenti avviene automaticamente tramite gli osservatori
 *   registrati, eliminando qualsiasi accoppiamento diretto verso GestoreUtenti o SpazioPersonale.
 */
public class GestoreScadenze {

    /**
     * Aggiorna gli stati delle proposte allo scadere delle date:
     * 1. Proposte APERTE con dataOggi > termineIscrizione -> CONFERMATA (se al completo) o ANNULLATA;
     * 2. Proposte CONFERMATE con dataOggi > dataConclusiva -> CONCLUSA.
     */
    public boolean aggiornaStatiEScadenze(DatiSistema dati, LocalDate dataOggi) {
        assert dati != null && dati.checkInvariant() : "Precondizione violata: dati nulli o invariante violato";
        LocalDate riferimento = (dataOggi != null) ? dataOggi : LocalDate.now();
        boolean modificato = false;

        List<Proposta> aperte = new ArrayList<>(dati.getBacheca().getProposteAperte());
        for (Proposta p : aperte) {
            LocalDate termine = p.getTermineIscrizione();
            if (termine != null && riferimento.isAfter(termine)) {
                LocalDate dataScadenza = termine.plusDays(1);
                dati.getArchivioProposte().registraProposta(p);
                dati.getBacheca().rimuoviProposta(p);

                Integer target = p.getNumeroPartecipanti();
                if (target != null && p.getNumeroAderenti() == target) {
                    if (p.conferma(dataScadenza)) {
                        modificato = true;
                    }
                } else {
                    if (p.annulla(dataScadenza)) {
                        modificato = true;
                    }
                }
            }
        }

        for (Proposta p : dati.getArchivioProposte().getPropostePerStato(StatoProposta.CONFERMATA)) {
            LocalDate conclusiva = p.getDataConclusiva();
            if (conclusiva != null && riferimento.isAfter(conclusiva)) {
                if (p.concludi(conclusiva.plusDays(1))) {
                    modificato = true;
                }
            }
        }

        assert dati.checkInvariant() : "Invariante violato dopo aggiornaStatiEScadenze";
        return modificato;
    }

    /**
     * Ritira una proposta APERTA o CONFERMATA entro la mezzanotte del giorno precedente 'Data'.
     * Le notifiche agli aderenti vengono recapitate automaticamente via GoF Observer.
     */
    public boolean ritiraProposta(DatiSistema dati, Proposta proposta, LocalDate dataRitiro, String motivazione) {
        assert dati != null && dati.checkInvariant() : "Precondizione violata: dati nulli o invariante violato";
        if (proposta == null) return false;
        LocalDate riferimento = (dataRitiro != null) ? dataRitiro : LocalDate.now();

        aggiornaStatiEScadenze(dati, riferimento);
        if (!proposta.isRitirabile(riferimento)) {
            return false;
        }

        dati.getArchivioProposte().registraProposta(proposta);
        if (proposta.getStato() == StatoProposta.APERTA) {
            dati.getBacheca().rimuoviProposta(proposta);
        }

        boolean ok = proposta.ritira(riferimento, motivazione);
        assert dati.checkInvariant() : "Invariante violato dopo ritiraProposta";
        return ok;
    }
}
