/**
 * @file Selezione.java
 * @brief Identifica l’oggetto di una cancellazione.
 *
 * @author Gruppo 22
 * @date 2026-12-09
 * @version 0.1
 */

package model.dto;

import java.time.LocalDate;
import java.util.Objects;

/**
 * @brief Identifica l’oggetto di una cancellazione.
 *
 * Per AULA si usa codiceAula, per DOCENTE email, per PRENOTAZIONE idPrenotazione e per SERIE_DA_DATA idSerie e dataDa. Gli altri campi sono null.
 *
 * @invariant I dati trasferiti rimangono invariati dopo la costruzione.
 */
public final class Selezione {

    /** @brief Categoria dell’oggetto selezionato. */
    public enum TipoSelezione {
        /** @brief Eliminazione di un’aula. */
        AULA,
        /** @brief Eliminazione di un docente. */
        DOCENTE,
        /** @brief Cancellazione di una prenotazione. */
        PRENOTAZIONE,
        /** @brief Cancellazione delle occorrenze della serie dalla data indicata. */
        SERIE_DA_DATA
    }

    private final TipoSelezione tipo;
    private final Integer codiceAula;
    private final String email;
    private final Long idPrenotazione;
    private final Integer idSerie;
    private final LocalDate dataDa;

    /**
     * @brief Identifica l’oggetto di una cancellazione.
     *
     * @param[in] tipo Tipo di oggetto selezionato.
     * @param[in] codiceAula Codice dell’aula selezionata, oppure null.
     * @param[in] email E-mail del docente selezionato, oppure null.
     * @param[in] idPrenotazione Identificativo della prenotazione selezionata, oppure null.
     * @param[in] idSerie Identificativo della serie selezionata, oppure null.
     * @param[in] dataDa Prima data inclusa nella selezione della serie, oppure null.
     * @throws NullPointerException Se manca il tipo di selezione.
     */
    public Selezione(TipoSelezione tipo, Integer codiceAula, String email, Long idPrenotazione,
                     Integer idSerie, LocalDate dataDa) {
        this.tipo = Objects.requireNonNull(tipo, "tipo");
        this.codiceAula = codiceAula;
        this.email = email;
        this.idPrenotazione = idPrenotazione;
        this.idSerie = idSerie;
        this.dataDa = dataDa;
    }

    /**
     * @brief Legge il campo tipo.
     * @return Tipo di oggetto selezionato.
     */
    public TipoSelezione getTipo() {
        return tipo;
    }

    /**
     * @brief Legge il campo codiceAula.
     * @return Codice dell’aula selezionata, oppure null.
     */
    public Integer getCodiceAula() {
        return codiceAula;
    }

    /**
     * @brief Legge il campo email.
     * @return E-mail del docente selezionato, oppure null.
     */
    public String getEmail() {
        return email;
    }

    /**
     * @brief Legge il campo idPrenotazione.
     * @return Identificativo della prenotazione selezionata, oppure null.
     */
    public Long getIdPrenotazione() {
        return idPrenotazione;
    }

    /**
     * @brief Legge il campo idSerie.
     * @return Identificativo della serie selezionata, oppure null.
     */
    public Integer getIdSerie() {
        return idSerie;
    }

    /**
     * @brief Legge il campo dataDa.
     * @return Prima data inclusa nella selezione della serie, oppure null.
     */
    public LocalDate getDataDa() {
        return dataDa;
    }

    /**
     * @brief Confronta tutti i campi di Selezione.
     * @param[in] obj Oggetto da confrontare.
     * @return true se i valori coincidono, false altrimenti.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Selezione)) {
            return false;
        }
        Selezione altro = (Selezione) obj;
        return tipo == altro.tipo
                && Objects.equals(codiceAula, altro.codiceAula)
                && Objects.equals(email, altro.email)
                && Objects.equals(idPrenotazione, altro.idPrenotazione)
                && Objects.equals(idSerie, altro.idSerie)
                && Objects.equals(dataDa, altro.dataDa);
    }

    /**
     * @brief Calcola il codice hash dei campi confrontati da equals().
     * @return Codice hash coerente con equals().
     */
    @Override
    public int hashCode() {
        return Objects.hash(tipo, codiceAula, email, idPrenotazione, idSerie, dataDa);
    }
}
