/**
 * @file Fascia.java
 * @brief Descrive una fascia di un’ora nella giornata di disponibilità di un’aula.
 *
 * @author Gruppo 22
 * @date 2026-12-09
 * @version 0.1
 */

package model.dto;

import java.time.LocalTime;
import java.util.Objects;

/**
 * @brief Descrive una fascia di un’ora nella giornata di disponibilità di un’aula.
 *
 * @invariant La durata è di un’ora e la prenotazione è presente esattamente quando la fascia è occupata.
 */
public final class Fascia {

    private final LocalTime oraInizio;
    private final LocalTime oraFine;
    private final boolean occupata;
    private final DatiPrenotazione prenotazione;

    /**
     * @brief Descrive una fascia di un’ora nella giornata di disponibilità di un’aula.
     *
     * @param[in] oraInizio Ora di inizio della fascia.
     * @param[in] oraFine Ora di fine della fascia.
     * @param[in] occupata True se la fascia ospita una prenotazione.
     * @param[in] prenotazione Prenotazione che occupa la fascia, oppure null per una fascia libera.
     * @throws IllegalArgumentException Se durata o occupazione sono incoerenti.
     * @throws NullPointerException Se manca un estremo orario.
     */
    public Fascia(LocalTime oraInizio, LocalTime oraFine, boolean occupata,
                  DatiPrenotazione prenotazione) {
        Objects.requireNonNull(oraInizio, "oraInizio");
        Objects.requireNonNull(oraFine, "oraFine");
        if (!oraFine.isAfter(oraInizio) || !oraFine.equals(oraInizio.plusHours(1))) {
            throw new IllegalArgumentException("La fascia deve durare un’ora nella stessa giornata.");
        }
        if (occupata != (prenotazione != null)) {
            throw new IllegalArgumentException("Occupazione e prenotazione incoerenti.");
        }

        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
        this.occupata = occupata;
        this.prenotazione = prenotazione;
    }

    /**
     * @brief Legge il campo oraInizio.
     * @return Ora di inizio della fascia.
     */
    public LocalTime getOraInizio() {
        return oraInizio;
    }

    /**
     * @brief Legge il campo oraFine.
     * @return Ora di fine della fascia.
     */
    public LocalTime getOraFine() {
        return oraFine;
    }

    /**
     * @brief Legge il campo occupata.
     * @return True se la fascia ospita una prenotazione.
     */
    public boolean isOccupata() {
        return occupata;
    }

    /**
     * @brief Legge il campo prenotazione.
     * @return Prenotazione che occupa la fascia, oppure null per una fascia libera.
     */
    public DatiPrenotazione getPrenotazione() {
        return prenotazione;
    }

    /**
     * @brief Confronta tutti i campi di Fascia.
     * @param[in] obj Oggetto da confrontare.
     * @return true se i valori coincidono, false altrimenti.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Fascia)) {
            return false;
        }
        Fascia altro = (Fascia) obj;
        return Objects.equals(oraInizio, altro.oraInizio)
                && Objects.equals(oraFine, altro.oraFine)
                && occupata == altro.occupata
                && Objects.equals(prenotazione, altro.prenotazione);
    }

    /**
     * @brief Calcola il codice hash dei campi confrontati da equals().
     * @return Codice hash coerente con equals().
     */
    @Override
    public int hashCode() {
        return Objects.hash(oraInizio, oraFine, occupata, prenotazione);
    }
}
