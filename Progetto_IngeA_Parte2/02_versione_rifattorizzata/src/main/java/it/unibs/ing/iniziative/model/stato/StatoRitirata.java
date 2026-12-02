package it.unibs.ing.iniziative.model.stato;

import it.unibs.ing.iniziative.model.StatoProposta;

/**
 * Stato concreto terminale RITIRATA (GoF State + Singleton).
 */
public final class StatoRitirata extends StatoPropostaBase {
    private static final long serialVersionUID = 1L;
    private static final StatoRitirata INSTANCE = new StatoRitirata();

    private StatoRitirata() {}

    public static StatoRitirata getInstance() {
        return INSTANCE;
    }

    private Object readResolve() {
        return INSTANCE;
    }

    @Override
    public StatoProposta getTipo() {
        return StatoProposta.RITIRATA;
    }
}
