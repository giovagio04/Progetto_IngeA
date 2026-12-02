package it.unibs.ing.iniziative.model.observer;

/**
 * Interfaccia Subject del pattern GoF Observer.
 * Espone le operazioni standard di registrazione, rimozione e notifica degli osservatori.
 */
public interface OsservabileProposta {
    void aggiungiOsservatore(OsservatoreProposta osservatore);
    void rimuoviOsservatore(OsservatoreProposta osservatore);
    void notificaOsservatori(EventoProposta evento);
}
