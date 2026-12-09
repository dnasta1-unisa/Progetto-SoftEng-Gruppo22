/**
 * @file ModificaPrenotazione.java
 * @brief Trasferisce i tre dati modificabili di una prenotazione secondo RF8.5.
 *
 * @author Gruppo 22
 * @date 2026-12-09
 * @version 0.1
 */

package model.dto;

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
}
