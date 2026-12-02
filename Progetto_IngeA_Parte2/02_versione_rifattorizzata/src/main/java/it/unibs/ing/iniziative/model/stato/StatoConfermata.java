package it.unibs.ing.iniziative.model.stato;

import it.unibs.ing.iniziative.model.Proposta;
import it.unibs.ing.iniziative.model.StatoProposta;

import java.time.LocalDate;

/**
 * Stato concreto CONFERMATA (GoF State + Singleton).
 * Consente il passaggio automatico a CONCLUSA dopo la data conclusiva e il ritiro
 * eccezionale fino al giorno precedente la data di svolgimento.
 */
public final class StatoConfermata extends StatoPropostaBase {
    private static final long serialVersionUID = 1L;
    private static final StatoConfermata INSTANCE = new StatoConfermata();

    private StatoConfermata() {}

    public static StatoConfermata getInstance() {
        return INSTANCE;
    }

    private Object readResolve() {
        return INSTANCE;
    }

    @Override
    public StatoProposta getTipo() {
        return StatoProposta.CONFERMATA;
    }

    @Override
    public boolean isRitirabile(Proposta ctx, LocalDate dataRiferimento) {
        LocalDate d = (dataRiferimento != null) ? dataRiferimento : LocalDate.now();
        LocalDate dataInizio = ctx.getDataInizio();
        return dataInizio != null && d.isBefore(dataInizio);
    }

    @Override
    public boolean concludi(Proposta ctx, LocalDate data) {
        LocalDate d = (data != null) ? data : LocalDate.now();
        ctx.transizionaAConclusa(d);
        return true;
    }

    @Override
    public boolean ritira(Proposta ctx, LocalDate data, String motivazione) {
        LocalDate d = (data != null) ? data : LocalDate.now();
        if (!isRitirabile(ctx, d)) {
            return false;
        }
        ctx.transizionaARitirata(d, motivazione);
        return true;
    }
}
