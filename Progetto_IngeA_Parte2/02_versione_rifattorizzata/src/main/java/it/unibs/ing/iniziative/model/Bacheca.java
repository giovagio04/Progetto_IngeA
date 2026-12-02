package it.unibs.ing.iniziative.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Bacheca delle proposte nello stato APERTA (Domain Layer puro).
 * Nessuna dipendenza dalla console: la stampa è stata spostata in {@code VistaBacheca} (Move Method / MVC).
 */
public class Bacheca implements Serializable {
    private static final long serialVersionUID = 2L;

    private final List<Proposta> proposteAperte;

    public Bacheca() {
        this.proposteAperte = new ArrayList<>();
        assert checkInvariant() : "Invariante violato in Bacheca";
    }

    public boolean checkInvariant() {
        if (proposteAperte == null) return false;
        for (Proposta p : proposteAperte) {
            if (p == null || !p.checkInvariant() || p.getStato() != StatoProposta.APERTA || p.getDataPubblicazione() == null) {
                return false;
            }
        }
        return true;
    }

    public List<Proposta> getProposteAperte() {
        return Collections.unmodifiableList(proposteAperte);
    }

    public boolean isVuota() {
        return proposteAperte.isEmpty();
    }

    public int getNumeroProposteAperte() {
        return proposteAperte.size();
    }

    public boolean aggiungiPropostaAperta(Proposta proposta) {
        assert checkInvariant() : "Invariante violato prima di aggiungiPropostaAperta";
        if (proposta == null || !proposta.checkInvariant() || proposta.getStato() != StatoProposta.APERTA) {
            return false;
        }
        if (!proposteAperte.contains(proposta)) {
            proposteAperte.add(proposta);
            assert checkInvariant() : "Invariante violato dopo aggiungiPropostaAperta";
            return true;
        }
        return false;
    }

    public boolean rimuoviProposta(Proposta proposta) {
        assert checkInvariant() : "Invariante violato prima di rimuoviProposta";
        if (proposta == null) return false;
        boolean rimossa = proposteAperte.remove(proposta);
        assert checkInvariant() : "Invariante violato dopo rimuoviProposta";
        return rimossa;
    }

    public List<Proposta> getPropostePerCategoria(Categoria categoria) {
        if (categoria == null) return Collections.emptyList();
        return proposteAperte.stream()
                .filter(p -> p.getCategoria().equals(categoria))
                .collect(Collectors.toList());
    }

    public List<Proposta> getPropostePerCategoria(String nomeCategoria) {
        if (nomeCategoria == null) return Collections.emptyList();
        return proposteAperte.stream()
                .filter(p -> p.getCategoria().getNome().equalsIgnoreCase(nomeCategoria.trim()))
                .collect(Collectors.toList());
    }

    public List<Proposta> getProposteCategorieArchiviate(List<Categoria> categorieDisponibili) {
        return proposteAperte.stream()
                .filter(p -> categorieDisponibili == null || !categorieDisponibili.contains(p.getCategoria()))
                .collect(Collectors.toList());
    }
}
