package it.unibs.ing.iniziative.controller;

import it.unibs.ing.iniziative.model.Configuratore;
import it.unibs.ing.iniziative.model.Fruitore;
import it.unibs.ing.iniziative.model.Utente;
import it.unibs.ing.iniziative.storage.DatiSistema;

/**
 * Use-Case Controller dedicato ad autenticazione e gestione credenziali/utenze
 * (GRASP - Controller & High Cohesion, SOLID - SRP, Refactoring: Extract Class da ConfigurazioneController).
 */
public class AutenticazioneController {

    private final DatiSistema dati;

    public AutenticazioneController(DatiSistema dati) {
        assert dati != null : "Precondizione violata: dati non può essere nullo";
        this.dati = dati;
    }

    public Utente login(String username, String password) {
        if (username == null || password == null) return null;
        return dati.getGestoreUtenti().login(username, password);
    }

    public boolean esisteUsername(String username) {
        return dati.getGestoreUtenti().esisteUsername(username);
    }

    public Configuratore registraNuovoConfiguratore(Configuratore utenteCorrente, String nuovoUsername, String nuovaPassword) {
        if (utenteCorrente == null || nuovoUsername == null || nuovaPassword == null) return null;
        return dati.getGestoreUtenti().cambiaCredenziali(utenteCorrente, nuovoUsername, nuovaPassword);
    }

    public Fruitore registraFruitore(String username, String password) {
        return dati.getGestoreUtenti().registraFruitore(username, password);
    }

    public Fruitore getFruitore(String username) {
        return dati.getGestoreUtenti().getFruitore(username);
    }
}
