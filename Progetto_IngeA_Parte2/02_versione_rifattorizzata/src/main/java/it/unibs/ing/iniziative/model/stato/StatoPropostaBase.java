package it.unibs.ing.iniziative.model.stato;

import it.unibs.ing.iniziative.model.Campo;
import it.unibs.ing.iniziative.model.Proposta;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Classe base astratta per gli stati di {@link Proposta}.
 * Fornisce le implementazioni di default di rifiuto per le operazioni non consentite
 * nello stato corrente, consentendo a ciascuno stato concreto di ridefinire
 * esclusivamente le transizioni e le azioni ammesse (LSP + alta coesione).
 */
public abstract class StatoPropostaBase implements StatoPropostaBehavior {
    private static final long serialVersionUID = 1L;

    @Override
    public boolean isPubblicata() {
        return true;
    }

    @Override
    public boolean permetteModificaValori() {
        return false;
    }

    @Override
    public List<String> validaVincoli(Proposta ctx, LocalDate dataRiferimento, List<Campo> campiAttesi) {
        return Collections.emptyList();
    }

    @Override
    public boolean pubblicaInBacheca(Proposta ctx, LocalDate dataPubblicazione) {
        return false;
    }

    @Override
    public String iscriviFruitore(Proposta ctx, String usernameFruitore, LocalDate dataCorrente) {
        return "La proposta non è aperta alle iscrizioni (stato attuale: " + getTipo().getDescrizione() + ").";
    }

    @Override
    public String disdiciFruitore(Proposta ctx, String usernameFruitore, LocalDate dataCorrente) {
        return "La disdetta è consentita solo per proposte nello stato APERTA (stato attuale: " + getTipo().getDescrizione() + ").";
    }

    @Override
    public boolean isRitirabile(Proposta ctx, LocalDate dataRiferimento) {
        return false;
    }

    @Override
    public boolean conferma(Proposta ctx, LocalDate data) {
        return false;
    }

    @Override
    public boolean annulla(Proposta ctx, LocalDate data) {
        return false;
    }

    @Override
    public boolean concludi(Proposta ctx, LocalDate data) {
        return false;
    }

    @Override
    public boolean ritira(Proposta ctx, LocalDate data, String motivazione) {
        return false;
    }
}
