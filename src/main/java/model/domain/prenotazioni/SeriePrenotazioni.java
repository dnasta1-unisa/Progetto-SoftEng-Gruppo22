/**
 * @file SeriePrenotazioni.java
 * @brief Contiene la classe che rappresenta una serie
 * di prenotazioni ricorrenti settimanali.
 *
 * @author Gruppo 22
 * @date 2026-12-07
 * @version 0.2
 */

package model.domain.prenotazioni;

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
 * @invariant Il codice della serie è un intero compreso tra 1 e 999999 inclusi.
 * La rappresentazione a sei cifre (da 000001 a 999999) compete alla GUI.
 * @invariant Giorno della settimana, date e orari non sono nulli.
 * @invariant Il giorno della settimana è compreso tra lunedì e venerdì.
 * @invariant La data iniziale non è successiva alla data finale.
 * @invariant L'intervallo occupa una o più fasce consecutive
 * di un'ora, dalle 08:30 alle 18:30, con estremi alla mezz'ora esatta.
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
     * @param[in] idSerie Codice numerico da 1 a 999999 inclusi,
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
     * @throws IllegalArgumentException Se il codice è fuori dall’intervallo
     * da 1 a 999999 oppure i parametri temporali
     * sono nulli, il giorno o il periodo non sono validi oppure
     * gli orari non delimitano una o più fasce prenotabili consecutive.
     */
    public SeriePrenotazioni(int idSerie, DayOfWeek giornoSettimana,
                             LocalDate dataInizio, LocalDate dataFine,
                             LocalTime oraInizio, LocalTime oraFine) {
        if (idSerie < 1 || idSerie > 999999) {
            throw new IllegalArgumentException("Il codice della serie deve essere compreso tra 1 e 999999.");
        }
        if (giornoSettimana == null || giornoSettimana == DayOfWeek.SATURDAY
                || giornoSettimana == DayOfWeek.SUNDAY) {
            throw new IllegalArgumentException("Il giorno deve essere compreso tra lunedì e venerdì.");
        }
        if (dataInizio == null || dataFine == null || dataFine.isBefore(dataInizio)) {
            throw new IllegalArgumentException("Periodo della serie non valido.");
        }
        if (!Prenotazione.intervalloDiFasceValido(oraInizio, oraFine)) {
            throw new IllegalArgumentException("Intervallo orario della serie non valido.");
        }
        this.idSerie = idSerie;
        this.giornoSettimana = giornoSettimana;
        this.dataInizio = dataInizio;
        this.dataFine = dataFine;
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
    }

    /**
     * @brief Restituisce il codice identificativo della serie.
     * @return Il valore intero del codice, da 1 a 999999 inclusi.
     */
    public int getIdSerie() {
        return idSerie;
    }

    /**
     * @brief Restituisce il giorno della ricorrenza settimanale.
     * @return Il giorno della settimana della serie.
     */
    public DayOfWeek getGiornoSettimana() {
        return giornoSettimana;
    }

    /**
     * @brief Restituisce l'inizio del periodo della serie.
     * @return La data iniziale, inclusa nel periodo.
     */
    public LocalDate getDataInizio() {
        return dataInizio;
    }

    /**
     * @brief Restituisce la fine del periodo della serie.
     * @return La data finale, inclusa nel periodo.
     */
    public LocalDate getDataFine() {
        return dataFine;
    }

    /**
     * @brief Restituisce l'orario iniziale della ricorrenza.
     * @return L'ora di inizio delle occorrenze.
     */
    public LocalTime getOraInizio() {
        return oraInizio;
    }

    /**
     * @brief Restituisce l'orario finale della ricorrenza.
     * @return L'ora di fine delle occorrenze.
     */
    public LocalTime getOraFine() {
        return oraFine;
    }
}