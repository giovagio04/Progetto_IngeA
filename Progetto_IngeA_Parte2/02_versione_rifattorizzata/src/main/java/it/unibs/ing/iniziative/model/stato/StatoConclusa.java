package it.unibs.ing.iniziative.model.stato;

import it.unibs.ing.iniziative.model.StatoProposta;

/**
 * Stato concreto terminale CONCLUSA (GoF State + Singleton).
 */
public final class StatoConclusa extends StatoPropostaBase {
    private static final long serialVersionUID = 1L;
    private static final StatoConclusa INSTANCE = new StatoConclusa();

    private StatoConclusa() {}

    public static StatoConclusa getInstance() {
        return INSTANCE;
    }

    private Object readResolve() {
        return INSTANCE;
    }

    @Override
    public StatoProposta getTipo() {
        return StatoProposta.CONCLUSA;
    }
}
