package it.unibs.ing.iniziative.service;

import java.time.LocalDate;

/**
 * Astrazione per il recupero della data corrente (SOLID - DIP).
 * Consente al codice di produzione di usare {@link OrologioReale} e ai test
 * automatici (JUnit) di iniettare {@link OrologioFisso} per simulare scadenze
 * e transizioni temporali in modo deterministico.
 */
public interface OrologioSistema {
    LocalDate dataCorrente();
}
