package it.unibs.ing.iniziative.model.stato;

import it.unibs.ing.iniziative.model.Proposta;
import it.unibs.ing.iniziative.model.StatoProposta;
import it.unibs.ing.iniziative.model.ValoreCampo;

import java.time.LocalDate;

/**
 * Stato concreto APERTA (GoF State + Singleton).
 * Abilita iscrizione e disdetta dei fruitori entro il termine ultimo di iscrizione,
 * le transizioni a scadenza verso CONFERMATA o ANNULLATA e il ritiro per forza maggiore verso RITIRATA.
 */
public final class StatoAperta extends StatoPropostaBase {
    private static final long serialVersionUID = 1L;
    private static final StatoAperta INSTANCE = new StatoAperta();

    private StatoAperta() {}

    public static StatoAperta getInstance() {
        return INSTANCE;
    }

    private Object readResolve() {
        return INSTANCE;
    }

    @Override
    public StatoProposta getTipo() {
        return StatoProposta.APERTA;
    }

    @Override
    public String iscriviFruitore(Proposta ctx, String usernameFruitore, LocalDate dataCorrente) {
        if (usernameFruitore == null || usernameFruitore.trim().isEmpty()) {
            return "Username non valido.";
        }
        LocalDate d = (dataCorrente != null) ? dataCorrente : LocalDate.now();
        LocalDate termine = ctx.getTermineIscrizione();
        if (termine != null && d.isAfter(termine)) {
            return "Il periodo di iscrizione è terminato il " + termine.format(ValoreCampo.FORMATTER_DATA) + " alle ore 23:59.";
        }
        if (ctx.isIscritto(usernameFruitore)) {
            return "Risulti già iscritto a questa iniziativa. Non è possibile iscriversi più volte.";
        }
        if (ctx.isAlCompleto()) {
            return "La proposta ha già raccolto il numero di partecipanti previsto (" + ctx.getNumeroPartecipanti() + "). Iscrizioni chiuse.";
        }
        ctx.registraAderenteInterno(usernameFruitore.trim());
        return null;
    }

    @Override
    public String disdiciFruitore(Proposta ctx, String usernameFruitore, LocalDate dataCorrente) {
        if (usernameFruitore == null || usernameFruitore.trim().isEmpty()) {
            return "Username non valido.";
        }
        LocalDate d = (dataCorrente != null) ? dataCorrente : LocalDate.now();
        LocalDate termine = ctx.getTermineIscrizione();
        if (termine != null && d.isAfter(termine)) {
            return "Il termine ultimo per disdire l'iscrizione è scaduto il " + termine.format(ValoreCampo.FORMATTER_DATA) + " alle ore 23:59.";
        }
        if (!ctx.isIscritto(usernameFruitore)) {
            return "Non risulti iscritto a questa proposta.";
        }
        ctx.rimuoviAderenteInterno(usernameFruitore.trim());
        return null;
    }

    @Override
    public boolean isRitirabile(Proposta ctx, LocalDate dataRiferimento) {
        LocalDate d = (dataRiferimento != null) ? dataRiferimento : LocalDate.now();
        LocalDate dataInizio = ctx.getDataInizio();
        return dataInizio != null && d.isBefore(dataInizio);
    }

    @Override
    public boolean conferma(Proposta ctx, LocalDate data) {
        LocalDate d = (data != null) ? data : LocalDate.now();
        ctx.transizionaAConfermata(d);
        return true;
    }

    @Override
    public boolean annulla(Proposta ctx, LocalDate data) {
        LocalDate d = (data != null) ? data : LocalDate.now();
        ctx.transizionaAAnnullata(d);
        return true;
    }

    @Override
    public boolean ritira(Proposta ctx, LocalDate data, String motivazione) {
        LocalDate d = (data != null) ? data : LocalDate.now();
        if (!isRitirabile(ctx, d)) {
            return false;
        }
        ctx.transizionaARitirata(d, motivazione);
        return true;
    }
}
