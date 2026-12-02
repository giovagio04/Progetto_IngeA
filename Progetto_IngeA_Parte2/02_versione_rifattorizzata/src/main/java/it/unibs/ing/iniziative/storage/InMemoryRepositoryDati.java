package it.unibs.ing.iniziative.storage;

/**
 * Implementazione in memoria di {@link RepositoryDati}, ideale per test unitari
 * e di integrazione isolati dal filesystem.
 */
public class InMemoryRepositoryDati implements RepositoryDati {

    private DatiSistema snapshot;
    private int conteggioSalvataggi;

    public InMemoryRepositoryDati() {
        this(new DatiSistema());
    }

    public InMemoryRepositoryDati(DatiSistema datiIniziali) {
        assert datiIniziali != null : "Precondizione violata: datiIniziali non può essere nullo";
        this.snapshot = datiIniziali;
        this.conteggioSalvataggi = 0;
    }

    @Override
    public DatiSistema carica() {
        return snapshot;
    }

    @Override
    public void salva(DatiSistema dati) {
        assert dati != null && dati.checkInvariant() : "Precondizione violata: dati nulli o invariante violato";
        this.snapshot = dati;
        this.conteggioSalvataggi++;
    }

    public int getConteggioSalvataggi() {
        return conteggioSalvataggi;
    }
}
