package it.unibs.ing.iniziative.model.stato;

import it.unibs.ing.iniziative.model.Campo;
import it.unibs.ing.iniziative.model.Proposta;
import it.unibs.ing.iniziative.model.StatoProposta;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

/**
 * Interfaccia State del pattern GoF State per il ciclo di vita di {@link Proposta}.
 * Incapsula il comportamento dipendente dallo stato corrente eliminando i controlli
 * condizionali ripetuti (Replace Conditional with Polymorphism, OCP, GRASP Polymorphism).
 */
public interface StatoPropostaBehavior extends Serializable {

    StatoProposta getTipo();

    boolean isPubblicata();

    boolean permetteModificaValori();

    List<String> validaVincoli(Proposta ctx, LocalDate dataRiferimento, List<Campo> campiAttesi);

    boolean pubblicaInBacheca(Proposta ctx, LocalDate dataPubblicazione);

    String iscriviFruitore(Proposta ctx, String usernameFruitore, LocalDate dataCorrente);

    String disdiciFruitore(Proposta ctx, String usernameFruitore, LocalDate dataCorrente);

    boolean isRitirabile(Proposta ctx, LocalDate dataRiferimento);

    boolean conferma(Proposta ctx, LocalDate data);

    boolean annulla(Proposta ctx, LocalDate data);

    boolean concludi(Proposta ctx, LocalDate data);

    boolean ritira(Proposta ctx, LocalDate data, String motivazione);
}
