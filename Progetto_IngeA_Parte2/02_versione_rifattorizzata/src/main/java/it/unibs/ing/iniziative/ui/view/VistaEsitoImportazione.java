package it.unibs.ing.iniziative.ui.view;

import it.unibs.ing.iniziative.batch.EsitoImportazione;

import java.util.List;

/**
 * Vista console per {@link EsitoImportazione} (Separazione Modello-Vista).
 */
public class VistaEsitoImportazione {

    public void mostraReport(EsitoImportazione esito) {
        System.out.println("\n=======================================================");
        System.out.println("            REPORT IMPORTAZIONE BATCH DA FILE          ");
        System.out.println("=======================================================");
        System.out.println(" - Campi comuni importati:              " + esito.getCampiComuniImportati());
        System.out.println(" - Categorie importate:                 " + esito.getCategorieImportate());
        System.out.println(" - Campi specifici importati:           " + esito.getCampiSpecificiImportati());
        System.out.println(" - Nuove proposte valide create:        " + esito.getProposteValideCreate());
        System.out.println(" - Proposte pubblicate subito in bacheca: " + esito.getPropostePubblicateInBacheca());

        List<String> avvisi = esito.getAvvisi();
        if (!avvisi.isEmpty()) {
            System.out.println("\nAVVISI RILEVATI (" + avvisi.size() + "):");
            for (String avv : avvisi) {
                System.out.println(" ! " + avv);
            }
        }

        List<String> errori = esito.getErrori();
        if (!errori.isEmpty()) {
            System.out.println("\nERRORI DI PARSING / VINCOLI VIOLATI (" + errori.size() + "):");
            for (String err : errori) {
                System.out.println(" X " + err);
            }
        } else {
            System.out.println("\nNessun errore riscontrato durante l'elaborazione del file.");
        }
        System.out.println("=======================================================");
    }
}
