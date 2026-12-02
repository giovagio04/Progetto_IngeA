package it.unibs.ing.iniziative.controller;

import it.unibs.ing.iniziative.model.Campo;
import it.unibs.ing.iniziative.model.Categoria;
import it.unibs.ing.iniziative.model.TipoCampo;
import it.unibs.ing.iniziative.storage.DatiSistema;

import java.util.List;

/**
 * Use-Case Controller dedicato alla configurazione strutturale del sistema:
 * campi base, campi comuni, categorie e campi specifici
 * (GRASP - Controller & High Cohesion, SOLID - SRP, Refactoring: Extract Class da ConfigurazioneController).
 */
public class StrutturaController {

    private final DatiSistema dati;

    public StrutturaController(DatiSistema dati) {
        assert dati != null : "Precondizione violata: dati non può essere nullo";
        this.dati = dati;
    }

    // --- Campi base ---

    public boolean isCampiBaseFissati() {
        return dati.getConfigurazioneSistema().isCampiBaseImpostati();
    }

    public boolean fissaCampiBase(List<Campo> campi) {
        return dati.getConfigurazioneSistema().fissaCampiBase(campi);
    }

    public boolean inizializzaCampiBasePredefiniti() {
        if (dati.getConfigurazioneSistema().isCampiBaseImpostati()) {
            return false;
        }
        dati.getConfigurazioneSistema().inizializzaCampiBasePredefiniti();
        return dati.getConfigurazioneSistema().isCampiBaseImpostati();
    }

    public List<Campo> getCampiBase() {
        return dati.getConfigurazioneSistema().getCampiBase();
    }

    // --- Campi comuni ---

    public List<Campo> getCampiComuni() {
        return dati.getConfigurazioneSistema().getCampiComuni();
    }

    public boolean haCampoBase(String nome) {
        return dati.getConfigurazioneSistema().haCampoBase(nome);
    }

    public boolean haCampoComune(String nome) {
        return dati.getConfigurazioneSistema().haCampoComune(nome);
    }

    public boolean haCampoSpecificoInQualcheCategoria(String nome) {
        return dati.haCampoSpecificoInQualcheCategoria(nome);
    }

    public Campo getCampoComune(String nome) {
        return dati.getConfigurazioneSistema().getCampoComune(nome);
    }

    public boolean aggiungiCampoComune(String nome, String descrizione, boolean obbligatorio, TipoCampo tipo) {
        if (nome == null || nome.trim().isEmpty() || tipo == null) return false;
        if (haCampoBase(nome) || haCampoComune(nome) || haCampoSpecificoInQualcheCategoria(nome) || esisteCategoria(nome)) {
            return false;
        }
        return dati.aggiungiCampoComune(new Campo(nome, descrizione, obbligatorio, tipo));
    }

    public boolean rimuoviCampoComune(String nome) {
        return dati.getConfigurazioneSistema().rimuoviCampoComune(nome);
    }

    public boolean modificaObbligatorietaCampoComune(String nome, boolean nuovoStato) {
        Campo c = getCampoComune(nome);
        if (c == null) return false;
        c.setObbligatorio(nuovoStato);
        return true;
    }

    // --- Categorie e campi specifici ---

    public List<Categoria> getCategorie() {
        return dati.getCategorie();
    }

    public boolean esisteCategoria(String nome) {
        return dati.esisteCategoria(nome);
    }

    public Categoria getCategoria(String nome) {
        return dati.getCategoria(nome);
    }

    public boolean creaCategoria(String nome, String descrizione) {
        if (nome == null || nome.trim().isEmpty() || esisteCategoria(nome)
                || haCampoBase(nome) || haCampoComune(nome) || haCampoSpecificoInQualcheCategoria(nome)) {
            return false;
        }
        return dati.aggiungiCategoria(new Categoria(nome, descrizione));
    }

    public boolean aggiungiCategoria(Categoria cat) {
        return dati.aggiungiCategoria(cat);
    }

    public boolean rimuoviCategoria(String nome) {
        return dati.rimuoviCategoria(nome);
    }

    public boolean isNomeCampoPresenteInCategoria(Categoria cat, String nomeCampo) {
        return dati.isNomeCampoPresenteInCategoria(cat, nomeCampo);
    }

    public boolean aggiungiCampoSpecifico(String nomeCategoria, String nomeCampo, String descrizione, boolean obbligatorio, TipoCampo tipo) {
        Categoria cat = getCategoria(nomeCategoria);
        if (cat == null || nomeCampo == null || nomeCampo.trim().isEmpty() || tipo == null) return false;
        if (isNomeCampoPresenteInCategoria(cat, nomeCampo)) return false;
        return cat.aggiungiCampoSpecifico(new Campo(nomeCampo, descrizione, obbligatorio, tipo));
    }

    public boolean rimuoviCampoSpecifico(String nomeCategoria, String nomeCampo) {
        Categoria cat = getCategoria(nomeCategoria);
        if (cat == null || nomeCampo == null) return false;
        return cat.rimuoviCampoSpecifico(nomeCampo);
    }

    public boolean modificaObbligatorietaCampoSpecifico(String nomeCategoria, String nomeCampo, boolean nuovoStato) {
        Categoria cat = getCategoria(nomeCategoria);
        if (cat == null || nomeCampo == null) return false;
        Campo c = cat.getCampoSpecifico(nomeCampo);
        if (c == null) return false;
        c.setObbligatorio(nuovoStato);
        return true;
    }

    public List<Campo> getTuttiICampiCategoria(Categoria cat) {
        return dati.getTuttiICampiCategoria(cat);
    }
}
