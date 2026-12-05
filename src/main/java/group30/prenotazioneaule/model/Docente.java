/**
 * @file Docente.java
 * @brief Contiene la classe che rappresenta un docente universitario.
 *
 * @author Group22
 * @date 2026-12-05
 * @version 0.1
 */

package group30.prenotazioneaule.model;

import java.io.Serializable;

/**
 * @brief Rappresenta un docente con i suoi dati anagrafici.
 *
 * @invariant L'identificativo interno non cambia.
 * @invariant Nome e cognome rispettano il formato previsto da NF17.
 * @invariant L'e-mail è valida e appartiene al dominio unisa.it.
 *
 * Il controllo dell'unicità dell'e-mail nell'archivio
 * è affidato ad AnagraficaService.
 *
 * @note Scheletro di progettazione: costruttore e metodi sono
 * ancora da implementare. I commenti descrivono il comportamento previsto.
 */
public class Docente implements Serializable {

    //private static final long serialVersionUID = 1L;  cosa sei?????????????????

    private String nome;
    private String cognome;
    private String email;

    /**
     * @brief Crea un docente con i dati indicati.
     *
     * @param[in] nome Nome del docente.
     * @param[in] cognome Cognome del docente.
     * @param[in] email E-mail istituzionale del docente.
     *
     * @pre L'identificativo è univoco nell'archivio.
     * @pre I dati rispettano il formato previsto da NF17.
     * @pre L'e-mail non è assegnata a un altro docente dell'archivio.
     * @post Se la costruzione termina correttamente, il docente
     * contiene i dati forniti e rispetta le invarianti.
     */
    public Docente(String nome,
                   String cognome, String email) {
        throw new UnsupportedOperationException("Da implementare");
    }


    /**
     * @brief Restituisce il nome del docente.
     * @return Il nome corrente.
     */
    public String getNome() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il cognome del docente.
     * @return Il cognome corrente.
     */
    public String getCognome() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'e-mail istituzionale del docente.
     * @return L'e-mail corrente.
     */
    public String getEmail() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Aggiorna i dati anagrafici mantenendo invariato l'identificativo.
     *
     * @param[in] nome Nuovo nome del docente.
     * @param[in] cognome Nuovo cognome del docente.
     * @param[in] email Nuova e-mail istituzionale.
     *
     * @pre I nuovi dati rispettano il formato previsto da NF17.
     * @pre AnagraficaService ha verificato che la nuova e-mail
     * non appartenga a un altro docente dell'archivio.
     * @post Se l'operazione termina correttamente, i dati anagrafici
     * corrispondono ai parametri ricevuti.
     * @post L'identificativo e i collegamenti con le prenotazioni
     * restano invariati.
     *
     * I dati vengono verificati prima dell'aggiornamento, evitando
     * modifiche parziali in caso di errore.
     */
    public void aggiorna(String nome, String cognome, String email) {
        throw new UnsupportedOperationException("Da implementare");
    }
}