/**
 * @file Esito.java
 * @brief Comunica lo stato, il messaggio e l’eventuale risultato di un’operazione.
 *
 * @author Gruppo 22
 * @date 2026-12-09
 * @version 0.1
 */

package model.dto;

import java.util.Objects;

/**
 * @brief Comunica lo stato, il messaggio e l’eventuale risultato di un’operazione.
 *
 * Lo stato e il riferimento al risultato sono definitivi. La mutabilità del risultato dipende da T.
 *
 * @invariant Stato, messaggio e riferimento al valore rimangono invariati.
 * @tparam T Tipo del risultato trasportato.
 */
public final class Esito<T> {

    /** @brief Stato dell’operazione richiesta. */
    public enum Stato {
        /** @brief Operazione richiesta completata. */
        SUCCESSO,
        /** @brief Operazione richiesta fallita. */
        ERRORE,
        /** @brief Occorre confermare il riepilogo aggiornato prima della registrazione. */
        RICONFERMA
    }

    private final Stato stato;
    private final String messaggio;
    private final T valore;

    /**
     * @brief Comunica lo stato, il messaggio e l’eventuale risultato di un’operazione.
     *
     * @param[in] stato Stato dell’operazione.
     * @param[in] messaggio Messaggio destinato al chiamante.
     * @param[in] valore Risultato, oppure null per Esito<Void> o quando assente.
     * @throws NullPointerException Se manca lo stato.
     */
    public Esito(Stato stato, String messaggio, T valore) {
        this.stato = Objects.requireNonNull(stato, "stato");
        this.messaggio = messaggio;
        this.valore = valore;
    }

    /**
     * @brief Legge il campo stato.
     * @return Stato dell’operazione.
     */
    public Stato getStato() {
        return stato;
    }

    /**
     * @brief Legge il campo messaggio.
     * @return Messaggio destinato al chiamante.
     */
    public String getMessaggio() {
        return messaggio;
    }

    /**
     * @brief Legge il campo valore.
     * @return Risultato, oppure null per Esito<Void> o quando assente.
     */
    public T getValore() {
        return valore;
    }

    /**
     * @brief Confronta tutti i campi di Esito.
     * @param[in] obj Oggetto da confrontare.
     * @return true se i valori coincidono, false altrimenti.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Esito<?>)) {
            return false;
        }
        Esito<?> altro = (Esito<?>) obj;
        return stato == altro.stato
                && Objects.equals(messaggio, altro.messaggio)
                && Objects.equals(valore, altro.valore);
    }

    /**
     * @brief Calcola il codice hash dei campi confrontati da equals().
     * @return Codice hash coerente con equals().
     */
    @Override
    public int hashCode() {
        return Objects.hash(stato, messaggio, valore);
    }
}
