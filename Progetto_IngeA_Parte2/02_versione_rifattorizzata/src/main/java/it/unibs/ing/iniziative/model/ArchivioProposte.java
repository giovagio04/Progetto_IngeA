package it.unibs.ing.iniziative.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Archivio storico persistente di tutte le proposte pubblicate (Domain Layer puro).
 * La logica di visualizzazione su console è stata spostata in {@code VistaArchivio} (Move Method / MVC).
 */
public class ArchivioProposte implements Serializable {
    private static final long serialVersionUID = 2L;

    private final List<Proposta> proposte;

    public ArchivioProposte() {
        this.proposte = new ArrayList<>();
        assert checkInvariant() : "Invariante violato in ArchivioProposte";
    }

    public boolean checkInvariant() {
        if (proposte == null) return false;
        for (Proposta p : proposte) {
            if (p == null || !p.checkInvariant()) return false;
        }
        return true;
    }

    public List<Proposta> getProposte() {
        return Collections.unmodifiableList(proposte);
    }

    public boolean isVuoto() {
        return proposte.isEmpty();
    }

    public int getNumeroProposte() {
        return proposte.size();
    }

    public boolean registraProposta(Proposta p) {
        assert checkInvariant() : "Invariante violato prima di registraProposta";
        if (p == null || !p.checkInvariant()) return false;
        if (!proposte.contains(p)) {
            proposte.add(p);
            assert checkInvariant() : "Invariante violato dopo registraProposta";
            return true;
        }
        return false;
    }

    public List<Proposta> getPropostePerStato(StatoProposta stato) {
        if (stato == null) return Collections.emptyList();
        return proposte.stream()
                .filter(p -> p.getStato() == stato)
                .collect(Collectors.toList());
    }

    public List<Proposta> getPropostePerFruitore(String usernameFruitore) {
        if (usernameFruitore == null) return Collections.emptyList();
        return proposte.stream()
                .filter(p -> p.isIscritto(usernameFruitore))
                .collect(Collectors.toList());
    }

    public List<Proposta> getProposteRitirabili(LocalDate dataRiferimento) {
        final LocalDate dataRef = (dataRiferimento != null) ? dataRiferimento : LocalDate.now();
        return proposte.stream()
                .filter(p -> p.isRitirabile(dataRef))
                .collect(Collectors.toList());
    }
}
