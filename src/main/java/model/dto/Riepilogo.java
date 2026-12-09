/**
 * @file Riepilogo.java
 * @brief Raccoglie l’esito della verifica delle date di una richiesta.
 *
 * @author Gruppo 22
 * @date 2026-12-09
 * @version 0.1
 */

package model.dto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @brief Raccoglie l’esito della verifica delle date di una richiesta.
 *
 * Le date ammissibili e i motivi di esclusione sono conservati in copie non modificabili. Se le disponibilità cambiano il service produce un nuovo riepilogo.
 *
 * @invariant I dati trasferiti rimangono invariati dopo la costruzione.
 */
public final class Riepilogo {

    private final Richiesta richiesta;
    private final List<LocalDate> dateAmmissibili;
    private final Map<LocalDate, String> dateEscluse;

    /**
     * @brief Raccoglie l’esito della verifica delle date di una richiesta.
     *
     * @param[in] richiesta Richiesta sottoposta a verifica.
     * @param[in] dateAmmissibili Date disponibili per la registrazione.
     * @param[in] dateEscluse Associazione tra ogni data esclusa e il relativo motivo.
     * @throws NullPointerException Se manca una collezione.
     */
    public Riepilogo(Richiesta richiesta, List<LocalDate> dateAmmissibili,
                     Map<LocalDate, String> dateEscluse) {
        this.richiesta = richiesta;
        this.dateAmmissibili = Collections.unmodifiableList(new ArrayList<>(dateAmmissibili));
        this.dateEscluse = Collections.unmodifiableMap(new LinkedHashMap<>(dateEscluse));
    }

    /**
     * @brief Legge il campo richiesta.
     * @return Richiesta sottoposta a verifica.
     */
    public Richiesta getRichiesta() {
        return richiesta;
    }

    /**
     * @brief Legge il campo dateAmmissibili.
     * @return Date disponibili per la registrazione.
     */
    public List<LocalDate> getDateAmmissibili() {
        return dateAmmissibili;
    }

    /**
     * @brief Legge il campo dateEscluse.
     * @return Associazione tra ogni data esclusa e il relativo motivo.
     */
    public Map<LocalDate, String> getDateEscluse() {
        return dateEscluse;
    }
}
