package it.unibs.ing.iniziative.model.stato;

import it.unibs.ing.iniziative.model.StatoProposta;

/**
 * Stato concreto terminale ANNULLATA (GoF State + Singleton).
 */
public final class StatoAnnullata extends StatoPropostaBase {
    private static final long serialVersionUID = 1L;
    private static final StatoAnnullata INSTANCE = new StatoAnnullata();

    private StatoAnnullata() {}

    public static StatoAnnullata getInstance() {
        return INSTANCE;
    }

    private Object readResolve() {
        return INSTANCE;
    }

    @Override
    public StatoProposta getTipo() {
        return StatoProposta.ANNULLATA;
    }
}
