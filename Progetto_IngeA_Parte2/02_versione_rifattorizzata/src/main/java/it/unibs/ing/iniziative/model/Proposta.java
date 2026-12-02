package it.unibs.ing.iniziative.model;

import it.unibs.ing.iniziative.model.observer.EventoProposta;
import it.unibs.ing.iniziative.model.observer.OsservabileProposta;
import it.unibs.ing.iniziative.model.observer.OsservatoreProposta;
import it.unibs.ing.iniziative.model.stato.*;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * Rappresenta una proposta di iniziativa (Versione Rifattorizzata - Parte II).
 *
 * Pattern applicati:
 * - GoF State: delega il comportamento dipendente dallo stato a {@link StatoPropostaBehavior};
 * - GoF Observer (ConcreteSubject): notifica automaticamente gli {@link OsservatoreProposta}
 *   (es. {@link Fruitore}) ad ogni transizione verso CONFERMATA, ANNULLATA o RITIRATA;
 * - Separazione Modello-Vista: nessuna formattazione di presentazione (schede spostate in ui.view).
 */
public class Proposta implements Serializable, OsservabileProposta {
    private static final long serialVersionUID = 2L;

    public static final String CAMPO_TITOLO = RuoloCampoBase.TITOLO.getEtichetta();
    public static final String CAMPO_PARTECIPANTI = RuoloCampoBase.NUMERO_PARTECIPANTI.getEtichetta();
    public static final String CAMPO_TERMINE_ISCRIZIONE = RuoloCampoBase.TERMINE_ISCRIZIONE.getEtichetta();
    public static final String CAMPO_LUOGO = RuoloCampoBase.LUOGO.getEtichetta();
    public static final String CAMPO_DATA = RuoloCampoBase.DATA.getEtichetta();
    public static final String CAMPO_ORA = RuoloCampoBase.ORA.getEtichetta();
    public static final String CAMPO_QUOTA = RuoloCampoBase.QUOTA_INDIVIDUALE.getEtichetta();
    public static final String CAMPO_DATA_CONCLUSIVA = RuoloCampoBase.DATA_CONCLUSIVA.getEtichetta();

    public static final int GIORNI_MINIMI_PREAVVISO = 2;

    private final Categoria categoria;
    private final Map<String, ValoreCampo> valori;
    private final Configuratore autore;
    private StatoPropostaBehavior statoCorrente;
    private LocalDate dataPubblicazione;
    private final List<String> usernameAderenti;
    private final List<TransizioneStato> cronologiaStati;
    private final List<OsservatoreProposta> osservatori;

    public Proposta(Categoria categoria, Configuratore autore) {
        assert categoria != null : "Precondizione violata: la categoria non può essere nulla";
        assert autore != null : "Precondizione violata: l'autore non può essere nullo";

        this.categoria = categoria;
        this.autore = autore;
        this.valori = new LinkedHashMap<>();
        this.statoCorrente = StatoIncompleta.getInstance();
        this.dataPubblicazione = null;
        this.usernameAderenti = new ArrayList<>();
        this.cronologiaStati = new ArrayList<>();
        this.osservatori = new ArrayList<>();

        assert checkInvariant() : "Invariante violato al termine del costruttore Proposta";
    }

    public boolean checkInvariant() {
        if (categoria == null || !categoria.checkInvariant()) return false;
        if (autore == null || !autore.checkInvariant()) return false;
        if (valori == null || statoCorrente == null || usernameAderenti == null
                || cronologiaStati == null || osservatori == null) return false;

        boolean pubblicata = statoCorrente.isPubblicata();
        if (pubblicata != (dataPubblicazione != null)) return false;

        for (ValoreCampo vc : valori.values()) {
            if (vc == null || !vc.checkInvariant()) return false;
        }
        for (TransizioneStato ts : cronologiaStati) {
            if (ts == null || !ts.checkInvariant()) return false;
        }
        Set<String> aderentiVisti = new HashSet<>();
        for (String u : usernameAderenti) {
            if (u == null || u.trim().isEmpty() || !aderentiVisti.add(u.trim().toLowerCase())) {
                return false;
            }
        }
        if (pubblicata) {
            Integer max = getNumeroPartecipanti();
            if (max == null || max <= 0 || usernameAderenti.size() > max) return false;
            if (cronologiaStati.isEmpty() || cronologiaStati.get(cronologiaStati.size() - 1).getStato() != getStato()) {
                return false;
            }
        } else if (getStato() == StatoProposta.INCOMPLETA && !cronologiaStati.isEmpty()) {
            return false;
        }
        return true;
    }

    // --- Accesso dati di dominio ---

    public Categoria getCategoria() { return categoria; }
    public Configuratore getAutore() { return autore; }
    public StatoProposta getStato() { return statoCorrente.getTipo(); }
    public StatoPropostaBehavior getStatoBehavior() { return statoCorrente; }
    public LocalDate getDataPubblicazione() { return dataPubblicazione; }
    public Map<String, ValoreCampo> getValori() { return Collections.unmodifiableMap(valori); }
    public List<String> getUsernameAderenti() { return Collections.unmodifiableList(usernameAderenti); }
    public int getNumeroAderenti() { return usernameAderenti.size(); }
    public List<TransizioneStato> getCronologiaStati() { return Collections.unmodifiableList(cronologiaStati); }
    public List<OsservatoreProposta> getOsservatori() { return Collections.unmodifiableList(osservatori); }

    public void assegnaValore(Campo campo, Object valore) {
        assert checkInvariant() : "Invariante violato prima di assegnaValore";
        if (campo != null && statoCorrente.permetteModificaValori()) {
            valori.put(campo.getNome().toLowerCase(), new ValoreCampo(campo, valore));
        }
        assert checkInvariant() : "Invariante violato dopo assegnaValore";
    }

    public ValoreCampo getValoreCampo(String nomeCampo) {
        if (nomeCampo == null) return null;
        return valori.get(nomeCampo.trim().toLowerCase());
    }

    public String getTitolo() {
        ValoreCampo vc = getValoreCampo(CAMPO_TITOLO);
        return vc != null ? vc.asString() : null;
    }

    public Integer getNumeroPartecipanti() {
        ValoreCampo vc = getValoreCampo(CAMPO_PARTECIPANTI);
        return vc != null ? vc.asInteger() : null;
    }

    public LocalDate getTermineIscrizione() {
        ValoreCampo vc = getValoreCampo(CAMPO_TERMINE_ISCRIZIONE);
        return vc != null ? vc.asLocalDate() : null;
    }

    public String getLuogo() {
        ValoreCampo vc = getValoreCampo(CAMPO_LUOGO);
        return vc != null ? vc.asString() : null;
    }

    public LocalDate getDataInizio() {
        ValoreCampo vc = getValoreCampo(CAMPO_DATA);
        return vc != null ? vc.asLocalDate() : null;
    }

    public LocalTime getOra() {
        ValoreCampo vc = getValoreCampo(CAMPO_ORA);
        return vc != null ? vc.asLocalTime() : null;
    }

    public Double getQuotaIndividuale() {
        ValoreCampo vc = getValoreCampo(CAMPO_QUOTA);
        return vc != null ? vc.asDouble() : null;
    }

    public LocalDate getDataConclusiva() {
        ValoreCampo vc = getValoreCampo(CAMPO_DATA_CONCLUSIVA);
        return vc != null ? vc.asLocalDate() : null;
    }

    public boolean isAlCompleto() {
        Integer partecipanti = getNumeroPartecipanti();
        return partecipanti != null && usernameAderenti.size() >= partecipanti;
    }

    public int getPostiRimanenti() {
        Integer partecipanti = getNumeroPartecipanti();
        if (partecipanti == null) return 0;
        return Math.max(0, partecipanti - usernameAderenti.size());
    }

    public boolean isIscritto(String usernameFruitore) {
        if (usernameFruitore == null) return false;
        return usernameAderenti.stream().anyMatch(u -> u.equalsIgnoreCase(usernameFruitore.trim()));
    }

    // --- Operazioni delegate al pattern GoF State ---

    public List<String> validaVincoli(LocalDate dataRiferimento, List<Campo> campiAttesi) {
        assert checkInvariant() : "Invariante violato prima di validaVincoli";
        List<String> errori = statoCorrente.validaVincoli(this, dataRiferimento, campiAttesi);
        assert checkInvariant() : "Invariante violato dopo validaVincoli";
        return errori;
    }

    public boolean pubblicaInBacheca(LocalDate dataPubb) {
        assert checkInvariant() : "Invariante violato prima di pubblicaInBacheca";
        boolean ok = statoCorrente.pubblicaInBacheca(this, dataPubb);
        assert checkInvariant() : "Invariante violato dopo pubblicaInBacheca";
        return ok;
    }

    public String iscriviFruitore(String usernameFruitore, LocalDate dataCorrente) {
        assert checkInvariant() : "Invariante violato prima di iscriviFruitore";
        String errore = statoCorrente.iscriviFruitore(this, usernameFruitore, dataCorrente);
        assert checkInvariant() : "Invariante violato dopo iscriviFruitore";
        return errore;
    }

    public String disdiciFruitore(String usernameFruitore, LocalDate dataCorrente) {
        assert checkInvariant() : "Invariante violato prima di disdiciFruitore";
        String errore = statoCorrente.disdiciFruitore(this, usernameFruitore, dataCorrente);
        assert checkInvariant() : "Invariante violato dopo disdiciFruitore";
        return errore;
    }

    public boolean isRitirabile(LocalDate dataRiferimento) {
        return statoCorrente.isRitirabile(this, dataRiferimento);
    }

    public boolean conferma(LocalDate data) {
        assert checkInvariant() : "Invariante violato prima di conferma";
        boolean ok = statoCorrente.conferma(this, data);
        assert checkInvariant() : "Invariante violato dopo conferma";
        return ok;
    }

    public boolean annulla(LocalDate data) {
        assert checkInvariant() : "Invariante violato prima di annulla";
        boolean ok = statoCorrente.annulla(this, data);
        assert checkInvariant() : "Invariante violato dopo annulla";
        return ok;
    }

    public boolean concludi(LocalDate data) {
        assert checkInvariant() : "Invariante violato prima di concludi";
        boolean ok = statoCorrente.concludi(this, data);
        assert checkInvariant() : "Invariante violato dopo concludi";
        return ok;
    }

    public boolean ritira(LocalDate data, String motivazione) {
        assert checkInvariant() : "Invariante violato prima di ritira";
        boolean ok = statoCorrente.ritira(this, data, motivazione);
        assert checkInvariant() : "Invariante violato dopo ritira";
        return ok;
    }

    public boolean ritira(LocalDate data) {
        return ritira(data, "");
    }

    // --- Implementazione GoF Observer (Subject) ---

    @Override
    public void aggiungiOsservatore(OsservatoreProposta osservatore) {
        if (osservatore != null && !osservatori.contains(osservatore)) {
            osservatori.add(osservatore);
        }
    }

    @Override
    public void rimuoviOsservatore(OsservatoreProposta osservatore) {
        if (osservatore != null) {
            osservatori.remove(osservatore);
        }
    }

    @Override
    public void notificaOsservatori(EventoProposta evento) {
        if (evento == null) return;
        for (OsservatoreProposta obs : new ArrayList<>(osservatori)) {
            obs.aggiorna(evento);
        }
    }

    // --- Hook controllati richiamati dagli stati concreti (package model.stato) ---

    public List<String> verificaVincoliInterni(LocalDate dataRiferimento, List<Campo> campiAttesi) {
        List<String> errori = new ArrayList<>();
        if (campiAttesi != null) {
            for (Campo c : campiAttesi) {
                if (c.isObbligatorio()) {
                    ValoreCampo vc = getValoreCampo(c.getNome());
                    if (vc == null || !vc.isCompilato()) {
                        errori.add("Il campo obbligatorio '" + c.getNome() + "' non è stato compilato.");
                    }
                }
            }
        }
        String titolo = getTitolo();
        if (titolo == null || titolo.trim().isEmpty()) {
            errori.add("Il campo 'Titolo' è obbligatorio e non può essere vuoto.");
        }
        String luogo = getLuogo();
        if (luogo == null || luogo.trim().isEmpty()) {
            errori.add("Il campo 'Luogo' è obbligatorio e non può essere vuoto.");
        }
        if (getOra() == null) {
            errori.add("Il campo 'Ora' deve contenere un orario valido (hh:mm).");
        }
        Integer partecipanti = getNumeroPartecipanti();
        if (partecipanti == null || partecipanti <= 0) {
            errori.add("Il numero di partecipanti deve essere un intero positivo (> 0).");
        }
        Double quota = getQuotaIndividuale();
        if (quota == null || quota < 0.0) {
            errori.add("La quota individuale non può essere negativa (può essere nulla).");
        }
        LocalDate termineIscrizione = getTermineIscrizione();
        if (termineIscrizione == null) {
            errori.add("La data 'Termine ultimo di iscrizione' è obbligatoria.");
        } else if (!termineIscrizione.isAfter(dataRiferimento)) {
            errori.add("Il 'Termine ultimo di iscrizione' (" + termineIscrizione.format(ValoreCampo.FORMATTER_DATA)
                    + ") deve essere successivo alla data corrente (" + dataRiferimento.format(ValoreCampo.FORMATTER_DATA) + ").");
        }
        LocalDate dataInizio = getDataInizio();
        if (dataInizio == null) {
            errori.add("La 'Data' di svolgimento è obbligatoria.");
        } else if (termineIscrizione != null) {
            long giorniDiDifferenza = ChronoUnit.DAYS.between(termineIscrizione, dataInizio);
            if (giorniDiDifferenza < GIORNI_MINIMI_PREAVVISO) {
                errori.add("La 'Data' di svolgimento (" + dataInizio.format(ValoreCampo.FORMATTER_DATA)
                        + ") deve essere successiva di almeno " + GIORNI_MINIMI_PREAVVISO
                        + " giorni rispetto al termine di iscrizione (" + termineIscrizione.format(ValoreCampo.FORMATTER_DATA)
                        + "). Trovati giorni di scarto: " + giorniDiDifferenza + ".");
            }
        }
        LocalDate dataFine = getDataConclusiva();
        if (dataFine == null) {
            errori.add("La 'Data conclusiva' è obbligatoria.");
        } else if (dataInizio != null && dataFine.isBefore(dataInizio)) {
            errori.add("La 'Data conclusiva' (" + dataFine.format(ValoreCampo.FORMATTER_DATA)
                    + ") non può essere precedente alla data di inizio (" + dataInizio.format(ValoreCampo.FORMATTER_DATA) + ").");
        }
        return errori;
    }

    public void transizionaAIncompleta() {
        this.statoCorrente = StatoIncompleta.getInstance();
        this.cronologiaStati.clear();
    }

    public void transizionaAValida(LocalDate data) {
        this.statoCorrente = StatoValida.getInstance();
        this.cronologiaStati.clear();
        this.cronologiaStati.add(new TransizioneStato(StatoProposta.VALIDA, data));
    }

    public void transizionaAAperta(LocalDate dataPubb) {
        this.statoCorrente = StatoAperta.getInstance();
        this.dataPubblicazione = dataPubb;
        this.cronologiaStati.add(new TransizioneStato(StatoProposta.APERTA, dataPubb));
    }

    public void transizionaAConfermata(LocalDate data) {
        this.statoCorrente = StatoConfermata.getInstance();
        this.cronologiaStati.add(new TransizioneStato(StatoProposta.CONFERMATA, data));
        notificaOsservatori(new EventoProposta(this, StatoProposta.CONFERMATA, data, ""));
    }

    public void transizionaAAnnullata(LocalDate data) {
        this.statoCorrente = StatoAnnullata.getInstance();
        this.cronologiaStati.add(new TransizioneStato(StatoProposta.ANNULLATA, data));
        notificaOsservatori(new EventoProposta(this, StatoProposta.ANNULLATA, data, ""));
    }

    public void transizionaAConclusa(LocalDate data) {
        this.statoCorrente = StatoConclusa.getInstance();
        this.cronologiaStati.add(new TransizioneStato(StatoProposta.CONCLUSA, data));
    }

    public void transizionaARitirata(LocalDate data, String motivazione) {
        this.statoCorrente = StatoRitirata.getInstance();
        this.cronologiaStati.add(new TransizioneStato(StatoProposta.RITIRATA, data));
        notificaOsservatori(new EventoProposta(this, StatoProposta.RITIRATA, data, motivazione));
    }

    public void registraAderenteInterno(String username) {
        this.usernameAderenti.add(username);
    }

    public void rimuoviAderenteInterno(String username) {
        this.usernameAderenti.removeIf(u -> u.equalsIgnoreCase(username));
    }
}
