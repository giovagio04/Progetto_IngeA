package it.unibs.ing.iniziative.storage;

/**
 * Eccezione applicativa di dominio per gli errori di persistenza (Pattern: Convert Exception).
 * Isola i livelli superiori (controller e UI) dalle eccezioni a basso livello di I/O o serializzazione.
 */
public class PersistenzaException extends Exception {
    private static final long serialVersionUID = 1L;

    public PersistenzaException(String message) {
        super(message);
    }

    public PersistenzaException(String message, Throwable cause) {
        super(message, cause);
    }
}
