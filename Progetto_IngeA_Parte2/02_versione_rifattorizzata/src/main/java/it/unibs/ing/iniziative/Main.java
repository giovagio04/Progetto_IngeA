package it.unibs.ing.iniziative;

import it.unibs.ing.iniziative.controller.SistemaIniziativeFacade;
import it.unibs.ing.iniziative.model.Configuratore;
import it.unibs.ing.iniziative.model.Fruitore;
import it.unibs.ing.iniziative.model.Utente;
import it.unibs.ing.iniziative.service.OrologioReale;
import it.unibs.ing.iniziative.storage.FileRepositoryDati;
import it.unibs.ing.iniziative.storage.InMemoryRepositoryDati;
import it.unibs.ing.iniziative.storage.PersistenzaException;
import it.unibs.ing.iniziative.ui.InputDati;
import it.unibs.ing.iniziative.ui.MenuConfiguratore;
import it.unibs.ing.iniziative.ui.MenuFruitore;
import it.unibs.ing.iniziative.ui.MyMenu;

/**
 * Punto di ingresso dell'applicazione rifattorizzata (Ingegneria del Software - Parte II).
 *
 * Inizializza la facciata Singleton {@link SistemaIniziativeFacade} con {@link FileRepositoryDati}
 * e {@link OrologioReale} e delega l'interazione ai menu della UI.
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("=========================================================");
        System.out.println("  PIATTAFORMA GESTIONE INIZIATIVE (Versione Rifattorizzata) ");
        System.out.println("=========================================================");

        SistemaIniziativeFacade facade;
        try {
            facade = SistemaIniziativeFacade.inizializza(new FileRepositoryDati(), new OrologioReale());
        } catch (PersistenzaException e) {
            System.out.println("Avviso: " + e.getMessage() + " - Avvio di un nuovo sistema in memoria.");
            try {
                facade = SistemaIniziativeFacade.inizializza(new InMemoryRepositoryDati(), new OrologioReale());
            } catch (PersistenzaException ex) {
                System.out.println("Errore critico di inizializzazione: " + ex.getMessage());
                return;
            }
        }

        if (facade.proposte().aggiornaStatiEScadenze()) {
            salvaDati(facade);
        }

        boolean terminaApplicazione = false;
        String[] vociIngresso = {
            "Accedi (Login per Configuratori e Fruitori)",
            "Registrazione nuovo Fruitore (Primo accesso Front-end)"
        };
        MyMenu menuPrincipale = new MyMenu("BENVENUTO NEL SISTEMA INIZIATIVE", vociIngresso);

        while (!terminaApplicazione) {
            if (facade.proposte().aggiornaStatiEScadenze()) {
                salvaDati(facade);
            }

            switch (menuPrincipale.scegli()) {
                case 1:
                    effettuaLogin(facade);
                    salvaDati(facade);
                    break;
                case 2:
                    registraNuovoFruitore(facade);
                    salvaDati(facade);
                    break;
                case 0:
                    salvaDati(facade);
                    System.out.println("Dati del sistema salvati correttamente in modo persistente. Arrivederci!");
                    terminaApplicazione = true;
                    break;
            }
        }
    }

    private static void effettuaLogin(SistemaIniziativeFacade facade) {
        System.out.println("\n--- ACCESSO AL SISTEMA ---");
        System.out.println("Nota: Per il primo accesso dei nuovi configuratori usare 'config' / 'config'.");
        String usr = InputDati.leggiStringaNonVuota("Username: ");
        String pwd = InputDati.leggiStringaNonVuota("Password: ");

        Utente utenteLoggato = facade.autenticazione().login(usr, pwd);
        if (utenteLoggato == null) {
            System.out.println("Credenziali errate o utente non trovato.");
            return;
        }

        if (utenteLoggato instanceof Configuratore) {
            Configuratore config = (Configuratore) utenteLoggato;

            if (config.isUsaCredenzialiPredefinite()) {
                System.out.println("\n[ATTENZIONE] Stai accedendo con le credenziali predefinite.");
                System.out.println("Per operare sul back-end devi prima impostare le tue credenziali personali.");

                boolean registrato = false;
                while (!registrato) {
                    String nuovoUsr = InputDati.leggiStringaNonVuota("Nuovo Username personale: ");
                    String nuovaPwd = InputDati.leggiStringaNonVuota("Nuova Password personale: ");

                    Configuratore configAggiornato = facade.autenticazione()
                            .registraNuovoConfiguratore(config, nuovoUsr, nuovaPwd);
                    if (configAggiornato == null) {
                        System.out.println("Attenzione: lo username '" + nuovoUsr + "' è già in uso o riservato. Scegline un altro.");
                    } else {
                        config = configAggiornato;
                        registrato = true;
                        System.out.println("Credenziali personali registrate con successo!");
                        salvaDati(facade);
                    }
                }
            }

            MenuConfiguratore menuConfig = new MenuConfiguratore(facade, config);
            if (!facade.struttura().isCampiBaseFissati()) {
                menuConfig.eseguiCaricamentoCampiBaseAutomatico();
            }
            menuConfig.esegui();

        } else if (utenteLoggato instanceof Fruitore) {
            MenuFruitore menuFruitore = new MenuFruitore(facade, (Fruitore) utenteLoggato);
            menuFruitore.esegui();
        }
    }

    private static void registraNuovoFruitore(SistemaIniziativeFacade facade) {
        System.out.println("\n--- REGISTRAZIONE NUOVO FRUITORE ---");
        String username = InputDati.leggiStringaNonVuota("Username desiderato: ");
        if (facade.autenticazione().esisteUsername(username)) {
            System.out.println("Errore: Lo username '" + username + "' è già utilizzato.");
            return;
        }

        String password = InputDati.leggiStringaNonVuota("Password desiderata: ");
        Fruitore f = facade.autenticazione().registraFruitore(username, password);
        if (f != null) {
            System.out.println("\n[SUCCESSO] Registrazione completata! Benvenuto, " + f.getUsername() + ".");
            salvaDati(facade);
            new MenuFruitore(facade, f).esegui();
        } else {
            System.out.println("Errore durante la registrazione del fruitore.");
        }
    }

    private static void salvaDati(SistemaIniziativeFacade facade) {
        try {
            facade.salvaDati();
        } catch (PersistenzaException e) {
            System.out.println("Avviso: Impossibile salvare i dati: " + e.getMessage());
        }
    }
}
