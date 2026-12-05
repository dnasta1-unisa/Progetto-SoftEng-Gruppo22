/**
 * @file SeriePrenotazioni.java
 * @brief Contiene i parametri di una ricorrenza settimanale.
 *
 * @author Group22
 * @date 2026-12-05
 * @version 0.1
 */

package group30.prenotazioneaule.model;

import java.io.Serializable;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * @brief Identifica una serie di prenotazioni ricorrenti settimanali.
 *
 * Conserva il codice della serie, il giorno della settimana,
 * il periodo e gli orari comuni alla ricorrenza.
 *
 * @invariant I parametri della serie non cambiano.
 * @invariant Il codice della serie è numerico e composto da sei cifre.
 * @invariant La data iniziale non è successiva alla data finale.
 * @invariant L'ora di fine è successiva all'ora di inizio.
 *
 * La generazione delle date delle occorrenze è affidata
 * a PrenotazioneService.
 *
 * @note Scheletro di progettazione: costruttore e metodi sono
 * ancora da implementare. I commenti descrivono il comportamento previsto.
 */
public class SeriePrenotazioni implements Serializable {

    //private static final long serialVersionUID = 1L;   STESSA COSA IN DOCENTE 

    private final int idSerie;
    private final DayOfWeek giornoSettimana;
    private final LocalDate dataInizio;
    private final LocalDate dataFine;
    private final LocalTime oraInizio;
    private final LocalTime oraFine;

    /**
     * @brief Crea una serie con i parametri indicati.
     *
     * @param[in] idSerie Codice a sei cifre già assegnato dall'applicazione.
     * @param[in] giornoSettimana Giorno della ricorrenza settimanale.
     * @param[in] dataInizio Data iniziale del periodo, inclusa.
     * @param[in] dataFine Data finale del periodo, inclusa.
     * @param[in] oraInizio Ora di inizio delle occorrenze.
     * @param[in] oraFine Ora di fine delle occorrenze.
     *
     * @pre Il codice è univoco nell'archivio.
     * @pre I parametri temporali non sono nulli.
     * @pre Il giorno della settimana è compreso tra lunedì e venerdì.
     * @pre La data iniziale non è successiva alla data finale.
     * @pre Gli orari identificano una o più fasce consecutive valide,
     * comprese tra le 08:30 e le 18:30.
     * @post Se la costruzione termina correttamente, la serie
     * contiene i parametri forniti e rispetta le invarianti.
     */
    public SeriePrenotazioni(int idSerie, DayOfWeek giornoSettimana,
                             LocalDate dataInizio, LocalDate dataFine,
                             LocalTime oraInizio, LocalTime oraFine) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il codice della serie.
     * @return Il codice numerico a sei cifre.
     */
    public int getIdSerie() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il giorno della ricorrenza.
     * @return Il giorno della settimana.
     */
    public DayOfWeek getGiornoSettimana() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'inizio del periodo della serie.
     * @return La data iniziale.
     */
    public LocalDate getDataInizio() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la fine del periodo della serie.
     * @return La data finale.
     */
    public LocalDate getDataFine() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'orario iniziale della ricorrenza.
     * @return L'ora di inizio.
     */
    public LocalTime getOraInizio() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'orario finale della ricorrenza.
     * @return L'ora di fine.
     */
    public LocalTime getOraFine() {
        throw new UnsupportedOperationException("Da implementare");
    }
}