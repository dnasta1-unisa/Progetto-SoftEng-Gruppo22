/**
 * @file FiltroPrenotazioni.java
 * @brief Seleziona le prenotazioni non concluse per aula e/o docente secondo RF8.2.
 *
 * @author Gruppo 22
 * @date 2026-12-09
 * @version 0.1
 */

package model.dto;

/**
 * @brief Seleziona le prenotazioni non concluse per aula e/o docente secondo RF8.2.
 *
 * I criteri sono facoltativi. Se entrambi sono null la ricerca comprende tutte le prenotazioni non concluse.
 *
 * @invariant I dati trasferiti rimangono invariati dopo la costruzione.
 */
public final class FiltroPrenotazioni {

    private final Integer codiceAula;
    private final String email;

    /**
     * @brief Seleziona le prenotazioni non concluse per aula e/o docente secondo RF8.2.
     *
     * @param[in] codiceAula Codice dell’aula, oppure null.
     * @param[in] email E-mail del docente, oppure null.
     */
    public FiltroPrenotazioni(Integer codiceAula, String email) {
        this.codiceAula = codiceAula;
        this.email = email;
    }

    /**
     * @brief Legge il campo codiceAula.
     * @return Codice dell’aula, oppure null.
     */
    public Integer getCodiceAula() {
        return codiceAula;
    }

    /**
     * @brief Legge il campo email.
     * @return E-mail del docente, oppure null.
     */
    public String getEmail() {
        return email;
    }
}
