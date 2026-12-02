package it.unibs.ing.iniziative.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Definisce i metadati di un campo (Base, Comune o Specifico).
 * 
 * Invarianti di classe:
 * - Il nome non deve essere nullo né vuoto.
 * - Il tipo del campo non deve essere nullo.
 * - La descrizione non deve essere nulla (può essere stringa vuota).
 * 
 * @inv nome != null && !nome.trim().isEmpty()
 * @inv tipo != null
 * @inv descrizione != null
 */
public class Campo implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String nome;
    private String descrizione;
    private boolean obbligatorio;
    private final TipoCampo tipo;
    private final boolean immutabile;

    /**
     * Costruttore per creare un nuovo campo configurabile (Comune o Specifico).
     * 
     * @pre nome != null && !nome.trim().isEmpty()
     * @pre tipo != null
     * @post getNome().equals(nome.trim())
     * @post getTipo() == tipo
     * @post isObbligatorio() == obbligatorio
     * @post !isImmutabile()
     */
    public Campo(String nome, String descrizione, boolean obbligatorio, TipoCampo tipo) {
        this(nome, descrizione, obbligatorio, tipo, false);
    }

    /**
     * Costruttore completo con specifica dell'immutabilità (usato per Campi Base e copie difensive).
     * 
     * @pre nome != null && !nome.trim().isEmpty()
     * @pre tipo != null
     * @post getNome().equals(nome.trim())
     * @post getTipo() == tipo
     * @post isObbligatorio() == obbligatorio
     * @post isImmutabile() == immutabile
     */
    public Campo(String nome, String descrizione, boolean obbligatorio, TipoCampo tipo, boolean immutabile) {
        assert nome != null && !nome.trim().isEmpty() : "Precondizione violata: il nome del campo non può essere vuoto";
        assert tipo != null : "Precondizione violata: il tipo del campo non può essere nullo";

        this.nome = nome.trim();
        this.descrizione = (descrizione != null) ? descrizione.trim() : "";
        this.obbligatorio = obbligatorio;
        this.tipo = tipo;
        this.immutabile = immutabile;

        assert checkInvariant() : "Invariante di classe violato in Campo";
    }

    /**
     * Restituisce una copia immutabile di questo campo.
     */
    public Campo asImmutabile() {
        if (this.immutabile) {
            return this;
        }
        return new Campo(this.nome, this.descrizione, this.obbligatorio, this.tipo, true);
    }

    /**
     * Verifica l'invariante di classe.
     * @return true se l'invariante è rispettato, false altrimenti.
     */
    public boolean checkInvariant() {
        return nome != null && !nome.trim().isEmpty()
                && tipo != null
                && descrizione != null;
    }

    public String getNome() { 
        return nome; 
    }

    public String getDescrizione() { 
        return descrizione; 
    }

    public boolean isObbligatorio() { 
        return obbligatorio; 
    }

    public TipoCampo getTipo() { 
        return tipo; 
    }

    public boolean isImmutabile() {
        return immutabile;
    }

    /**
     * Modifica la descrizione del campo (non consentito sui campi immutabili).
     * 
     * @throws UnsupportedOperationException se il campo è immutabile
     * @post checkInvariant()
     */
    public void setDescrizione(String descrizione) {
        assert checkInvariant() : "Invariante violato prima di setDescrizione";
        if (this.immutabile) {
            throw new UnsupportedOperationException("Impossibile modificare un campo immutabile ('" + nome + "').");
        }
        this.descrizione = (descrizione != null) ? descrizione.trim() : "";
        assert checkInvariant() : "Invariante violato dopo setDescrizione";
    }

    /**
     * Modifica l'obbligatorietà del campo (non consentito sui campi immutabili).
     * 
     * @throws UnsupportedOperationException se il campo è immutabile
     * @post isObbligatorio() == obbligatorio
     * @post checkInvariant()
     */
    public void setObbligatorio(boolean obbligatorio) {
        assert checkInvariant() : "Invariante violato prima di setObbligatorio";
        if (this.immutabile) {
            throw new UnsupportedOperationException("Impossibile modificare l'obbligatorietà di un campo immutabile ('" + nome + "').");
        }
        this.obbligatorio = obbligatorio;
        assert isObbligatorio() == obbligatorio : "Postcondizione violata: obbligatorietà non aggiornata";
        assert checkInvariant() : "Invariante violato dopo setObbligatorio";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Campo campo = (Campo) o;
        return nome.equalsIgnoreCase(campo.nome);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nome.toLowerCase());
    }

    /**
     * Restituisce la rappresentazione sintetica del campo (Nome [Tipo, Obbligatorietà])
     * omettendo la descrizione/definizione.
     */
    public String toStringSenzaDescrizione() {
        return String.format("%s [%s, %s]",
                nome,
                tipo != null ? tipo.getDescrizione() : "N/D",
                obbligatorio ? "Obbligatorio" : "Facoltativo");
    }

    @Override
    public String toString() {
        return String.format("%s [%s, %s]%s",
                nome,
                tipo != null ? tipo.getDescrizione() : "N/D",
                obbligatorio ? "Obbligatorio" : "Facoltativo",
                (!descrizione.isEmpty() ? " - " + descrizione : ""));
    }
}
