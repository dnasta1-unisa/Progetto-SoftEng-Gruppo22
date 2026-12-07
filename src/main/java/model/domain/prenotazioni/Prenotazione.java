/**
 * @file Prenotazione.java
 * @brief Contiene la classe che rappresenta una prenotazione.
 *
 * @author Gruppo 22
 * @date 2026-12-07
 * @version 0.2
 */

package model.domain.prenotazioni;

import model.domain.docenti.Docente;
import model.domain.aule.Aula;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Optional;

/**
 * @brief Rappresenta una prenotazione singola oppure
 * una singola occorrenza di una serie ricorrente.
 *
 * Associa un'aula, un docente e un'attività a una data
 * e a un intervallo orario della stessa giornata.
 *
 * Identificativo, riferimento al docente, data, orari
 * e appartenenza alla serie non sono modificabili.
 *
 * I servizi applicativi controllano giorni e fasce prenotabili,
 * disponibilità, sovrapposizioni e preavviso minimo.
 *
 * @invariant Aula, docente, data e orari non sono nulli.
 * @invariant L'ora di fine è successiva all'ora di inizio.
 * @invariant Il tipo di attività è obbligatorio.
 * @invariant La denominazione contiene da 1 a 50 caratteri
 * e rispetta il formato previsto da NF19.
 */
public class Prenotazione implements Serializable {

    private static final long serialVersionUID = 1L;

    private final long idPrenotazione;
    private Aula aula;
    private final Docente docente;
    private String tipoAttivita;
    private String denominazioneAttivita;
    private final LocalDate data;
    private final LocalTime oraInizio;
    private final LocalTime oraFine;
    private final SeriePrenotazioni serie;

    /**
     * @brief Crea una prenotazione con i dati indicati.
     *
     * @param[in] idPrenotazione Identificativo assegnato dall'archivio.
     * @param[in] aula Aula da prenotare.
     * @param[in] docente Docente responsabile dell'attività.
     * @param[in] tipoAttivita Tipo di attività previsto dall'applicazione.
     * @param[in] denominazioneAttivita Denominazione dell'attività.
     * @param[in] data Giorno della prenotazione.
     * @param[in] oraInizio Ora di inizio dell'attività.
     * @param[in] oraFine Ora di fine dell'attività.
     * @param[in] serie Serie di appartenenza;
     * null per una prenotazione singola.
     *
     * @pre L'identificativo è univoco nell'archivio.
     * @pre Aula e docente sono presenti nell'archivio.
     * @pre Se presente, la serie è coerente con data e orari.
     * @pre Il servizio ha verificato i vincoli applicativi
     * necessari alla registrazione.
     * @post Se la costruzione riesce, la prenotazione contiene
     * i dati ricevuti e rispetta le invarianti della classe.
     *
     * @throws IllegalArgumentException Se mancano dati obbligatori,
     * i dati dell'attività non sono validi oppure l'ora di fine
     * non è successiva all'ora di inizio.
     */
    public Prenotazione(long idPrenotazione, Aula aula, Docente docente,
                        String tipoAttivita, String denominazioneAttivita,
                        LocalDate data, LocalTime oraInizio, LocalTime oraFine,
                        SeriePrenotazioni serie) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'identificativo della prenotazione.
     * @return L'identificativo assegnato alla creazione.
     */
    public long getIdPrenotazione() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'aula associata.
     * @return L'aula corrente della prenotazione.
     */
    public Aula getAula() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il docente responsabile.
     * @return Il docente associato alla prenotazione.
     */
    public Docente getDocente() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il tipo di attività.
     * @return Il tipo corrente dell'attività.
     */
    public String getTipoAttivita() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la denominazione dell'attività.
     * @return La denominazione corrente.
     */
    public String getDenominazioneAttivita() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la data della prenotazione.
     * @return Il giorno dell'attività.
     */
    public LocalDate getData() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'ora di inizio.
     * @return L'orario iniziale della prenotazione.
     */
    public LocalTime getOraInizio() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'ora di fine.
     * @return L'orario finale della prenotazione.
     */
    public LocalTime getOraFine() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'eventuale serie di appartenenza.
     * @return La serie, oppure Optional.empty()
     * se la prenotazione è singola.
     */
    public Optional<SeriePrenotazioni> getSerie() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Aggiorna aula, tipo e denominazione dell'attività.
     *
     * Verifica che la prenotazione non sia iniziata
     * e controlla i nuovi dati prima di applicare le modifiche.
     * In caso di errore mantiene i valori precedenti.
     *
     * @param[in] aula Nuova aula.
     * @param[in] tipoAttivita Nuovo tipo di attività.
     * @param[in] denominazioneAttivita Nuova denominazione.
     * @param[in] istante Istante corrente fornito dal servizio.
     *
     * @pre Il servizio ha verificato che la nuova aula sia
     * registrata e, se diversa dalla precedente, disponibile.
     * @post In caso di successo, aula, tipo e denominazione
     * corrispondono ai parametri ricevuti.
     * @post Identificativo, docente, data, orari e serie
     * rimangono invariati.
     * @post Le altre occorrenze della serie rimangono invariate.
     *
     * @throws IllegalArgumentException Se i dati ricevuti
     * non sono validi oppure istante è null.
     * @throws IllegalStateException Se la prenotazione
     * è già iniziata.
     */
    public void aggiorna(Aula aula, String tipoAttivita,
                         String denominazioneAttivita,
                         LocalDateTime istante) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Verifica se è stato raggiunto l'inizio dell'attività.
     *
     * @param[in] istante Istante da confrontare con l'inizio.
     * @pre istante non è null.
     * @return true se istante è uguale o successivo all'inizio;
     * false altrimenti. Rimane true anche dopo la conclusione.
     */
    public boolean iniziata(LocalDateTime istante) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Verifica se è stata raggiunta la fine dell'attività.
     *
     * @param[in] istante Istante da confrontare con la fine.
     * @pre istante non è null.
     * @return true se istante è uguale o successivo alla fine;
     * false altrimenti.
     */
    public boolean conclusa(LocalDateTime istante) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Verifica se l'attività si sta svolgendo.
     *
     * @param[in] istante Istante da verificare.
     * @pre istante non è null.
     * @return true se l'inizio è stato raggiunto
     * e la fine non è ancora stata raggiunta;
     * false altrimenti.
     */
    public boolean inCorso(LocalDateTime istante) {
        throw new UnsupportedOperationException("Da implementare");
    }
}