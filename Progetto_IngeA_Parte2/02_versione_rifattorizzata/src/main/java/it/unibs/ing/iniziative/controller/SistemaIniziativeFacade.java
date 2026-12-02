package it.unibs.ing.iniziative.controller;

import it.unibs.ing.iniziative.service.GestoreScadenze;
import it.unibs.ing.iniziative.service.OrologioReale;
import it.unibs.ing.iniziative.service.OrologioSistema;
import it.unibs.ing.iniziative.storage.DatiSistema;
import it.unibs.ing.iniziative.storage.FileRepositoryDati;
import it.unibs.ing.iniziative.storage.PersistenzaException;
import it.unibs.ing.iniziative.storage.RepositoryDati;

/**
 * Facciata unificata del sottosistema applicativo (Pattern GoF Facade + GoF Singleton).
 *
 * Centralizza il ciclo di vita dell'istanza condivisa del sistema (DatiSistema, RepositoryDati,
 * OrologioSistema, GestoreScadenze) ed espone i 5 Use-Case Controller coesi alla UI:
 * - {@link AutenticazioneController}
 * - {@link StrutturaController}
 * - {@link ProposteController}
 * - {@link FruitoreController}
 * - {@link BatchController}
 *
 * Supporta Dependency Injection tramite {@link #inizializza(RepositoryDati, OrologioSistema)}
 * per garantire la completa testabilità in isolamento con JUnit.
 */
public final class SistemaIniziativeFacade {

    private static SistemaIniziativeFacade istanza;

    private final RepositoryDati repository;
    private final OrologioSistema orologio;
    private final DatiSistema dati;
    private final GestoreScadenze gestoreScadenze;

    private final AutenticazioneController autenticazioneController;
    private final StrutturaController strutturaController;
    private final ProposteController proposteController;
    private final FruitoreController fruitoreController;
    private final BatchController batchController;

    private SistemaIniziativeFacade(RepositoryDati repository, OrologioSistema orologio) throws PersistenzaException {
        assert repository != null : "Precondizione violata: repository non può essere nullo";
        assert orologio != null : "Precondizione violata: orologio non può essere nullo";
        this.repository = repository;
        this.orologio = orologio;
        this.dati = repository.carica();
        this.gestoreScadenze = new GestoreScadenze();

        this.autenticazioneController = new AutenticazioneController(dati);
        this.strutturaController = new StrutturaController(dati);
        this.proposteController = new ProposteController(dati, gestoreScadenze, orologio);
        this.fruitoreController = new FruitoreController(dati, orologio);
        this.batchController = new BatchController(dati, proposteController, orologio);

        assert checkInvariant() : "Invariante violato in SistemaIniziativeFacade";
    }

    /**
     * Inizializza (o reinizializza, utile nei test) l'istanza Singleton con le dipendenze fornite.
     */
    public static synchronized SistemaIniziativeFacade inizializza(RepositoryDati repository, OrologioSistema orologio)
            throws PersistenzaException {
        istanza = new SistemaIniziativeFacade(repository, orologio);
        return istanza;
    }

    /**
     * Restituisce l'istanza Singleton attiva; se non ancora inizializzata,
     * crea quella di produzione con {@link FileRepositoryDati} e {@link OrologioReale}.
     */
    public static synchronized SistemaIniziativeFacade getInstance() throws PersistenzaException {
        if (istanza == null) {
            istanza = new SistemaIniziativeFacade(new FileRepositoryDati(), new OrologioReale());
        }
        return istanza;
    }

    /**
     * Reimposta l'istanza Singleton (ad uso dei test per garantire isolamento tra casi di test).
     */
    public static synchronized void resetInstance() {
        istanza = null;
    }

    public boolean checkInvariant() {
        return repository != null && orologio != null && dati != null && dati.checkInvariant()
                && gestoreScadenze != null
                && autenticazioneController != null
                && strutturaController != null
                && proposteController != null
                && fruitoreController != null
                && batchController != null;
    }

    public AutenticazioneController autenticazione() { return autenticazioneController; }
    public StrutturaController struttura() { return strutturaController; }
    public ProposteController proposte() { return proposteController; }
    public FruitoreController fruitore() { return fruitoreController; }
    public BatchController batch() { return batchController; }

    public OrologioSistema getOrologio() { return orologio; }
    public DatiSistema getDati() { return dati; }

    public void salvaDati() throws PersistenzaException {
        repository.salva(dati);
    }
}
