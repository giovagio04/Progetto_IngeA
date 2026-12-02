package it.unibs.ing.iniziative.controller;

import it.unibs.ing.iniziative.batch.EsitoImportazione;
import it.unibs.ing.iniziative.batch.GestoreImportBatch;
import it.unibs.ing.iniziative.model.Configuratore;
import it.unibs.ing.iniziative.model.Proposta;
import it.unibs.ing.iniziative.model.StatoProposta;
import it.unibs.ing.iniziative.service.OrologioSistema;
import it.unibs.ing.iniziative.storage.DatiSistema;

import java.io.File;
import java.time.LocalDate;

/**
 * Use-Case Controller dedicato all'importazione batch da file di testo (V5)
 * (GRASP - Controller & High Cohesion, SOLID - SRP).
 */
public class BatchController {

    private final DatiSistema dati;
    private final ProposteController proposteController;
    private final OrologioSistema orologio;

    public BatchController(DatiSistema dati, ProposteController proposteController, OrologioSistema orologio) {
        assert dati != null : "Precondizione violata: dati non può essere nullo";
        assert proposteController != null : "Precondizione violata: proposteController non può essere nullo";
        assert orologio != null : "Precondizione violata: orologio non può essere nullo";
        this.dati = dati;
        this.proposteController = proposteController;
        this.orologio = orologio;
    }

    public EsitoImportazione importaDaFileBatch(File file, Configuratore autore, LocalDate dataRiferimento) {
        LocalDate rif = (dataRiferimento != null) ? dataRiferimento : orologio.dataCorrente();
        GestoreImportBatch importatore = new GestoreImportBatch(dati, autore);
        EsitoImportazione esito = importatore.importaDaFile(file, rif);
        for (Proposta p : esito.getNuoveProposteValide()) {
            if (p.getStato() == StatoProposta.VALIDA) {
                proposteController.registraPropostaValidaInSessione(p);
            }
        }
        return esito;
    }
}
