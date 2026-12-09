/**
 * @file DatiDocente.java
 * @brief Trasferisce i dati anagrafici del docente.
 *
 * @author Gruppo 22
 * @date 2026-12-09
 * @version 0.1
 */

package model.dto;

/**
 * @brief Trasferisce i dati anagrafici del docente.
 *
 * L’e-mail identifica il docente e rimane invariata dopo l’inserimento.
 *
 * @invariant I dati trasferiti rimangono invariati dopo la costruzione.
 */
public final class DatiDocente {

    private final String email;
    private final String nome;
    private final String cognome;

    /**
     * @brief Trasferisce i dati anagrafici del docente.
     *
     * @param[in] email E-mail identificativa del docente.
     * @param[in] nome Nome del docente.
     * @param[in] cognome Cognome del docente.
     */
    public DatiDocente(String email, String nome, String cognome) {
        this.email = email;
        this.nome = nome;
        this.cognome = cognome;
    }

    /**
     * @brief Legge il campo email.
     * @return E-mail identificativa del docente.
     */
    public String getEmail() {
        return email;
    }

    /**
     * @brief Legge il campo nome.
     * @return Nome del docente.
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Legge il campo cognome.
     * @return Cognome del docente.
     */
    public String getCognome() {
        return cognome;
    }
}
