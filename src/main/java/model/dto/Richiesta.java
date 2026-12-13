/**
 * @file Richiesta.java
 * @brief Raccoglie i parametri di una prenotazione singola o ricorrente.
 *
 * @author Gruppo 22
 * @date 2026-12-09
 * @version 0.1
 */

package model.dto;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;

/**
 * @brief Raccoglie i parametri di una prenotazione singola o ricorrente.
 *
 * Per una richiesta singola dataInizio indica il giorno dell’attività. Per una serie giornoSettimana e dataFine sono obbligatori, per una singola sono null.
 *
 * @invariant I dati trasferiti rimangono invariati dopo la costruzione.
 */
public final class Richiesta {

    private final int codiceAula;
    private final String email;
    private final String tipoAttivita;
    private final String denominazioneAttivita;
    private final LocalDate dataInizio;
    private final LocalTime oraInizio;
    private final LocalTime oraFine;
    private final boolean ricorrente;
    private final DayOfWeek giornoSettimana;
    private final LocalDate dataFine;

    /**
     * @brief Raccoglie i parametri di una prenotazione singola o ricorrente.
     *
     * @param[in] codiceAula Codice dell’aula richiesta.
     * @param[in] email E-mail del docente richiedente.
     * @param[in] tipoAttivita Tipologia di attività.
     * @param[in] denominazioneAttivita Denominazione dell’attività.
     * @param[in] dataInizio Data dell’attività o inizio del periodo della serie.
     * @param[in] oraInizio Ora di inizio dell’attività.
     * @param[in] oraFine Ora di fine dell’attività.
     * @param[in] ricorrente True per una richiesta di serie settimanale.
     * @param[in] giornoSettimana Giorno settimanale della serie, oppure null.
     * @param[in] dataFine Fine del periodo della serie, oppure null.
     */
    public Richiesta(int codiceAula, String email, String tipoAttivita,
                     String denominazioneAttivita, LocalDate dataInizio, LocalTime oraInizio,
                     LocalTime oraFine, boolean ricorrente, DayOfWeek giornoSettimana,
                     LocalDate dataFine) {
        this.codiceAula = codiceAula;
        this.email = email;
        this.tipoAttivita = tipoAttivita;
        this.denominazioneAttivita = denominazioneAttivita;
        this.dataInizio = dataInizio;
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
        this.ricorrente = ricorrente;
        this.giornoSettimana = giornoSettimana;
        this.dataFine = dataFine;
    }

    /**
     * @brief Legge il campo codiceAula.
     * @return Codice dell’aula richiesta.
     */
    public int getCodiceAula() {
        return codiceAula;
    }

    /**
     * @brief Legge il campo email.
     * @return E-mail del docente richiedente.
     */
    public String getEmail() {
        return email;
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
     * @brief Legge il campo dataInizio.
     * @return Data dell’attività o inizio del periodo della serie.
     */
    public LocalDate getDataInizio() {
        return dataInizio;
    }

    /**
     * @brief Legge il campo oraInizio.
     * @return Ora di inizio dell’attività.
     */
    public LocalTime getOraInizio() {
        return oraInizio;
    }

    /**
     * @brief Legge il campo oraFine.
     * @return Ora di fine dell’attività.
     */
    public LocalTime getOraFine() {
        return oraFine;
    }

    /**
     * @brief Legge il campo ricorrente.
     * @return True per una richiesta di serie settimanale.
     */
    public boolean isRicorrente() {
        return ricorrente;
    }

    /**
     * @brief Legge il campo giornoSettimana.
     * @return Giorno settimanale della serie, oppure null.
     */
    public DayOfWeek getGiornoSettimana() {
        return giornoSettimana;
    }

    /**
     * @brief Legge il campo dataFine.
     * @return Fine del periodo della serie, oppure null.
     */
    public LocalDate getDataFine() {
        return dataFine;
    }

    /**
     * @brief Confronta tutti i campi di Richiesta.
     * @param[in] obj Oggetto da confrontare.
     * @return true se i valori coincidono, false altrimenti.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Richiesta)) {
            return false;
        }
        Richiesta altro = (Richiesta) obj;
        return codiceAula == altro.codiceAula
                && Objects.equals(email, altro.email)
                && Objects.equals(tipoAttivita, altro.tipoAttivita)
                && Objects.equals(denominazioneAttivita, altro.denominazioneAttivita)
                && Objects.equals(dataInizio, altro.dataInizio)
                && Objects.equals(oraInizio, altro.oraInizio)
                && Objects.equals(oraFine, altro.oraFine)
                && ricorrente == altro.ricorrente
                && giornoSettimana == altro.giornoSettimana
                && Objects.equals(dataFine, altro.dataFine);
    }

    /**
     * @brief Calcola il codice hash dei campi confrontati da equals().
     * @return Codice hash coerente con equals().
     */
    @Override
    public int hashCode() {
        return Objects.hash(codiceAula, email, tipoAttivita, denominazioneAttivita,
                dataInizio, oraInizio, oraFine, ricorrente, giornoSettimana, dataFine);
    }
}
