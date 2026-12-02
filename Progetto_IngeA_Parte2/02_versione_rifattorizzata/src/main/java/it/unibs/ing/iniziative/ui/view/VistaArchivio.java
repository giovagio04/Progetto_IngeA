package it.unibs.ing.iniziative.ui.view;

import it.unibs.ing.iniziative.model.ArchivioProposte;
import it.unibs.ing.iniziative.model.Proposta;
import it.unibs.ing.iniziative.model.TransizioneStato;
import it.unibs.ing.iniziative.model.ValoreCampo;

import java.util.List;

/**
 * Vista console per {@link ArchivioProposte} (Separazione Modello-Vista).
 */
public class VistaArchivio {

    public void mostra(ArchivioProposte archivio) {
        System.out.println("\n=======================================================");
        System.out.println("           ARCHIVIO STORICO DELLE PROPOSTE             ");
        System.out.println("=======================================================");

        if (archivio.isVuoto()) {
            System.out.println("L'archivio delle proposte è attualmente vuoto.");
            System.out.println("=======================================================");
            return;
        }

        List<Proposta> proposte = archivio.getProposte();
        for (int i = 0; i < proposte.size(); i++) {
            Proposta p = proposte.get(i);
            System.out.println("[" + (i + 1) + "] " + p.getTitolo() + " (Categoria: " + p.getCategoria().getNome() + ")");
            System.out.println("    Stato attuale: " + p.getStato().getDescrizione());
            System.out.println("    Data Inizio: " + (p.getDataInizio() != null ? p.getDataInizio().format(ValoreCampo.FORMATTER_DATA) : "-")
                    + " | Termine Iscrizione: " + (p.getTermineIscrizione() != null ? p.getTermineIscrizione().format(ValoreCampo.FORMATTER_DATA) : "-"));
            System.out.println("    Aderenti (" + p.getNumeroAderenti() + "/" + p.getNumeroPartecipanti() + "): "
                    + (p.getUsernameAderenti().isEmpty() ? "(nessuno)" : String.join(", ", p.getUsernameAderenti())));

            List<TransizioneStato> cronologia = p.getCronologiaStati();
            if (!cronologia.isEmpty()) {
                StringBuilder sb = new StringBuilder("    Cronologia stati: ");
                for (int j = 0; j < cronologia.size(); j++) {
                    if (j > 0) sb.append(" -> ");
                    sb.append(FormattatoreDominio.formattaTransizione(cronologia.get(j)));
                }
                System.out.println(sb);
            }
            System.out.println("-------------------------------------------------------");
        }
    }
}
