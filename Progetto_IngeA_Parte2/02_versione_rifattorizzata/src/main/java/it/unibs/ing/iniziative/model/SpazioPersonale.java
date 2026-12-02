package it.unibs.ing.iniziative.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Spazio personale privato e persistente del fruitore (Domain Layer puro).
 * La logica di presentazione su console è stata spostata in {@code VistaSpazioPersonale} (Move Method / SRP).
 */
public class SpazioPersonale implements Serializable {
    private static final long serialVersionUID = 2L;

    private final List<Notifica> notifiche;
    private int contatoreId;

    public SpazioPersonale() {
        this.notifiche = new ArrayList<>();
        this.contatoreId = 1;
        assert checkInvariant() : "Invariante violato in SpazioPersonale";
    }

    public boolean checkInvariant() {
        if (notifiche == null || contatoreId < 1) return false;
        for (Notifica n : notifiche) {
            if (n == null || !n.checkInvariant() || n.getId() >= contatoreId) return false;
        }
        return true;
    }

    public List<Notifica> getNotifiche() {
        return Collections.unmodifiableList(notifiche);
    }

    public boolean isVuoto() {
        return notifiche.isEmpty();
    }

    public int getNumeroNotifiche() {
        return notifiche.size();
    }

    public void aggiungiNotifica(String testo, LocalDate data) {
        assert checkInvariant() : "Invariante violato prima di aggiungiNotifica";
        if (testo == null || testo.trim().isEmpty()) return;
        LocalDate d = (data != null) ? data : LocalDate.now();
        Notifica n = new Notifica(contatoreId++, testo, d);
        notifiche.add(n);
        assert checkInvariant() : "Invariante violato dopo aggiungiNotifica";
    }

    public boolean rimuoviNotifica(int id) {
        assert checkInvariant() : "Invariante violato prima di rimuoviNotifica";
        boolean rimossa = notifiche.removeIf(n -> n.getId() == id);
        assert checkInvariant() : "Invariante violato dopo rimuoviNotifica";
        return rimossa;
    }
}
