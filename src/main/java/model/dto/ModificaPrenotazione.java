/**
 * @file ModificaPrenotazione.java
 * @brief Trasferisce i tre dati modificabili di una prenotazione secondo RF8.5.
 *
 * @author Gruppo 22
 * @date 2026-12-09
 * @version 0.1
 */

package model.dto;

import java.util.Objects;

/**
 * @brief Trasferisce i tre dati modificabili di una prenotazione secondo RF8.5.
 *
 * L’identificativo della prenotazione viene fornito separatamente al service.
 *
 * @invariant I dati trasferiti rimangono invariati dopo la costruzione.
 */
public final class ModificaPrenotazione {

    private final int codiceAula;
    private final String tipoAttivita;
    private final String denominazioneAttivita;

    /**
     * @brief Trasferisce i tre dati modificabili di una prenotazione secondo RF8.5.
     *
     * @param[in] codiceAula Codice dell’aula scelta.
     * @param[in] tipoAttivita Tipologia di attività richiesta.
     * @param[in] denominazioneAttivita Denominazione dell’attività richiesta.
     */
    public ModificaPrenotazione(int codiceAula, String tipoAttivita,
                                String denominazioneAttivita) {
        this.codiceAula = codiceAula;
        this.tipoAttivita = tipoAttivita;
        this.denominazioneAttivita = denominazioneAttivita;
    }

    /**
     * @brief Legge il campo codiceAula.
     * @return Codice dell’aula scelta.
     */
    public int getCodiceAula() {
        return codiceAula;
    }

    /**
     * @brief Legge il campo tipoAttivita.
     * @return Tipologia di attività richiesta.
     */
    public String getTipoAttivita() {
        return tipoAttivita;
    }

    /**
     * @brief Legge il campo denominazioneAttivita.
     * @return Denominazione dell’attività richiesta.
     */
    public String getDenominazioneAttivita() {
        return denominazioneAttivita;
    }

    /**
     * @brief Confronta tutti i campi di ModificaPrenotazione.
     * @param[in] obj Oggetto da confrontare.
     * @return true se i valori coincidono, false altrimenti.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof ModificaPrenotazione)) {
            return false;
        }
        ModificaPrenotazione altro = (ModificaPrenotazione) obj;
        return codiceAula == altro.codiceAula
                && Objects.equals(tipoAttivita, altro.tipoAttivita)
                && Objects.equals(denominazioneAttivita, altro.denominazioneAttivita);
    }

    /**
     * @brief Calcola il codice hash dei campi confrontati da equals().
     * @return Codice hash coerente con equals().
     */
    @Override
    public int hashCode() {
        return Objects.hash(codiceAula, tipoAttivita, denominazioneAttivita);
    }
}
