/**
 * @file Aula.java
 * @brief Contiene la classe che rappresenta un'aula universitaria.
 *
 * @author Gruppo 22
 * @date 2026-12-07
 * @version 0.2
 */

package model.domain.aule;

import java.io.Serializable;
import java.util.regex.Pattern;

/**
 * @brief Rappresenta un'aula universitaria.
 *
 * Conserva codice, nome, edificio, piano e capienza.
 * Il codice viene assegnato dall'archivio e non è modificabile.
 *
 * @invariant Nome ed edificio sono obbligatori e rispettano NF18:
 * lettere, anche accentate, cifre, spazi, apostrofi e trattini.
 * Entrambi devono contenere almeno una lettera o una cifra.
 * @invariant Il piano è compreso tra 0 e 9.
 * @invariant La capienza è compresa tra 1 e 9999.
 */
public class Aula implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final Pattern TESTO_ANAGRAFICO =
            Pattern.compile("[ '‘’-]*[\\p{L}\\p{Nd}][\\p{L}\\p{Nd} '‘’-]*");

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
        this.codice = codice;
        aggiorna(nome, edificio, piano, capienza);
    }

    /**
     * @brief Restituisce il codice identificativo dell'aula.
     * @return Il codice assegnato alla creazione.
     */
    public int getCodice() {
        return codice;
    }

    /**
     * @brief Restituisce il nome dell'aula.
     * @return Il nome corrente.
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Restituisce l'edificio di appartenenza.
     * @return L'edificio corrente.
     */
    public String getEdificio() {
        return edificio;
    }

    /**
     * @brief Restituisce il piano dell'aula.
     * @return Il piano corrente, compreso tra 0 e 9.
     */
    public int getPiano() {
        return piano;
    }

    /**
     * @brief Restituisce la capienza dell'aula.
     * @return Il numero di posti, compreso tra 1 e 9999.
     */
    public int getCapienza() {
        return capienza;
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
    public final void aggiorna(String nome, String edificio, int piano, int capienza) {
        
        if (nome == null || !TESTO_ANAGRAFICO.matcher(nome).matches()) {
            throw new IllegalArgumentException("Nome dell'aula non valido.");
        }
        if (edificio == null || !TESTO_ANAGRAFICO.matcher(edificio).matches()) {
            throw new IllegalArgumentException("Nome dell'edificio non valido.");
        }
        if (piano < 0 || piano > 9) {
            throw new IllegalArgumentException("Il piano deve essere compreso tra 0 e 9.");
        }
        if (capienza < 1 || capienza > 9999) {
            throw new IllegalArgumentException("La capienza deve essere compresa tra 1 e 9999.");
        }
        this.nome = nome;
        this.edificio = edificio;
        this.piano = piano;
        this.capienza = capienza;
    }
    
}