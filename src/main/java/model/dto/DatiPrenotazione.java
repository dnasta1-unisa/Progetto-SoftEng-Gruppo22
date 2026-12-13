/**
 * @file DatiPrenotazione.java
 * @brief Rappresenta la copia di una prenotazione operativa al momento della consultazione.
 *
 * @author Gruppo 22
 * @date 2026-12-09
 * @version 0.1
 */

package model.dto;

import model.domain.prenotazioni.Prenotazione;
import model.domain.prenotazioni.SeriePrenotazioni;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;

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
     * @brief Copia i dati correnti della prenotazione e delle anagrafiche associate.
     * @param[in] prenotazione Entità da copiare.
     * @return Copia immutabile, con idSerie nullo per una prenotazione singola.
     * @throws NullPointerException Se il parametro è nullo.
     */
    public static DatiPrenotazione convertiInDati(Prenotazione prenotazione) {
        Objects.requireNonNull(prenotazione, "prenotazione");
        return new DatiPrenotazione(prenotazione.getIdPrenotazione(),
                DatiAula.convertiInDati(prenotazione.getAula()),
                DatiDocente.convertiInDati(prenotazione.getDocente()),
                prenotazione.getTipoAttivita(), prenotazione.getDenominazioneAttivita(),
                prenotazione.getData(), prenotazione.getOraInizio(), prenotazione.getOraFine(),
                prenotazione.getSerie().map(SeriePrenotazioni::getIdSerie).orElse(null));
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

    /**
     * @brief Confronta tutti i dati di due prenotazioni,
     * comprese le copie dei dati dell'aula e del docente.
     *
     * @param[in] obj Oggetto da confrontare.
     * @return true se i due oggetti contengono gli stessi dati,
     * false altrimenti.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof DatiPrenotazione)) {
            return false;
        }
        DatiPrenotazione altra = (DatiPrenotazione) obj;
        return idPrenotazione == altra.idPrenotazione
                && Objects.equals(aula, altra.aula)
                && Objects.equals(docente, altra.docente)
                && Objects.equals(tipoAttivita, altra.tipoAttivita)
                && Objects.equals(denominazioneAttivita, altra.denominazioneAttivita)
                && Objects.equals(data, altra.data)
                && Objects.equals(oraInizio, altra.oraInizio)
                && Objects.equals(oraFine, altra.oraFine)
                && Objects.equals(idSerie, altra.idSerie);
    }

    /**
     * @brief Calcola il codice hash dei dati della prenotazione.
     * @return Codice hash coerente con equals().
     */
    @Override
    public int hashCode() {
        return Objects.hash(idPrenotazione, aula, docente, tipoAttivita,
                denominazioneAttivita, data, oraInizio, oraFine, idSerie);
    }
}
