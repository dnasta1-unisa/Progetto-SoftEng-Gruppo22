/**
 * @file DatiPrenotazione.java
 * @brief Rappresenta la copia di una prenotazione operativa al momento della consultazione.
 *
 * @author Gruppo 22
 * @date 2026-12-09
 * @version 0.1
 */

package model.dto;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * @brief Rappresenta la copia di una prenotazione operativa al momento della consultazione.
 *
 * Per una prenotazione singola idSerie è null.
 *
 * @invariant I dati trasferiti rimangono invariati dopo la costruzione.
 */
public final class DatiPrenotazione {

    private final long idPrenotazione;
    private final DatiAula aula;
    private final DatiDocente docente;
    private final String tipoAttivita;
    private final String denominazioneAttivita;
    private final LocalDate data;
    private final LocalTime oraInizio;
    private final LocalTime oraFine;
    private final Integer idSerie;

    /**
     * @brief Rappresenta la copia di una prenotazione operativa al momento della consultazione.
     *
     * @param[in] idPrenotazione Identificativo della prenotazione.
     * @param[in] aula Copia dei dati dell’aula.
     * @param[in] docente Copia dei dati del docente.
     * @param[in] tipoAttivita Tipologia di attività.
     * @param[in] denominazioneAttivita Denominazione dell’attività.
     * @param[in] data Data della prenotazione.
     * @param[in] oraInizio Ora di inizio.
     * @param[in] oraFine Ora di fine.
     * @param[in] idSerie Identificativo della serie, oppure null per una prenotazione singola.
     */
    public DatiPrenotazione(long idPrenotazione, DatiAula aula, DatiDocente docente,
                            String tipoAttivita, String denominazioneAttivita, LocalDate data,
                            LocalTime oraInizio, LocalTime oraFine, Integer idSerie) {
        this.idPrenotazione = idPrenotazione;
        this.aula = aula;
        this.docente = docente;
        this.tipoAttivita = tipoAttivita;
        this.denominazioneAttivita = denominazioneAttivita;
        this.data = data;
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
        this.idSerie = idSerie;
    }

    /**
     * @brief Legge il campo idPrenotazione.
     * @return Identificativo della prenotazione.
     */
    public long getIdPrenotazione() {
        return idPrenotazione;
    }

    /**
     * @brief Legge il campo aula.
     * @return Copia dei dati dell’aula.
     */
    public DatiAula getAula() {
        return aula;
    }

    /**
     * @brief Legge il campo docente.
     * @return Copia dei dati del docente.
     */
    public DatiDocente getDocente() {
        return docente;
    }

    /**
     * @brief Legge il campo tipoAttivita.
     * @return Tipologia di attività.
     */
    public String getTipoAttivita() {
        return tipoAttivita;
    }

    /**
     * @brief Legge il campo denominazioneAttivita.
     * @return Denominazione dell’attività.
     */
    public String getDenominazioneAttivita() {
        return denominazioneAttivita;
    }

    /**
     * @brief Legge il campo data.
     * @return Data della prenotazione.
     */
    public LocalDate getData() {
        return data;
    }

    /**
     * @brief Legge il campo oraInizio.
     * @return Ora di inizio.
     */
    public LocalTime getOraInizio() {
        return oraInizio;
    }

    /**
     * @brief Legge il campo oraFine.
     * @return Ora di fine.
     */
    public LocalTime getOraFine() {
        return oraFine;
    }

    /**
     * @brief Legge il campo idSerie.
     * @return Identificativo della serie, oppure null per una prenotazione singola.
     */
    public Integer getIdSerie() {
        return idSerie;
    }
}
