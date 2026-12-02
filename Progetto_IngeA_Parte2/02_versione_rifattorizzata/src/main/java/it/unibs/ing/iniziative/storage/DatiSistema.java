package it.unibs.ing.iniziative.storage;

import it.unibs.ing.iniziative.model.*;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Contenitore radice (Aggregate Root) per lo stato persistente dell'applicazione
 * (Versione Rifattorizzata - Parte II).
 *
 * Refactoring (SOLID - SRP, Extract Class):
 * la logica di avanzamento scadenze, ritiro proposte e invio notifiche è stata estratta
 * in {@link it.unibs.ing.iniziative.service.GestoreScadenze} e nel pattern GoF Observer su {@link Proposta}.
 * DatiSistema conserva esclusivamente lo stato persistente e gli invarianti strutturali di dominio.
 */
public class DatiSistema implements Serializable, ValidatoreNomeCampo {
    private static final long serialVersionUID = 2L;

    private final GestoreUtenti gestoreUtenti;
    private final ConfigurazioneSistema configurazioneSistema;
    private final List<Categoria> categorie;
    private Bacheca bacheca;
    private ArchivioProposte archivioProposte;

    public DatiSistema() {
        this.gestoreUtenti = new GestoreUtenti();
        this.configurazioneSistema = new ConfigurazioneSistema();
        this.categorie = new ArrayList<>();
        this.bacheca = new Bacheca();
        this.archivioProposte = new ArchivioProposte();

        assert checkInvariant() : "Invariante di classe violato in DatiSistema al termine del costruttore";
    }

    public boolean checkInvariant() {
        if (gestoreUtenti == null || !gestoreUtenti.checkInvariant()) return false;
        if (configurazioneSistema == null || !configurazioneSistema.checkInvariant()) return false;
        if (categorie == null) return false;
        if (bacheca == null || !bacheca.checkInvariant()) return false;
        if (archivioProposte == null || !archivioProposte.checkInvariant()) return false;

        Set<String> nomiCategorie = new HashSet<>();
        for (Categoria cat : categorie) {
            if (cat == null || !cat.checkInvariant()) return false;
            if (!nomiCategorie.add(cat.getNome().toLowerCase())) return false;
            if (isNomeCampoGlobalePresente(cat.getNome())) return false;
            for (Campo cs : cat.getCampiSpecifici()) {
                if (isNomeCampoGlobalePresente(cs.getNome()) || esisteCategoria(cs.getNome())) return false;
            }
        }
        return true;
    }

    public GestoreUtenti getGestoreUtenti() { return gestoreUtenti; }
    public ConfigurazioneSistema getConfigurazioneSistema() { return configurazioneSistema; }
    public List<Categoria> getCategorie() { return Collections.unmodifiableList(categorie); }

    public Bacheca getBacheca() {
        if (bacheca == null) bacheca = new Bacheca();
        return bacheca;
    }

    public ArchivioProposte getArchivioProposte() {
        if (archivioProposte == null) archivioProposte = new ArchivioProposte();
        if (bacheca != null) {
            for (Proposta p : bacheca.getProposteAperte()) {
                archivioProposte.registraProposta(p);
            }
        }
        return archivioProposte;
    }

    public boolean esisteCategoria(String nome) {
        if (nome == null) return false;
        return categorie.stream().anyMatch(c -> c.getNome().equalsIgnoreCase(nome.trim()));
    }

    public Categoria getCategoria(String nome) {
        if (nome == null) return null;
        return categorie.stream()
                .filter(c -> c.getNome().equalsIgnoreCase(nome.trim()))
                .findFirst()
                .orElse(null);
    }

    public boolean aggiungiCategoria(Categoria c) {
        assert checkInvariant() : "Invariante violato prima di aggiungiCategoria";
        if (c == null || !c.checkInvariant()) return false;
        if (esisteCategoria(c.getNome()) || isNomeCampoGlobalePresente(c.getNome())
                || haCampoSpecificoInQualcheCategoria(c.getNome()) || c.haCampoSpecifico(c.getNome())) {
            return false;
        }
        for (Campo cs : c.getCampiSpecifici()) {
            if (isNomeCampoGlobalePresente(cs.getNome()) || esisteCategoria(cs.getNome())
                    || c.getNome().equalsIgnoreCase(cs.getNome())) {
                return false;
            }
        }
        c.setValidatoreNomeCampo(this);
        categorie.add(c);
        assert checkInvariant() : "Invariante violato dopo aggiungiCategoria";
        return true;
    }

    public boolean rimuoviCategoria(String nome) {
        assert checkInvariant() : "Invariante violato prima di rimuoviCategoria";
        if (nome == null) return false;
        boolean rimossa = categorie.removeIf(c -> c.getNome().equalsIgnoreCase(nome.trim()));
        assert checkInvariant() : "Invariante violato dopo rimuoviCategoria";
        return rimossa;
    }

    public boolean isNomeCampoGlobalePresente(String nomeCampo) {
        if (nomeCampo == null) return false;
        return configurazioneSistema.haCampoBase(nomeCampo) || configurazioneSistema.haCampoComune(nomeCampo);
    }

    public boolean haCampoSpecificoInQualcheCategoria(String nomeCampo) {
        if (nomeCampo == null) return false;
        return categorie.stream().anyMatch(cat -> cat.haCampoSpecifico(nomeCampo));
    }

    public boolean aggiungiCampoComune(Campo campo) {
        assert checkInvariant() : "Invariante violato prima di aggiungiCampoComune in DatiSistema";
        if (campo == null) return false;
        String nome = campo.getNome();
        if (isNomeCampoGlobalePresente(nome) || haCampoSpecificoInQualcheCategoria(nome) || esisteCategoria(nome)) {
            return false;
        }
        boolean ok = configurazioneSistema.aggiungiCampoComune(campo);
        assert checkInvariant() : "Invariante violato dopo aggiungiCampoComune in DatiSistema";
        return ok;
    }

    @Override
    public boolean isNomeOccupato(Categoria categoria, String nomeCampo) {
        return isNomeCampoPresenteInCategoria(categoria, nomeCampo);
    }

    public boolean isNomeCampoPresenteInCategoria(Categoria cat, String nomeCampo) {
        if (nomeCampo == null) return false;
        if (isNomeCampoGlobalePresente(nomeCampo) || esisteCategoria(nomeCampo)) return true;
        return cat != null && (cat.getNome().equalsIgnoreCase(nomeCampo.trim()) || cat.haCampoSpecifico(nomeCampo));
    }

    public List<Campo> getTuttiICampiCategoria(Categoria cat) {
        if (!configurazioneSistema.isCampiBaseImpostati()) {
            configurazioneSistema.inizializzaCampiBasePredefiniti();
        }
        List<Campo> tutti = new ArrayList<>();
        tutti.addAll(configurazioneSistema.getCampiBase());
        tutti.addAll(configurazioneSistema.getCampiComuni());
        if (cat != null) {
            tutti.addAll(cat.getCampiSpecifici());
        }
        return Collections.unmodifiableList(tutti);
    }
}
