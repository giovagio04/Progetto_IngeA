package it.unibs.ing.iniziative.service;

import java.time.LocalDate;

/**
 * Implementazione di produzione di {@link OrologioSistema} basata sull'orologio di sistema.
 */
public class OrologioReale implements OrologioSistema {
    @Override
    public LocalDate dataCorrente() {
        return LocalDate.now();
    }
}
