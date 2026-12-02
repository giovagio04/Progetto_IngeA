package it.unibs.ing.iniziative.ui.view;

import it.unibs.ing.iniziative.model.Bacheca;
import it.unibs.ing.iniziative.model.Categoria;
import it.unibs.ing.iniziative.model.Proposta;
import it.unibs.ing.iniziative.model.ValoreCampo;

import java.util.List;
import java.util.Locale;

/**
 * Vista console per la {@link Bacheca} (Separazione Modello-Vista).
 * Sostituisce i metodi {@code visualizzaBacheca} precedentemente accoppiati al modello.
 */
public class VistaBacheca {

    public void mostraPerConfiguratore(Bacheca bacheca, List<Categoria> categorie) {
        mostra(bacheca, categorie, null);
    }

    public void mostraPerFruitore(Bacheca bacheca, List<Categoria> categorie, String usernameFruitore) {
        mostra(bacheca, categorie, usernameFruitore);
    }

    private void mostra(Bacheca bacheca, List<Categoria> categorie, String usernameFruitore) {
        System.out.println("\n=======================================================");
        System.out.println("              BACHECA DELLE PROPOSTE APERTE            ");
        System.out.println("=======================================================");

        if (bacheca.isVuota()) {
            System.out.println("La bacheca è attualmente vuota (nessuna proposta aperta).");
            System.out.println("=======================================================");
            return;
        }

        if (categorie != null) {
            for (Categoria cat : categorie) {
                List<Proposta> dellaCategoria = bacheca.getPropostePerCategoria(cat);
                System.out.println("\n[CATEGORIA: " + cat.getNome().toUpperCase() + "] (" + dellaCategoria.size() + " proposte aperte)");
                if (dellaCategoria.isEmpty()) {
                    System.out.println("   (Nessuna proposta aperta per questa categoria)");
                } else {
                    for (int i = 0; i < dellaCategoria.size(); i++) {
                        stampaRigaProposta(i + 1, dellaCategoria.get(i), usernameFruitore);
                    }
                }
            }
        }

        List<Proposta> archiviate = bacheca.getProposteCategorieArchiviate(categorie);
        if (!archiviate.isEmpty()) {
            System.out.println("\n[ALTRE CATEGORIE ARCHIVIATE]");
            for (int i = 0; i < archiviate.size(); i++) {
                stampaRigaProposta(i + 1, archiviate.get(i), usernameFruitore);
            }
        }

        System.out.println("=======================================================");
    }

    private void stampaRigaProposta(int indice, Proposta p, String usernameFruitore) {
        String badgeIscritto = (usernameFruitore != null && p.isIscritto(usernameFruitore)) ? " [SEI ISCRITTO]" : "";
        String badgeCompleto = p.isAlCompleto() ? " [AL COMPLETO]" : "";
        System.out.println("  " + indice + ". " + p.getTitolo() + badgeIscritto + badgeCompleto);
        System.out.println("     Data: " + (p.getDataInizio() != null ? p.getDataInizio().format(ValoreCampo.FORMATTER_DATA) : "-")
                + " | Ora: " + (p.getOra() != null ? p.getOra().format(ValoreCampo.FORMATTER_ORA) : "-")
                + " | Luogo: " + (p.getLuogo() != null ? p.getLuogo() : "-"));
        System.out.println("     Termine iscrizioni: "
                + (p.getTermineIscrizione() != null ? p.getTermineIscrizione().format(ValoreCampo.FORMATTER_DATA) : "-")
                + " | Iscritti: " + p.getNumeroAderenti() + "/" + p.getNumeroPartecipanti()
                + " (Posti liberi: " + p.getPostiRimanenti() + ")"
                + " | Quota: " + (p.getQuotaIndividuale() != null ? String.format(Locale.ITALY, "%.2f €", p.getQuotaIndividuale()) : "-"));
    }
}
