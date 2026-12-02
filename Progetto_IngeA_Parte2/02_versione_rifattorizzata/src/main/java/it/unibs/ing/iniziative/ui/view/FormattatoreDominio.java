package it.unibs.ing.iniziative.ui.view;

import it.unibs.ing.iniziative.model.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Locale;

/**
 * Formattatore centralizzato di presentazione per gli oggetti del dominio
 * (Separazione Modello-Vista, SOLID - SRP, Refactoring: Extract Class / Move Method).
 *
 * Tutte le stringhe formattate destinate alla UI (schede proposte, formattazione campi,
 * valori, notifiche e transizioni) sono isolate in questo livello di vista.
 */
public final class FormattatoreDominio {

    private FormattatoreDominio() {}

    public static String formattaCampo(Campo c) {
        if (c == null) return "";
        return c.getNome() + " [" + c.getTipo().getDescrizione() + ", "
                + (c.isObbligatorio() ? "Obbligatorio" : "Facoltativo") + "]"
                + (!c.getDescrizione().isEmpty() ? " - " + c.getDescrizione() : "");
    }

    public static String formattaCampoSenzaDescrizione(Campo c) {
        if (c == null) return "";
        return c.getNome() + " [" + c.getTipo().getDescrizione() + ", "
                + (c.isObbligatorio() ? "Obbligatorio" : "Facoltativo") + "]";
    }

    public static String formattaValore(ValoreCampo vc) {
        if (vc == null || vc.getValore() == null) {
            return "(non compilato)";
        }
        Object valore = vc.getValore();
        switch (vc.getCampo().getTipo()) {
            case DATA:
                if (valore instanceof LocalDate) {
                    return ((LocalDate) valore).format(ValoreCampo.FORMATTER_DATA);
                }
                break;
            case ORA:
                if (valore instanceof LocalTime) {
                    return ((LocalTime) valore).format(ValoreCampo.FORMATTER_ORA);
                }
                break;
            case BOOLEANO:
                if (valore instanceof Boolean) {
                    return ((Boolean) valore) ? "Sì" : "No";
                }
                break;
            case DECIMALE:
                if (valore instanceof Double) {
                    return String.format(Locale.ITALY, "%.2f", (Double) valore);
                }
                break;
            default:
                break;
        }
        return valore.toString();
    }

    public static String formattaTransizione(TransizioneStato ts) {
        if (ts == null) return "";
        return ts.getStato().name() + " (" + ts.getDataAssunzione().format(ValoreCampo.FORMATTER_DATA) + ")";
    }

    public static String formattaNotifica(Notifica n) {
        if (n == null) return "";
        return "[#" + n.getId() + " - " + n.getDataRicezione().format(ValoreCampo.FORMATTER_DATA) + "] " + n.getTesto();
    }

    public static String schedaPropostaPerConfiguratore(Proposta p) {
        if (p == null) return "";
        StringBuilder sb = new StringBuilder();
        sb.append("=======================================================\n");
        sb.append("PROPOSTA: ").append(p.getTitolo() != null ? p.getTitolo().toUpperCase() : "(Senza Titolo)").append("\n");
        sb.append("Categoria: ").append(p.getCategoria().getNome())
                .append(" | Stato: ").append(p.getStato().getDescrizione()).append("\n");
        sb.append("Autore: ").append(p.getAutore().getUsername());
        if (p.getDataPubblicazione() != null) {
            sb.append(" | Pubblicata il: ").append(p.getDataPubblicazione().format(ValoreCampo.FORMATTER_DATA));
        }
        sb.append("\n-------------------------------------------------------\n");
        for (ValoreCampo vc : p.getValori().values()) {
            sb.append(" - ").append(vc.getCampo().getNome()).append(": ").append(formattaValore(vc)).append("\n");
        }
        if (p.getStatoBehavior().isPubblicata()) {
            sb.append("-------------------------------------------------------\n");
            Integer max = p.getNumeroPartecipanti();
            sb.append("Aderenti (").append(p.getNumeroAderenti()).append("/").append(max != null ? max : 0).append("): ");
            List<String> aderenti = p.getUsernameAderenti();
            sb.append(aderenti.isEmpty() ? "(nessuno)" : String.join(", ", aderenti)).append("\n");

            List<TransizioneStato> cronologia = p.getCronologiaStati();
            if (!cronologia.isEmpty()) {
                sb.append("Cronologia stati: ");
                for (int i = 0; i < cronologia.size(); i++) {
                    if (i > 0) sb.append(" -> ");
                    sb.append(formattaTransizione(cronologia.get(i)));
                }
                sb.append("\n");
            }
        }
        sb.append("=======================================================");
        return sb.toString();
    }

    public static String schedaPropostaPerFruitore(Proposta p) {
        if (p == null) return "";
        StringBuilder sb = new StringBuilder();
        sb.append("=======================================================\n");
        sb.append("INIZIATIVA: ").append(p.getTitolo() != null ? p.getTitolo().toUpperCase() : "(Senza Titolo)").append("\n");
        sb.append("Categoria: ").append(p.getCategoria().getNome())
                .append(" | Stato: ").append(p.getStato().getDescrizione()).append("\n");
        if (p.getDataPubblicazione() != null) {
            sb.append("Pubblicata il: ").append(p.getDataPubblicazione().format(ValoreCampo.FORMATTER_DATA)).append("\n");
        }
        sb.append("-------------------------------------------------------\n");
        for (ValoreCampo vc : p.getValori().values()) {
            sb.append(" - ").append(vc.getCampo().getNome()).append(": ").append(formattaValore(vc)).append("\n");
        }
        sb.append("-------------------------------------------------------\n");
        Integer max = p.getNumeroPartecipanti();
        sb.append("Partecipanti iscritti: ").append(p.getNumeroAderenti()).append(" / ").append(max != null ? max : 0)
                .append(" (Posti ancora disponibili: ").append(p.getPostiRimanenti()).append(")\n");
        sb.append("=======================================================");
        return sb.toString();
    }
}
