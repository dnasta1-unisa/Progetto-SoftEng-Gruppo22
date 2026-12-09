/**
 * @file DatiAula.java
 * @brief Trasferisce i dati di un’aula per inserimento e consultazione.
 *
 * @author Gruppo 22
 * @date 2026-12-09
 * @version 0.1
 */

package model.dto;

/**
 * @brief Trasferisce i dati di un’aula per inserimento e consultazione.
 *
 * Il codice è null durante l’inserimento e valorizzato per un’aula esistente.
 *
 * @invariant I dati trasferiti rimangono invariati dopo la costruzione.
 */
public final class DatiAula {

    private final Integer codice;
    private final String nome;
    private final String edificio;
    private final int piano;
    private final int capienza;

    /**
     * @brief Trasferisce i dati di un’aula per inserimento e consultazione.
     *
     * @param[in] codice Codice assegnato dall’archivio, oppure null in inserimento.
     * @param[in] nome Nome dell’aula.
     * @param[in] edificio Edificio di appartenenza.
     * @param[in] piano Piano dell’aula.
     * @param[in] capienza Numero di posti.
     */
    public DatiAula(Integer codice, String nome, String edificio, int piano, int capienza) {
        this.codice = codice;
        this.nome = nome;
        this.edificio = edificio;
        this.piano = piano;
        this.capienza = capienza;
    }

    /**
     * @brief Legge il campo codice.
     * @return Codice assegnato dall’archivio, oppure null in inserimento.
     */
    public Integer getCodice() {
        return codice;
    }

    /**
     * @brief Legge il campo nome.
     * @return Nome dell’aula.
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Legge il campo edificio.
     * @return Edificio di appartenenza.
     */
    public String getEdificio() {
        return edificio;
    }

    /**
     * @brief Legge il campo piano.
     * @return Piano dell’aula.
     */
    public int getPiano() {
        return piano;
    }

    /**
     * @brief Legge il campo capienza.
     * @return Numero di posti.
     */
    public int getCapienza() {
        return capienza;
    }
}
