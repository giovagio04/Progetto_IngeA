package it.unibs.ing.iniziative.ui.view;

import it.unibs.ing.iniziative.model.Notifica;
import it.unibs.ing.iniziative.model.SpazioPersonale;

import java.util.List;

/**
 * Vista console per {@link SpazioPersonale} (Separazione Modello-Vista).
 */
public class VistaSpazioPersonale {

    public void mostra(SpazioPersonale spazioPersonale) {
        System.out.println("\n=======================================================");
        System.out.println("           SPAZIO PERSONALE - LE TUE NOTIFICHE         ");
        System.out.println("=======================================================");
        if (spazioPersonale.isVuoto()) {
            System.out.println("Nessuna notifica presente nel tuo spazio personale.");
        } else {
            List<Notifica> notifiche = spazioPersonale.getNotifiche();
            for (Notifica n : notifiche) {
                System.out.println(" " + FormattatoreDominio.formattaNotifica(n));
            }
        }
        System.out.println("=======================================================");
    }
}
