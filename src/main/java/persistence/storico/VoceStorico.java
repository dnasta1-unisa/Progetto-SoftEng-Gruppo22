/**
 * @file VoceStorico.java
 * @brief Contiene la classe che rappresenta una voce dello storico.
 *
 * @author Gruppo 22
 * @date 2026-12-07
 * @version 0.3
 */

package persistence.storico;

import model.domain.aule.Aula;
import model.domain.docenti.Docente;
import model.domain.prenotazioni.Prenotazione;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Optional;

/**
 * @brief Rappresenta una registrazione immutabile nello storico.
 *
 * Conserva l'identificativo della prenotazione, l'istante di registrazione
 * e copie indipendenti dei dati di aula, docente, attività ed eventuale serie.
 *
 * Le informazioni rimangono leggibili anche dopo
 * la modifica o l'eliminazione delle anagrafiche originali.
 *
 * Il salvataggio nel file CSV è affidato a PersistenzaStoricoCSV.
 *
 * @invariant I dati della voce non cambiano dopo la creazione.
 * @invariant L'istante di registrazione non è null.
 * @invariant Le copie di aula, docente e attività sono valorizzate e immutabili.
 * @invariant datiSerie è valorizzato ed è vuoto per una prenotazione singola.
 */
public final class VoceStorico {

    private final long idPrenotazione;
    private final LocalDateTime istanteRegistrazione;
    private final DatiAulaStorico datiAula;
    private final DatiDocenteStorico datiDocente;
    private final DatiAttivitaStorico datiAttivita;
    private final Optional<DatiSerieStorico> datiSerie;

    /**
     * @brief Crea una voce storica dalla prenotazione indicata.
     *
     * Copia i valori disponibili al momento della registrazione nelle
     * strutture storiche annidate, senza conservare riferimenti agli
     * oggetti correnti Aula, Docente e SeriePrenotazioni.
     *
     * @param[in] prenotazione Prenotazione da registrare nello storico.
     * @param[in] istanteRegistrazione Data e ora di creazione della voce.
     *
     * @pre Il servizio ha verificato che la prenotazione sia
     * iniziata nell'istante di registrazione.
     * @post Se la costruzione riesce, la voce conserva
     * l'identificativo della prenotazione, l'istante ricevuto
     * e una copia indipendente dei dati richiesti da RF13.2.
     * @post La prenotazione e le anagrafiche originali
     * rimangono invariate.
     *
     * @throws IllegalArgumentException Se prenotazione
     * oppure istanteRegistrazione è null.
     */
    public VoceStorico(Prenotazione prenotazione,
                       LocalDateTime istanteRegistrazione) {
        if (prenotazione == null || istanteRegistrazione == null) {
            throw new IllegalArgumentException("Prenotazione e istante sono obbligatori.");
        }
        this.idPrenotazione = prenotazione.getIdPrenotazione();
        this.istanteRegistrazione = istanteRegistrazione;

        Aula aula = prenotazione.getAula();
        this.datiAula = new DatiAulaStorico(aula.getCodice(), aula.getNome(),
                aula.getEdificio(), aula.getPiano(), aula.getCapienza());

        Docente docente = prenotazione.getDocente();
        this.datiDocente = new DatiDocenteStorico(docente.getEmail(),
                docente.getNome(), docente.getCognome());

        this.datiAttivita = new DatiAttivitaStorico(prenotazione.getTipoAttivita(),
                prenotazione.getDenominazioneAttivita(), prenotazione.getData(),
                prenotazione.getOraInizio(), prenotazione.getOraFine());

        this.datiSerie = prenotazione.getSerie().map(serie -> new DatiSerieStorico(
                serie.getIdSerie(), serie.getGiornoSettimana(), serie.getDataInizio(),
                serie.getDataFine(), serie.getOraInizio(), serie.getOraFine()));
    }

    /**
     * @brief Restituisce l'identificativo della prenotazione di origine.
     * @return L'identificativo della prenotazione registrata.
     */
    public long getIdPrenotazione() {
        return idPrenotazione;
    }

    /**
     * @brief Restituisce l'istante di registrazione della voce.
     * @return La data e l'ora di creazione della voce storica.
     */
    public LocalDateTime getIstanteRegistrazione() {
        return istanteRegistrazione;
    }

    /** @return Copia storica dei dati dell'aula. */
    public DatiAulaStorico getDatiAula() {
        return datiAula;
    }

    /** @return Copia storica dei dati del docente. */
    public DatiDocenteStorico getDatiDocente() {
        return datiDocente;
    }

    /** @return Copia storica dei dati dell'attività. */
    public DatiAttivitaStorico getDatiAttivita() {
        return datiAttivita;
    }

    /** @return Copia dei parametri della serie, oppure un Optional vuoto. */
    public Optional<DatiSerieStorico> getDatiSerie() {
        return datiSerie;
    }

    /** @brief Conserva una copia immutabile dei dati dell'aula. */
    public static final class DatiAulaStorico {

        private final int codice;
        private final String nome;
        private final String edificio;
        private final int piano;
        private final int capienza;

        /**
         * @brief Acquisisce i valori dell'aula al momento della registrazione.
         * @param[in] codice Codice dell'aula.
         * @param[in] nome Nome dell'aula.
         * @param[in] edificio Edificio di appartenenza.
         * @param[in] piano Piano dell'aula.
         * @param[in] capienza Numero di posti.
         */
        public DatiAulaStorico(int codice, String nome, String edificio,
                              int piano, int capienza) {
            this.codice = codice;
            this.nome = nome;
            this.edificio = edificio;
            this.piano = piano;
            this.capienza = capienza;
        }

        /** @return Codice dell'aula. */
        public int getCodice() {
            return codice;
        }

        /** @return Nome dell'aula. */
        public String getNome() {
            return nome;
        }

        /** @return Edificio dell'aula. */
        public String getEdificio() {
            return edificio;
        }

        /** @return Piano dell'aula. */
        public int getPiano() {
            return piano;
        }

        /** @return Capienza dell'aula. */
        public int getCapienza() {
            return capienza;
        }
    }

    /** @brief Conserva una copia immutabile dei dati del docente. */
    public static final class DatiDocenteStorico {

        private final String email;
        private final String nome;
        private final String cognome;

        /**
         * @brief Acquisisce i valori del docente al momento della registrazione.
         * @param[in] email E-mail istituzionale.
         * @param[in] nome Nome del docente.
         * @param[in] cognome Cognome del docente.
         */
        public DatiDocenteStorico(String email, String nome, String cognome) {
            this.email = email;
            this.nome = nome;
            this.cognome = cognome;
        }

        /** @return E-mail istituzionale del docente. */
        public String getEmail() {
            return email;
        }

        /** @return Nome del docente. */
        public String getNome() {
            return nome;
        }

        /** @return Cognome del docente. */
        public String getCognome() {
            return cognome;
        }
    }

    /** @brief Conserva una copia immutabile dell'attività e dell'intervallo previsto. */
    public static final class DatiAttivitaStorico {

        private final String tipoAttivita;
        private final String denominazioneAttivita;
        private final LocalDate data;
        private final LocalTime oraInizio;
        private final LocalTime oraFine;

        /**
         * @brief Acquisisce i dati dell'attività al momento della registrazione.
         * @param[in] tipoAttivita Tipo dell'attività.
         * @param[in] denominazioneAttivita Denominazione dell'attività.
         * @param[in] data Data prevista.
         * @param[in] oraInizio Ora di inizio prevista.
         * @param[in] oraFine Ora di fine prevista.
         */
        public DatiAttivitaStorico(String tipoAttivita, String denominazioneAttivita,
                                  LocalDate data, LocalTime oraInizio, LocalTime oraFine) {
            this.tipoAttivita = tipoAttivita;
            this.denominazioneAttivita = denominazioneAttivita;
            this.data = data;
            this.oraInizio = oraInizio;
            this.oraFine = oraFine;
        }

        /** @return Tipo dell'attività. */
        public String getTipoAttivita() {
            return tipoAttivita;
        }

        /** @return Denominazione dell'attività. */
        public String getDenominazioneAttivita() {
            return denominazioneAttivita;
        }

        /** @return Data prevista dell'attività. */
        public LocalDate getData() {
            return data;
        }

        /** @return Ora di inizio prevista. */
        public LocalTime getOraInizio() {
            return oraInizio;
        }

        /** @return Ora di fine prevista. */
        public LocalTime getOraFine() {
            return oraFine;
        }
    }

    /** @brief Conserva una copia immutabile dei parametri della serie settimanale. */
    public static final class DatiSerieStorico {

        private final int idSerie;
        private final DayOfWeek giornoSettimana;
        private final LocalDate dataInizio;
        private final LocalDate dataFine;
        private final LocalTime oraInizio;
        private final LocalTime oraFine;

        /**
         * @brief Acquisisce i parametri della serie al momento della registrazione.
         * @param[in] idSerie Identificativo della serie.
         * @param[in] giornoSettimana Giorno della ricorrenza settimanale.
         * @param[in] dataInizio Data iniziale del periodo.
         * @param[in] dataFine Data finale del periodo.
         * @param[in] oraInizio Ora di inizio prevista per la serie.
         * @param[in] oraFine Ora di fine prevista per la serie.
         */
        public DatiSerieStorico(int idSerie, DayOfWeek giornoSettimana,
                               LocalDate dataInizio, LocalDate dataFine,
                               LocalTime oraInizio, LocalTime oraFine) {
            this.idSerie = idSerie;
            this.giornoSettimana = giornoSettimana;
            this.dataInizio = dataInizio;
            this.dataFine = dataFine;
            this.oraInizio = oraInizio;
            this.oraFine = oraFine;
        }

        /** @return Identificativo della serie. */
        public int getIdSerie() {
            return idSerie;
        }

        /** @return Giorno della ricorrenza settimanale. */
        public DayOfWeek getGiornoSettimana() {
            return giornoSettimana;
        }

        /** @return Data iniziale del periodo della serie. */
        public LocalDate getDataInizio() {
            return dataInizio;
        }

        /** @return Data finale del periodo della serie. */
        public LocalDate getDataFine() {
            return dataFine;
        }

        /** @return Ora di inizio prevista per la serie. */
        public LocalTime getOraInizio() {
            return oraInizio;
        }

        /** @return Ora di fine prevista per la serie. */
        public LocalTime getOraFine() {
            return oraFine;
        }
    }
}