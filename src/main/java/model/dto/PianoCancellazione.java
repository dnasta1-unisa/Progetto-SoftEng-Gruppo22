/**
 * @file PianoCancellazione.java
 * @brief Conserva gli elementi da rimuovere e l’istante della richiesta secondo RF9.5.
 *
 * @author Gruppo 22
 * @date 2026-12-09
 * @version 0.1
 */

package model.dto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * @brief Conserva gli elementi da rimuovere e l’istante della richiesta secondo RF9.5.
 *
 * Il service rivaluta il piano alla conferma. La lista conserva copie dei dati delle prenotazioni. Aula e docente sono presenti solo per la rispettiva eliminazione anagrafica.
 *
 * @invariant I dati trasferiti rimangono invariati dopo la costruzione.
 */
public final class PianoCancellazione {

    private final Selezione selezione;
    private final LocalDateTime istanteRichiesta;
    private final List<DatiPrenotazione> prenotazioni;
    private final DatiAula aula;
    private final DatiDocente docente;

    /**
     * @brief Conserva gli elementi da rimuovere e l’istante della richiesta secondo RF9.5.
     *
     * @param[in] selezione Oggetto della cancellazione.
     * @param[in] istanteRichiesta Istante su cui valutare il preavviso.
     * @param[in] prenotazioni Copie delle prenotazioni da rimuovere.
     * @param[in] aula Dati dell’aula da eliminare, oppure null.
     * @param[in] docente Dati del docente da eliminare, oppure null.
     * @throws NullPointerException Se manca una collezione.
     */
    public PianoCancellazione(Selezione selezione, LocalDateTime istanteRichiesta,
                              List<DatiPrenotazione> prenotazioni, DatiAula aula,
                              DatiDocente docente) {
        this.selezione = selezione;
        this.istanteRichiesta = istanteRichiesta;
        this.prenotazioni = Collections.unmodifiableList(new ArrayList<>(prenotazioni));
        this.aula = aula;
        this.docente = docente;
    }

    /**
     * @brief Legge il campo selezione.
     * @return Oggetto della cancellazione.
     */
    public Selezione getSelezione() {
        return selezione;
    }

    /**
     * @brief Legge il campo istanteRichiesta.
     * @return Istante su cui valutare il preavviso.
     */
    public LocalDateTime getIstanteRichiesta() {
        return istanteRichiesta;
    }

    /**
     * @brief Legge il campo prenotazioni.
     * @return Copie delle prenotazioni da rimuovere.
     */
    public List<DatiPrenotazione> getPrenotazioni() {
        return prenotazioni;
    }

    /**
     * @brief Legge il campo aula.
     * @return Dati dell’aula da eliminare, oppure null.
     */
    public DatiAula getAula() {
        return aula;
    }

    /**
     * @brief Legge il campo docente.
     * @return Dati del docente da eliminare, oppure null.
     */
    public DatiDocente getDocente() {
        return docente;
    }

    /**
     * @brief Confronta tutti i campi di PianoCancellazione.
     * @param[in] obj Oggetto da confrontare.
     * @return true se i valori coincidono, false altrimenti.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof PianoCancellazione)) {
            return false;
        }
        PianoCancellazione altro = (PianoCancellazione) obj;
        return Objects.equals(selezione, altro.selezione)
                && Objects.equals(istanteRichiesta, altro.istanteRichiesta)
                && Objects.equals(prenotazioni, altro.prenotazioni)
                && Objects.equals(aula, altro.aula)
                && Objects.equals(docente, altro.docente);
    }

    /**
     * @brief Calcola il codice hash dei campi confrontati da equals().
     * @return Codice hash coerente con equals().
     */
    @Override
    public int hashCode() {
        return Objects.hash(selezione, istanteRichiesta, prenotazioni, aula, docente);
    }
}
