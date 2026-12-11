/**
 * @file Docente.java
 * @brief Contiene la classe che rappresenta un docente universitario.
 *
 * @author Gruppo 22
 * @date 2026-12-07
 * @version 0.2
 */

package model.domain.docenti;

import java.io.Serializable;
import java.util.regex.Pattern;

/**
 * @brief Rappresenta un docente universitario.
 *
 * Conserva nome, cognome ed e-mail istituzionale.
 * L'e-mail identifica il docente e non è modificabile.
 * Il controllo della sua unicità nell'archivio è affidato
 * ad AnagraficaService.
 *
 * @invariant Nome e cognome sono obbligatori e rispettano NF17:
 * lettere, anche accentate, spazi, apostrofi e trattini.
 * @invariant L'e-mail è obbligatoria, valida e appartiene
 * al dominio istituzionale unisa.it.
 */
public class Docente implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final Pattern TESTO_ANAGRAFICO =
            Pattern.compile("[ '‘’-]*\\p{L}[\\p{L} '‘’-]*");
    private static final String ATOMO_EMAIL = "[A-Za-z0-9!#$%&'*+/=?^_~{}|`-]+";
    private static final Pattern EMAIL_ISTITUZIONALE = Pattern.compile(
            ATOMO_EMAIL + "(?:\\." + ATOMO_EMAIL + ")*@(?i:unisa\\.it)");

    private String nome;
    private String cognome;
    private final String email;

    /**
     * @brief Crea un docente con i dati indicati.
     *
     * @param[in] nome Nome del docente.
     * @param[in] cognome Cognome del docente.
     * @param[in] email E-mail istituzionale del docente.
     *
     * @pre Il servizio applicativo ha verificato che l'e-mail
     * non sia già assegnata a un altro docente nell'archivio.
     * @post Se la costruzione riesce, il docente contiene
     * i dati ricevuti e rispetta le invarianti della classe.
     *
     * @throws IllegalArgumentException Se nome, cognome
     * o e-mail non rispettano i vincoli previsti.
     */
    public Docente(String nome, String cognome, String email) {
        if (email == null || !EMAIL_ISTITUZIONALE.matcher(email).matches()
                || email.indexOf('@') > 64) {
            throw new IllegalArgumentException("E-mail istituzionale non valida.");
        }
        this.email = email;
        aggiorna(nome, cognome);
    }

    /**
     * @brief Restituisce il nome del docente.
     * @return Il nome corrente.
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Restituisce il cognome del docente.
     * @return Il cognome corrente.
     */
    public String getCognome() {
        return cognome;
    }

    /**
     * @brief Restituisce l'e-mail istituzionale del docente.
     * @return L'e-mail assegnata alla creazione.
     */
    public String getEmail() {
        return email;
    }

    /**
     * @brief Aggiorna il nome e il cognome del docente.
     *
     * Verifica entrambi i nuovi dati prima di applicare le modifiche.
     * Se i dati non sono validi, mantiene i valori precedenti.
     *
     * @param[in] nome Nuovo nome del docente.
     * @param[in] cognome Nuovo cognome del docente.
     *
     * @post In caso di successo, nome e cognome corrispondono
     * ai parametri ricevuti.
     * @post L'e-mail rimane invariata e le prenotazioni
     * continuano a riferirsi allo stesso oggetto Docente.
     *
     * @throws IllegalArgumentException Se il nuovo nome
     * o il nuovo cognome non rispettano NF17.
     */
    public final void aggiorna(String nome, String cognome) {
        if (nome == null || !TESTO_ANAGRAFICO.matcher(nome).matches()) {
            throw new IllegalArgumentException("Nome del docente non valido.");
        }
        if (cognome == null || !TESTO_ANAGRAFICO.matcher(cognome).matches()) {
            throw new IllegalArgumentException("Cognome del docente non valido.");
        }
        this.nome = nome;
        this.cognome = cognome;
    }
    
}