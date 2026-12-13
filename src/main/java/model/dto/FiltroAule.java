/**
 * @file FiltroAule.java
 * @brief Raccoglie i criteri combinabili di ricerca delle aule secondo RF4.4.
 *
 * @author Gruppo 22
 * @date 2026-12-09
 * @version 0.1
 */

package model.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;

/**
 * @brief Raccoglie i criteri combinabili di ricerca delle aule secondo RF4.4.
 *
 * Ogni criterio omesso vale null. Con la sola data il service cerca almeno una fascia libera. Un intervallo orario richiede data e due estremi. Se entrambe presenti, la capienza minima deve essere minore o uguale alla massima.
 *
 * @invariant I dati trasferiti rimangono invariati dopo la costruzione.
 */
public final class FiltroAule {

    private final Integer codice;
    private final String nome;
    private final String edificio;
    private final Integer capienzaMin;
    private final Integer capienzaMax;
    private final LocalDate data;
    private final LocalTime oraInizio;
    private final LocalTime oraFine;

    /**
     * @brief Raccoglie i criteri combinabili di ricerca delle aule secondo RF4.4.
     *
     * @param[in] codice Codice dell’aula ricercata.
     * @param[in] nome Nome da ricercare.
     * @param[in] edificio Edificio da ricercare.
     * @param[in] capienzaMin Numero minimo di posti.
     * @param[in] capienzaMax Numero massimo di posti.
     * @param[in] data Giornata in cui valutare la disponibilità.
     * @param[in] oraInizio Inizio dell’intervallo richiesto.
     * @param[in] oraFine Fine dell’intervallo richiesto.
     */
    public FiltroAule(Integer codice, String nome, String edificio, Integer capienzaMin,
                      Integer capienzaMax, LocalDate data, LocalTime oraInizio,
                      LocalTime oraFine) {
        this.codice = codice;
        this.nome = nome;
        this.edificio = edificio;
        this.capienzaMin = capienzaMin;
        this.capienzaMax = capienzaMax;
        this.data = data;
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
    }

    /**
     * @brief Legge il campo codice.
     * @return Codice dell’aula ricercata.
     */
    public Integer getCodice() {
        return codice;
    }

    /**
     * @brief Legge il campo nome.
     * @return Nome da ricercare.
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Legge il campo edificio.
     * @return Edificio da ricercare.
     */
    public String getEdificio() {
        return edificio;
    }

    /**
     * @brief Legge il campo capienzaMin.
     * @return Numero minimo di posti.
     */
    public Integer getCapienzaMin() {
        return capienzaMin;
    }

    /**
     * @brief Legge il campo capienzaMax.
     * @return Numero massimo di posti.
     */
    public Integer getCapienzaMax() {
        return capienzaMax;
    }

    /**
     * @brief Legge il campo data.
     * @return Giornata in cui valutare la disponibilità.
     */
    public LocalDate getData() {
        return data;
    }

    /**
     * @brief Legge il campo oraInizio.
     * @return Inizio dell’intervallo richiesto.
     */
    public LocalTime getOraInizio() {
        return oraInizio;
    }

    /**
     * @brief Legge il campo oraFine.
     * @return Fine dell’intervallo richiesto.
     */
    public LocalTime getOraFine() {
        return oraFine;
    }

    /**
     * @brief Confronta tutti i campi di FiltroAule.
     * @param[in] obj Oggetto da confrontare.
     * @return true se i valori coincidono, false altrimenti.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof FiltroAule)) {
            return false;
        }
        FiltroAule altro = (FiltroAule) obj;
        return Objects.equals(codice, altro.codice)
                && Objects.equals(nome, altro.nome)
                && Objects.equals(edificio, altro.edificio)
                && Objects.equals(capienzaMin, altro.capienzaMin)
                && Objects.equals(capienzaMax, altro.capienzaMax)
                && Objects.equals(data, altro.data)
                && Objects.equals(oraInizio, altro.oraInizio)
                && Objects.equals(oraFine, altro.oraFine);
    }

    /**
     * @brief Calcola il codice hash dei campi confrontati da equals().
     * @return Codice hash coerente con equals().
     */
    @Override
    public int hashCode() {
        return Objects.hash(codice, nome, edificio, capienzaMin, capienzaMax,
                data, oraInizio, oraFine);
    }
}
