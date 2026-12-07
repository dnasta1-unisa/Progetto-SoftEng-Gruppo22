/**
 * @file SeriePrenotazioni.java
 * @brief Contiene la classe che rappresenta una serie
 * di prenotazioni ricorrenti settimanali.
 *
 * @author Gruppo 22
 * @date 2026-12-07
 * @version 0.2
 */

package group30.prenotazioneaule.model;

import java.io.Serializable;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * @brief Rappresenta i parametri di una ricorrenza settimanale.
 *
 * Conserva il codice della serie, il giorno della settimana,
 * il periodo e gli orari delle occorrenze.
 * Questi dati non sono modificabili dopo la creazione.
 *
 * Le singole occorrenze sono oggetti Prenotazione collegati
 * alla serie. La loro generazione è affidata
 * a PrenotazioneService.
 *
 * @invariant Il codice della serie è numerico e composto da sei cifre.
 * @invariant Giorno della settimana, date e orari non sono nulli.
 * @invariant Il giorno della settimana è compreso tra lunedì e venerdì.
 * @invariant La data iniziale non è successiva alla data finale.
 * @invariant L'intervallo occupa una o più fasce consecutive
 * di un'ora, comprese tra le 08:30 e le 18:30.
 *
 * @note Scheletro di progettazione: i commenti descrivono
 * il comportamento previsto dei metodi ancora da implementare.
 */
public class SeriePrenotazioni implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int idSerie;
    private final DayOfWeek giornoSettimana;
    private final LocalDate dataInizio;
    private final LocalDate dataFine;
    private final LocalTime oraInizio;
    private final LocalTime oraFine;

    /**
     * @brief Crea una serie con i parametri indicati.
     *
     * @param[in] idSerie Codice numerico a sei cifre
     * già assegnato dall'archivio.
     * @param[in] giornoSettimana Giorno della ricorrenza,
     * compreso tra lunedì e venerdì.
     * @param[in] dataInizio Data iniziale del periodo, inclusa.
     * @param[in] dataFine Data finale del periodo, inclusa.
     * @param[in] oraInizio Ora di inizio delle occorrenze.
     * @param[in] oraFine Ora di fine delle occorrenze.
     *
     * @pre Il codice è stato assegnato dall'archivio
     * ed è univoco.
     * @post Se la costruzione riesce, la serie contiene
     * i parametri ricevuti e rispetta le invarianti della classe.
     *
     * @throws IllegalArgumentException Se il codice non rispetta
     * il formato previsto oppure i parametri temporali
     * sono nulli o non validi.
     */
    public SeriePrenotazioni(int idSerie, DayOfWeek giornoSettimana,
                             LocalDate dataInizio, LocalDate dataFine,
                             LocalTime oraInizio, LocalTime oraFine) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il codice identificativo della serie.
     * @return Il codice numerico a sei cifre.
     */
    public int getIdSerie() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il giorno della ricorrenza settimanale.
     * @return Il giorno della settimana della serie.
     */
    public DayOfWeek getGiornoSettimana() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'inizio del periodo della serie.
     * @return La data iniziale, inclusa nel periodo.
     */
    public LocalDate getDataInizio() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la fine del periodo della serie.
     * @return La data finale, inclusa nel periodo.
     */
    public LocalDate getDataFine() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'orario iniziale della ricorrenza.
     * @return L'ora di inizio delle occorrenze.
     */
    public LocalTime getOraInizio() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'orario finale della ricorrenza.
     * @return L'ora di fine delle occorrenze.
     */
    public LocalTime getOraFine() {
        throw new UnsupportedOperationException("Da implementare");
    }
}