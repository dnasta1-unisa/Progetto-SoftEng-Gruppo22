/**
 * @file Aula.java
 * @brief Contiene la classe che rappresenta un'aula universitaria.
 *
 * @author Group22
 * @date 2026-12-05
 * @version 0.1
 */

package group30.prenotazioneaule.model;

import java.io.Serializable;

/**
 * @brief Rappresenta un'aula con i suoi dati identificativi e descrittivi.
 *
 * @invariant Il codice identificativo non cambia.
 * @invariant Nome ed edificio rispettano il formato previsto da NF18.
 * @invariant Il piano è compreso tra 0 e 9.
 * @invariant La capienza è compresa tra 1 e 9999.
 *
 * 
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
     * @param[in] codice Codice già assegnato dall'applicazione.
     * @param[in] nome Nome dell'aula.
     * @param[in] edificio Edificio di appartenenza.
     * @param[in] piano Piano dell'aula, da 0 a 9.
     * @param[in] capienza Numero di posti, da 1 a 9999.
     *
     * @pre Il codice è univoco nell'archivio.
     * @pre Nome ed edificio rispettano il formato previsto da NF18.
     * @pre Piano e capienza rispettano gli intervalli indicati.
     * @post Se la costruzione termina correttamente, l'aula contiene
     * i dati forniti e rispetta le invarianti.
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
     * @return Il nome dell'edificio.
     */
    public String getEdificio() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il piano dell'aula.
     * @return Il piano corrente.
     */
    public int getPiano() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la capienza dell'aula.
     * @return Il numero di posti.
     */
    public int getCapienza() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Aggiorna i dati descrittivi mantenendo invariato il codice.
     *
     * @param[in] nome Nuovo nome dell'aula.
     * @param[in] edificio Nuovo edificio di appartenenza.
     * @param[in] piano Nuovo piano, da 0 a 9.
     * @param[in] capienza Nuova capienza, da 1 a 9999.
     *
     * @pre I nuovi dati rispettano i vincoli previsti da NF18.
     * @post Se l'operazione termina correttamente, i dati descrittivi
     * corrispondono ai parametri ricevuti.
     * @post Il codice e i collegamenti con le prenotazioni restano invariati.
     *
     * I dati vengono verificati prima dell'aggiornamento, evitando
     * modifiche parziali in caso di errore.
     */
    public void aggiornaDati(String nome, String edificio,
                            int piano, int capienza) {
        throw new UnsupportedOperationException("Da implementare");
    }
}