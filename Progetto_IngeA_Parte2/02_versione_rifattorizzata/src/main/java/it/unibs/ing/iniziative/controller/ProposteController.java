package it.unibs.ing.iniziative.controller;

import it.unibs.ing.iniziative.model.*;
import it.unibs.ing.iniziative.service.GestoreScadenze;
import it.unibs.ing.iniziative.service.OrologioSistema;
import it.unibs.ing.iniziative.storage.DatiSistema;

import java.time.LocalDate;
import java.util.*;

/**
 * Use-Case Controller dedicato al ciclo di vita delle proposte di iniziativa,
 * alla bacheca, all'archivio storico, alle scadenze automatiche e al ritiro
 * (GRASP - Controller & High Cohesion, SOLID - SRP, Refactoring: Extract Class da ConfigurazioneController).
 */
public class ProposteController {

    private final DatiSistema dati;
    private final GestoreScadenze gestoreScadenze;
    private final OrologioSistema orologio;
    private final List<Proposta> proposteValideInSessione;

    public ProposteController(DatiSistema dati, GestoreScadenze gestoreScadenze, OrologioSistema orologio) {
        assert dati != null : "Precondizione violata: dati non può essere nullo";
        assert gestoreScadenze != null : "Precondizione violata: gestoreScadenze non può essere nullo";
        assert orologio != null : "Precondizione violata: orologio non può essere nullo";
        this.dati = dati;
        this.gestoreScadenze = gestoreScadenze;
        this.orologio = orologio;
        this.proposteValideInSessione = new ArrayList<>();
    }

    public List<Proposta> getProposteValideInSessione() {
        return Collections.unmodifiableList(proposteValideInSessione);
    }

    public void registraPropostaValidaInSessione(Proposta proposta) {
        if (proposta != null && proposta.getStato() == StatoProposta.VALIDA
                && !proposteValideInSessione.contains(proposta)) {
            proposteValideInSessione.add(proposta);
        }
    }

    public void svuotaProposteInSessione() {
        proposteValideInSessione.clear();
    }

    public List<String> validaERegistraPropostaInSessione(Proposta proposta, LocalDate dataRiferimento) {
        if (proposta == null) return List.of("Proposta nulla.");
        LocalDate rif = (dataRiferimento != null) ? dataRiferimento : orologio.dataCorrente();
        List<Campo> campiAttesi = dati.getTuttiICampiCategoria(proposta.getCategoria());
        List<String> errori = proposta.validaVincoli(rif, campiAttesi);
        if (errori.isEmpty() && proposta.getStato() == StatoProposta.VALIDA) {
            registraPropostaValidaInSessione(proposta);
        }
        return errori;
    }

    public boolean pubblicaPropostaInBacheca(Proposta proposta, LocalDate dataPubblicazione) {
        if (proposta == null) return false;
        LocalDate dataPubb = (dataPubblicazione != null) ? dataPubblicazione : orologio.dataCorrente();
        if (!proposta.pubblicaInBacheca(dataPubb)) {
            proposteValideInSessione.remove(proposta);
            return false;
        }
        boolean aggiunta = dati.getBacheca().aggiungiPropostaAperta(proposta);
        if (aggiunta) {
            dati.getArchivioProposte().registraProposta(proposta);
            proposteValideInSessione.remove(proposta);
        }
        return aggiunta;
    }

    public Bacheca getBacheca() {
        return dati.getBacheca();
    }

    public ArchivioProposte getArchivioProposte() {
        return dati.getArchivioProposte();
    }

    public List<Proposta> getPropostePerCategoria(Categoria cat) {
        return dati.getBacheca().getPropostePerCategoria(cat);
    }

    public boolean aggiornaStatiEScadenze() {
        return gestoreScadenze.aggiornaStatiEScadenze(dati, orologio.dataCorrente());
    }

    public boolean aggiornaStatiEScadenze(LocalDate dataOggi) {
        return gestoreScadenze.aggiornaStatiEScadenze(dati, dataOggi);
    }

    public List<Proposta> getProposteRitirabili(LocalDate dataRiferimento) {
        LocalDate d = (dataRiferimento != null) ? dataRiferimento : orologio.dataCorrente();
        Set<Proposta> candidate = new LinkedHashSet<>();
        candidate.addAll(dati.getBacheca().getProposteAperte());
        candidate.addAll(dati.getArchivioProposte().getProposteRitirabili(d));

        List<Proposta> ritirabili = new ArrayList<>();
        for (Proposta p : candidate) {
            if (p.isRitirabile(d)) {
                ritirabili.add(p);
            }
        }
        return ritirabili;
    }

    public boolean ritiraProposta(Proposta proposta, LocalDate dataRitiro, String motivazione) {
        return gestoreScadenze.ritiraProposta(dati, proposta, dataRitiro, motivazione);
    }
}
