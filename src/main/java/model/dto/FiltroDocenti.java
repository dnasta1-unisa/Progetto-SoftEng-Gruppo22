/**
 * @file FiltroDocenti.java
 * @brief Raccoglie i criteri di ricerca dei docenti secondo RF2.3.
 *
 * @author Gruppo 22
 * @date 2026-12-09
 * @version 0.1
 */

package model.dto;

/**
 * @brief Raccoglie i criteri di ricerca dei docenti secondo RF2.3.
 *
 * Un criterio omesso vale null. Un filtro vuoto seleziona l’intero elenco.
 *
 * @invariant I dati trasferiti rimangono invariati dopo la costruzione.
 */
public final class FiltroDocenti {

    private final String nome;
    private final String cognome;
    private final String email;

    /**
     * @brief Raccoglie i criteri di ricerca dei docenti secondo RF2.3.
     *
     * @param[in] nome Nome da ricercare.
     * @param[in] cognome Cognome da ricercare.
     * @param[in] email E-mail da ricercare.
     */
    public FiltroDocenti(String nome, String cognome, String email) {
        this.nome = nome;
        this.cognome = cognome;
        this.email = email;
    }

    /**
     * @brief Legge il campo nome.
     * @return Nome da ricercare.
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Legge il campo cognome.
     * @return Cognome da ricercare.
     */
    public String getCognome() {
        return cognome;
    }

    /**
     * @brief Legge il campo email.
     * @return E-mail da ricercare.
     */
    public String getEmail() {
        return email;
    }
}
