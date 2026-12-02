package it.unibs.ing.iniziative.model.stato;

import it.unibs.ing.iniziative.model.Campo;
import it.unibs.ing.iniziative.model.Proposta;
import it.unibs.ing.iniziative.model.StatoProposta;

import java.time.LocalDate;
import java.util.List;

/**
 * Stato concreto INCOMPLETA (GoF State + Singleton).
 * Permette la compilazione dei campi e la validazione dei vincoli verso lo stato VALIDA.
 */
public final class StatoIncompleta extends StatoPropostaBase {
    private static final long serialVersionUID = 1L;
    private static final StatoIncompleta INSTANCE = new StatoIncompleta();

    private StatoIncompleta() {}

    public static StatoIncompleta getInstance() {
        return INSTANCE;
    }

    private Object readResolve() {
        return INSTANCE;
    }

    @Override
    public StatoProposta getTipo() {
        return StatoProposta.INCOMPLETA;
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
}
