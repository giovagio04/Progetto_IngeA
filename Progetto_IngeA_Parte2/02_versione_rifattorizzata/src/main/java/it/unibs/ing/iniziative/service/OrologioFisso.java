package it.unibs.ing.iniziative.service;

import java.time.LocalDate;

/**
 * Implementazione controllabile di {@link OrologioSistema} per test deterministici
 * di scadenze, conferme, annullamenti, conclusioni e ritiri.
 */
public class OrologioFisso implements OrologioSistema {
    private LocalDate data;

    public OrologioFisso(LocalDate dataIniziale) {
        assert dataIniziale != null : "Precondizione violata: la data iniziale non può essere nulla";
        this.data = dataIniziale;
    }

    @Override
    public LocalDate dataCorrente() {
        return data;
    }

    public void impostaData(LocalDate nuovaData) {
        assert nuovaData != null : "Precondizione violata: la nuova data non può essere nulla";
        this.data = nuovaData;
    }

    public void avanzaGiorni(long giorni) {
        this.data = this.data.plusDays(giorni);
    }
}
