/**
 * @file Aula.java
 * @brief Contiene la classe che rappresenta un'aula universitaria.
 *
 * @author Gruppo 22
 * @date 2026-12-07
 * @version 0.2
 */

package group30.prenotazioneaule.model;

import java.io.Serializable;

/**
 * @brief Rappresenta un'aula universitaria.
 *
 * Conserva codice, nome, edificio, piano e capienza.
 * Il codice viene assegnato dall'archivio e non è modificabile.
 *
 * @invariant Nome ed edificio sono obbligatori e rispettano NF18:
 * lettere, anche accentate, spazi, apostrofi e trattini.
 * @invariant Il piano è compreso tra 0 e 9.
 * @invariant La capienza è compresa tra 1 e 9999.
 */
public class Aula implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int codice;
    private String nome;
    private String edificio;
    private int piano;
    private int capienza;

    /**
     * @brief Crea un'aula con i dati indicati.
     *
     * @param[in] codice Codice già assegnato dall'archivio.
     * @param[in] nome Nome dell'aula.
     * @param[in] edificio Edificio di appartenenza.
     * @param[in] piano Piano dell'aula, da 0 a 9.
     * @param[in] capienza Numero di posti, da 1 a 9999.
     *
     * @pre Il codice è univoco nell'archivio.
     * @post Se la costruzione riesce, l'aula contiene i dati
     * ricevuti e rispetta le invarianti della classe.
     *
     * @throws IllegalArgumentException Se nome, edificio,
     * piano o capienza non rispettano i vincoli previsti.
     */
    public Aula(int codice, String nome, String edificio,
                int piano, int capienza) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il codice identificativo dell'aula.
     * @return Il codice assegnato alla creazione.
     */
    public int getCodice() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il nome dell'aula.
     * @return Il nome corrente.
     */
    public String getNome() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'edificio di appartenenza.
     * @return L'edificio corrente.
     */
    public String getEdificio() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il piano dell'aula.
     * @return Il piano corrente, compreso tra 0 e 9.
     */
    public int getPiano() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la capienza dell'aula.
     * @return Il numero di posti, compreso tra 1 e 9999.
     */
    public int getCapienza() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Aggiorna i dati modificabili dell'aula.
     *
     * Verifica tutti i nuovi dati prima di applicare le modifiche.
     * Se i dati non sono validi, mantiene i valori precedenti.
     *
     * @param[in] nome Nuovo nome dell'aula.
     * @param[in] edificio Nuovo edificio di appartenenza.
     * @param[in] piano Nuovo piano, da 0 a 9.
     * @param[in] capienza Nuovo numero di posti, da 1 a 9999.
     *
     * @post In caso di successo, nome, edificio, piano e capienza
     * corrispondono ai parametri ricevuti.
     * @post Il codice rimane invariato e le prenotazioni
     * continuano a riferirsi allo stesso oggetto Aula.
     *
     * @throws IllegalArgumentException Se i nuovi dati
     * non rispettano i vincoli previsti.
     */
    public void aggiorna(String nome, String edificio,
                         int piano, int capienza) {
        throw new UnsupportedOperationException("Da implementare");
    }
}