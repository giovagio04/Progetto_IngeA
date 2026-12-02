package it.unibs.ing.iniziative.model.stato;

import it.unibs.ing.iniziative.model.Campo;
import it.unibs.ing.iniziative.model.Proposta;
import it.unibs.ing.iniziative.model.StatoProposta;

import java.time.LocalDate;
import java.util.List;

/**
 * Stato concreto VALIDA (GoF State + Singleton).
 * Consente la rivalidazione dopo modifiche in sessione e la pubblicazione in bacheca (VALIDA -> APERTA)
 * con rivalutazione del termine di iscrizione ai sensi della Nota 8.
 */
public final class StatoValida extends StatoPropostaBase {
    private static final long serialVersionUID = 1L;
    private static final StatoValida INSTANCE = new StatoValida();

    private StatoValida() {}

    public static StatoValida getInstance() {
        return INSTANCE;
    }

    private Object readResolve() {
        return INSTANCE;
    }

    @Override
    public StatoProposta getTipo() {
        return StatoProposta.VALIDA;
    }

    @Override
    public boolean isPubblicata() {
        return false;
    }

    @Override
    public boolean permetteModificaValori() {
        return true;
    }

    @Override
    public List<String> validaVincoli(Proposta ctx, LocalDate dataRiferimento, List<Campo> campiAttesi) {
        LocalDate rif = (dataRiferimento != null) ? dataRiferimento : LocalDate.now();
        List<String> errori = ctx.verificaVincoliInterni(rif, campiAttesi);
        if (errori.isEmpty()) {
            ctx.transizionaAValida(rif);
        } else {
            ctx.transizionaAIncompleta();
        }
        return errori;
    }

    @Override
    public boolean pubblicaInBacheca(Proposta ctx, LocalDate dataPubblicazione) {
        LocalDate dataEffettiva = (dataPubblicazione != null) ? dataPubblicazione : LocalDate.now();
        LocalDate termine = ctx.getTermineIscrizione();
        if (termine == null || !termine.isAfter(dataEffettiva)) {
            // Nota 8: termine ultimo di iscrizione non più successivo alla data di pubblicazione
            ctx.transizionaAIncompleta();
            return false;
        }
        ctx.transizionaAAperta(dataEffettiva);
        return true;
    }
}
