package it.unibs.ing.iniziative.batch;

import it.unibs.ing.iniziative.model.Proposta;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Raccoglie i risultati di un'operazione di importazione batch da file (Versione Rifattorizzata - Parte II).
 *
 * Separazione Modello-Vista:
 * il metodo {@code stampaReport()} con {@code System.out.println} è stato rimosso
 * e spostato in {@code it.unibs.ing.iniziative.ui.view.VistaEsitoImportazione}.
 */
public class EsitoImportazione {
    private int campiComuniImportati;
    private int categorieImportate;
    private int campiSpecificiImportati;
    private int proposteValideCreate;
    private int propostePubblicateInBacheca;

    private final List<Proposta> nuoveProposteValide;
    private final List<String> errori;
    private final List<String> avvisi;

    public EsitoImportazione() {
        this.campiComuniImportati = 0;
        this.categorieImportate = 0;
        this.campiSpecificiImportati = 0;
        this.proposteValideCreate = 0;
        this.propostePubblicateInBacheca = 0;
        this.nuoveProposteValide = new ArrayList<>();
        this.errori = new ArrayList<>();
        this.avvisi = new ArrayList<>();
        assert checkInvariant() : "Invariante violato in EsitoImportazione";
    }

    public boolean checkInvariant() {
        return campiComuniImportati >= 0
                && categorieImportate >= 0
                && campiSpecificiImportati >= 0
                && proposteValideCreate >= 0
                && propostePubblicateInBacheca >= 0
                && nuoveProposteValide != null
                && errori != null
                && avvisi != null;
    }

    public void incrementaCampiComuni() { campiComuniImportati++; }
    public void incrementaCategorie() { categorieImportate++; }
    public void incrementaCampiSpecifici() { campiSpecificiImportati++; }
    public void incrementaProposteValide() { proposteValideCreate++; }
    public void incrementaPropostePubblicate() { propostePubblicateInBacheca++; }

    public void aggiungiPropostaValida(Proposta p) {
        if (p != null) nuoveProposteValide.add(p);
    }

    public void aggiungiErrore(String err) {
        if (err != null) errori.add(err);
    }

    public void aggiungiAvviso(String avv) {
        if (avv != null) avvisi.add(avv);
    }

    public int getCampiComuniImportati() { return campiComuniImportati; }
    public int getCategorieImportate() { return categorieImportate; }
    public int getCampiSpecificiImportati() { return campiSpecificiImportati; }
    public int getProposteValideCreate() { return proposteValideCreate; }
    public int getPropostePubblicateInBacheca() { return propostePubblicateInBacheca; }
    public List<Proposta> getNuoveProposteValide() { return Collections.unmodifiableList(nuoveProposteValide); }
    public List<String> getErrori() { return Collections.unmodifiableList(errori); }
    public List<String> getAvvisi() { return Collections.unmodifiableList(avvisi); }

    public boolean haErrori() { return !errori.isEmpty(); }
}
