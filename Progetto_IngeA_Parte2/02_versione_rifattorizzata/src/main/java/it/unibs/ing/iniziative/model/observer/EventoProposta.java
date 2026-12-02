package it.unibs.ing.iniziative.model.observer;

import it.unibs.ing.iniziative.model.Proposta;
import it.unibs.ing.iniziative.model.StatoProposta;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Oggetto evento immutabile (DTO) emesso da una {@link Proposta} (ConcreteSubject)
 * verso i propri {@link OsservatoreProposta} ad ogni transizione di stato rilevante
 * (CONFERMATA, ANNULLATA, RITIRATA).
 *
 * Applica il pattern GoF Observer (cfr. Nota 9 della specifica) disaccoppiando
 * la gestione delle proposte dalla gestione dei fruitori e degli spazi personali.
 */
public final class EventoProposta implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Proposta proposta;
    private final StatoProposta nuovoStato;
    private final LocalDate dataEvento;
    private final String motivazione;

    public EventoProposta(Proposta proposta, StatoProposta nuovoStato, LocalDate dataEvento, String motivazione) {
        assert proposta != null : "Precondizione violata: proposta nulla";
        assert nuovoStato != null : "Precondizione violata: nuovoStato nullo";
        assert dataEvento != null : "Precondizione violata: dataEvento nulla";
        this.proposta = proposta;
        this.nuovoStato = nuovoStato;
        this.dataEvento = dataEvento;
        this.motivazione = (motivazione != null) ? motivazione.trim() : "";
    }

    public Proposta getProposta() {
        return proposta;
    }

    public StatoProposta getNuovoStato() {
        return nuovoStato;
    }

    public LocalDate getDataEvento() {
        return dataEvento;
    }

    public String getMotivazione() {
        return motivazione;
    }
}
