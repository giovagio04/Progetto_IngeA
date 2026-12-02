package it.unibs.ing.iniziative.storage;

/**
 * Interfaccia di persistenza per l'aggregato {@link DatiSistema} (SOLID - DIP & OCP, GRASP - Protected Variations).
 * Permette di sostituire la serializzazione su file con implementazioni in memoria (per i test)
 * o su database senza modificare controller né modello.
 */
public interface RepositoryDati {
    DatiSistema carica() throws PersistenzaException;
    void salva(DatiSistema dati) throws PersistenzaException;
}
