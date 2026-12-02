package it.unibs.ing.iniziative.model;

import it.unibs.ing.iniziative.model.observer.EventoProposta;
import it.unibs.ing.iniziative.model.observer.OsservatoreProposta;

import java.util.Locale;

/**
 * Rappresenta un fruitore della piattaforma (Front-end).
 * Nella versione rifattorizzata implementa {@link OsservatoreProposta} (pattern GoF Observer,
 * cfr. Nota 9 della specifica): reagisce autonomamente ai cambi di stato delle proposte
 * a cui è iscritto registrando la relativa {@link Notifica} nel proprio {@link SpazioPersonale}.
 *
 * @inv super.checkInvariant() && spazioPersonale != null && spazioPersonale.checkInvariant()
 */
public class Fruitore extends Utente implements OsservatoreProposta {
    private static final long serialVersionUID = 2L;

    private SpazioPersonale spazioPersonale;

    public Fruitore(String username, String password) {
        super(username, password);
        this.spazioPersonale = new SpazioPersonale();
        assert checkInvariant() : "Invariante violato in Fruitore";
    }

    @Override
    public boolean checkInvariant() {
        return super.checkInvariant()
                && spazioPersonale != null
                && spazioPersonale.checkInvariant();
    }

    public SpazioPersonale getSpazioPersonale() {
        if (spazioPersonale == null) {
            spazioPersonale = new SpazioPersonale();
        }
        return spazioPersonale;
    }

    /**
     * Reazione Observer ai cambiamenti di stato di una proposta osservata.
     * Genera la notifica appropriata nello spazio personale del fruitore.
     */
    @Override
    public void aggiorna(EventoProposta evento) {
        if (evento == null || evento.getProposta() == null) {
            return;
        }
        Proposta p = evento.getProposta();
        switch (evento.getNuovoStato()) {
            case CONFERMATA:
                String promemoria = String.format(Locale.ITALY,
                        "L'iniziativa '%s' è stata CONFERMATA e sarà attuata! Promemoria: si terrà il %s alle ore %s presso '%s'. Quota dovuta: %.2f €.",
                        p.getTitolo(),
                        p.getDataInizio() != null ? p.getDataInizio().format(ValoreCampo.FORMATTER_DATA) : "-",
                        p.getOra() != null ? p.getOra().format(ValoreCampo.FORMATTER_ORA) : "-",
                        p.getLuogo() != null ? p.getLuogo() : "-",
                        p.getQuotaIndividuale() != null ? p.getQuotaIndividuale() : 0.0);
                getSpazioPersonale().aggiungiNotifica(promemoria, evento.getDataEvento());
                break;

            case ANNULLATA:
                String annullamento = String.format(
                        "L'iniziativa '%s' è stata ANNULLATA in quanto non è stato raggiunto il numero di partecipanti previsto (%d/%d).",
                        p.getTitolo(),
                        p.getNumeroAderenti(),
                        p.getNumeroPartecipanti() != null ? p.getNumeroPartecipanti() : 0);
                getSpazioPersonale().aggiungiNotifica(annullamento, evento.getDataEvento());
                break;

            case RITIRATA:
                String dettaglioMotivo = !evento.getMotivazione().isEmpty()
                        ? " Motivazione: " + evento.getMotivazione() + "."
                        : "";
                String ritiro = String.format(
                        "AVVISO IMPORTANTE: L'iniziativa '%s' prevista per il %s è stata RITIRATA da un configuratore e non avrà luogo.%s",
                        p.getTitolo(),
                        p.getDataInizio() != null ? p.getDataInizio().format(ValoreCampo.FORMATTER_DATA) : "-",
                        dettaglioMotivo);
                getSpazioPersonale().aggiungiNotifica(ritiro, evento.getDataEvento());
                break;

            default:
                break;
        }
    }
}
