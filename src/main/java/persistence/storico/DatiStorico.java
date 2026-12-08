/**
 * @file DatiStorico.java
 * @brief Contiene i dati copiati per una voce dello storico.
 *
 * @author Gruppo 22
 * @date 2026-12-07
 * @version 0.2
 */

package persistence.storico;

import model.domain.prenotazioni.Prenotazione;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * @brief Conserva una copia immutabile dei dati di una prenotazione.
 *
 * Raccoglie i valori relativi ad aula, docente, attività
 * ed eventuale ricorrenza, senza conservare riferimenti
 * agli oggetti correnti Aula, Docente e SeriePrenotazioni.
 *
 * Per una prenotazione singola tutti i campi della serie sono null.
 * Quando la serie è presente, la periodicità è settimanale.
 *
 * @invariant I dati non cambiano dopo la creazione.
 * @invariant I dati obbligatori di aula, docente e attività
 * rispettano i vincoli delle rispettive classi di origine.
 * @invariant Se idSerie è null, tutti gli altri campi
 * della serie sono null.
 * @invariant Se idSerie è presente, tutti i parametri
 * della ricorrenza sono presenti.
 *
 * @note Scheletro di progettazione: i commenti descrivono
 * il comportamento previsto dei metodi ancora da implementare.
 */
public final class DatiStorico {

    
    VA CORRETTO con i tipi DatiAulaStorico, DatiDocenteStorico, DatiAttivitaStorico, DatiSerieStorico
    
    // Dati dell'aula
    private final int codiceAula;
    private final String nomeAula;
    private final String edificioAula;
    private final int pianoAula;
    private final int capienzaAula;

    // Dati del docente
    private final String nomeDocente;
    private final String cognomeDocente;
    private final String emailDocente;

    // Dati dell'attività
    private final String tipoAttivita;
    private final String denominazioneAttivita;
    private final LocalDate data;
    private final LocalTime oraInizio;
    private final LocalTime oraFine;

    // Dati dell'eventuale serie
    private final Integer idSerie;
    private final DayOfWeek giornoSettimana;
    private final LocalDate dataInizioSerie;
    private final LocalDate dataFineSerie;
    private final LocalTime oraInizioSerie;
    private final LocalTime oraFineSerie;

    /**
     * @brief Copia i dati della prenotazione indicata.
     *
     * Legge i valori della prenotazione, dell'aula,
     * del docente e dell'eventuale serie.
     * Conserva soltanto copie dei valori necessari allo storico.
     *
     * @param[in] prenotazione Prenotazione da cui copiare i dati.
     *
     * @pre La prenotazione soddisfa le proprie invarianti.
     * @post Se la costruzione riesce, l'oggetto contiene
     * copie indipendenti e immutabili dei dati ricevuti.
     * @post Se la prenotazione è singola,
     * tutti i campi relativi alla serie sono null.
     * @post La prenotazione e gli oggetti originali
     * rimangono invariati.
     *
     * @throws IllegalArgumentException Se prenotazione è null.
     */
    public DatiStorico(Prenotazione prenotazione) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il codice dell'aula.
     * @return Il codice copiato dall'aula di origine.
     */
    public int getCodiceAula() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il nome storico dell'aula.
     * @return Il nome copiato alla registrazione.
     */
    public String getNomeAula() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'edificio storico dell'aula.
     * @return L'edificio copiato alla registrazione.
     */
    public String getEdificioAula() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il piano storico dell'aula.
     * @return Il piano copiato alla registrazione.
     */
    public int getPianoAula() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la capienza storica dell'aula.
     * @return Il numero di posti copiato alla registrazione.
     */
    public int getCapienzaAula() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il nome storico del docente.
     * @return Il nome copiato alla registrazione.
     */
    public String getNomeDocente() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il cognome storico del docente.
     * @return Il cognome copiato alla registrazione.
     */
    public String getCognomeDocente() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'e-mail storica del docente.
     * @return L'e-mail istituzionale copiata alla registrazione.
     */
    public String getEmailDocente() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il tipo di attività registrato.
     * @return Il tipo di attività copiato.
     */
    public String getTipoAttivita() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la denominazione dell'attività registrata.
     * @return La denominazione copiata.
     */
    public String getDenominazioneAttivita() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la data dell'attività.
     * @return La data prevista per la prenotazione di origine.
     */
    public LocalDate getData() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'ora di inizio dell'attività.
     * @return L'orario iniziale previsto.
     */
    public LocalTime getOraInizio() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'ora di fine dell'attività.
     * @return L'orario finale previsto.
     */
    public LocalTime getOraFine() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'identificativo dell'eventuale serie.
     * @return Il codice della serie,
     * oppure null per una prenotazione singola.
     */
    public Integer getIdSerie() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il giorno della ricorrenza settimanale.
     * @return Il giorno della settimana,
     * oppure null per una prenotazione singola.
     */
    public DayOfWeek getGiornoSettimana() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la data iniziale della serie.
     * @return La data iniziale inclusa,
     * oppure null per una prenotazione singola.
     */
    public LocalDate getDataInizioSerie() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la data finale della serie.
     * @return La data finale inclusa,
     * oppure null per una prenotazione singola.
     */
    public LocalDate getDataFineSerie() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'orario iniziale della ricorrenza.
     * @return L'orario iniziale della serie,
     * oppure null per una prenotazione singola.
     */
    public LocalTime getOraInizioSerie() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'orario finale della ricorrenza.
     * @return L'orario finale della serie,
     * oppure null per una prenotazione singola.
     */
    public LocalTime getOraFineSerie() {
        throw new UnsupportedOperationException("Da implementare");
    }
}