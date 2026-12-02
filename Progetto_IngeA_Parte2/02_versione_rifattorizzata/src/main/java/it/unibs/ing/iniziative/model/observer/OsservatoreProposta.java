package it.unibs.ing.iniziative.model.observer;

import java.io.Serializable;

/**
 * Interfaccia Observer del pattern GoF Observer.
 * Ogni osservatore interessato ai cambi di stato di una proposta (es. {@code Fruitore})
 * implementa questo contratto senza creare accoppiamento verso il gestore delle scadenze.
 */
public interface OsservatoreProposta extends Serializable {
    void aggiorna(EventoProposta evento);
}
