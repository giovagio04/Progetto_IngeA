package it.unibs.ing.iniziative.model;

import java.io.Serializable;

/**
 * Interfaccia funzionale serializzabile per validare che il nome di un nuovo campo specifico
 * non entri in collisione con vincoli esterni alla singola categoria (es. campi base o comuni).
 * Mantiene il package model disaccoppiato dal layer storage.
 */
@FunctionalInterface
public interface ValidatoreNomeCampo extends Serializable {
    boolean isNomeOccupato(Categoria categoria, String nomeCampo);
}
