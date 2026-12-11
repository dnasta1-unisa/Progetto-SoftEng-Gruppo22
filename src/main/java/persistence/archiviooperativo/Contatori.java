/**
 * @file Contatori.java
 * @brief Rappresenta lo stato dei contatori dell'archivio operativo.
 * 
 * 
 * @author Gruppo 22
 * @date 2026-12-11
 * @version 0.1
 */

package persistence.archiviooperativo;

/**
 * @brief Conserva i prossimi identificativi per il salvataggio e il recupero.
 *
 * @invariant I valori rimangono invariati dopo la costruzione.
 */
public final class Contatori {

    private final int prossimoCodiceAula;
    private final long prossimoIdPrenotazione;
    private final int prossimoIdSerie;

    /**
     * @brief Acquisisce lo stato dei contatori dell'archivio.
     *
     * @param[in] prossimoCodiceAula Prossimo codice di aula da assegnare.
     * @param[in] prossimoIdPrenotazione Prossimo identificativo di prenotazione.
     * @param[in] prossimoIdSerie Prossimo identificativo di serie.
     */
    public Contatori(int prossimoCodiceAula, long prossimoIdPrenotazione,
                     int prossimoIdSerie) {
        this.prossimoCodiceAula = prossimoCodiceAula;
        this.prossimoIdPrenotazione = prossimoIdPrenotazione;
        this.prossimoIdSerie = prossimoIdSerie;
    }

    /** @return Prossimo codice di aula da assegnare. */
    public int getProssimoCodiceAula() {
        return prossimoCodiceAula;
    }

    /** @return Prossimo identificativo di prenotazione da assegnare. */
    public long getProssimoIdPrenotazione() {
        return prossimoIdPrenotazione;
    }

    /** @return Prossimo identificativo di serie da assegnare. */
    public int getProssimoIdSerie() {
        return prossimoIdSerie;
    }
}
