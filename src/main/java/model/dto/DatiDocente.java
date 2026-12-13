/**
 * @file DatiDocente.java
 * @brief Trasferisce i dati anagrafici del docente.
 *
 * @author Gruppo 22
 * @date 2026-12-09
 * @version 0.1
 */

package model.dto;

import model.domain.docenti.Docente;
import java.util.Objects;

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
     * @brief Copia i dati correnti del docente.
     * @param[in] docente Entità da copiare.
     * @return Copia immutabile.
     * @throws NullPointerException Se il parametro è nullo.
     */
    public static DatiDocente convertiInDati(Docente docente) {
        Objects.requireNonNull(docente, "docente");
        return new DatiDocente(docente.getEmail(), docente.getNome(), docente.getCognome());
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

    /**
     * @brief Confronta tutti i dati di due docenti.
     *
     * @param[in] obj Oggetto da confrontare.
     * @return true se i due oggetti contengono gli stessi dati,
     * false altrimenti.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof DatiDocente)) {
            return false;
        }
        DatiDocente altro = (DatiDocente) obj;
        return Objects.equals(email, altro.email)
                && Objects.equals(nome, altro.nome)
                && Objects.equals(cognome, altro.cognome);
    }

    /**
     * @brief Calcola il codice hash dei dati del docente.
     * @return Codice hash coerente con equals().
     */
    @Override
    public int hashCode() {
        return Objects.hash(email, nome, cognome);
    }
}
