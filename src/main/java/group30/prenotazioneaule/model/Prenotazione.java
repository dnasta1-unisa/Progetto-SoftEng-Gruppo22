/**
 * @file Prenotazione.java
 * @brief Contiene la classe che rappresenta una prenotazione.
 *
 * @author Group22
 * @date 2026-12-05
 * @version 0.1
 */

package group30.prenotazioneaule.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Optional;

/**
 * @brief Rappresenta una prenotazione singola o un'occorrenza ricorrente.
 *
 * Associa un'aula, un docente e un'attività a una data
 * e a un intervallo orario.
 *
 * @invariant Identificativo, riferimento al docente, data,
 * orari e appartenenza alla serie non cambiano.
 * @invariant Aula, docente, data e orari non sono nulli.
 * @invariant L'ora di fine è successiva all'ora di inizio.
 * @invariant I dati dell'attività rispettano NF19.
 *
 * I servizi applicativi verificano disponibilità, sovrapposizioni
 * e preavviso minimo per la registrazione.
 *
 * @note Scheletro di progettazione: costruttore e metodi sono
 * ancora da implementare. I commenti descrivono il comportamento previsto.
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
     * @param[in] idPrenotazione Identificativo già assegnato dall'applicazione.
     * @param[in] aula Aula da prenotare.
     * @param[in] docente Docente responsabile dell'attività.
     * @param[in] tipoAttivita Tipo dell'attività.
     * @param[in] denominazioneAttivita Nome dell'attività.
     * @param[in] data Giorno della prenotazione.
     * @param[in] oraInizio Ora di inizio.
     * @param[in] oraFine Ora di fine.
     * @param[in] serie Serie di appartenenza; null per una prenotazione singola.
     *
     * @pre L'identificativo è univoco nell'archivio.
     * @pre Aula e docente sono presenti nell'archivio.
     * @pre I dati rispettano i formati e i vincoli previsti.
     * @pre Se presente, la serie è compatibile con data e orari.
     * @pre Il servizio applicativo ha verificato i vincoli
     * necessari alla registrazione.
     * @post Se la costruzione termina correttamente, la prenotazione
     * contiene i dati forniti e rispetta le invarianti.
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
     * @brief Restituisce il tipo dell'attività.
     * @return Il tipo corrente dell'attività.
     */
    public String getTipoAttivita() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la denominazione dell'attività.
     * @return Il nome corrente dell'attività.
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
     * @return La serie, oppure Optional.empty() per una prenotazione singola.
     */
    public Optional<SeriePrenotazioni> getSerie() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Aggiorna i soli dati modificabili della prenotazione.
     *
     * @param aula Nuova aula.
     * @param tipoAttivita Nuovo tipo di attività.
     * @param denominazioneAttivita Nuovo nome dell'attività.
     * @param istante Istante rispetto al quale verificare l'inizio.
     *
     * @pre I parametri sono validi e istante non è nullo.
     * @pre La prenotazione non è ancora iniziata.
     * @pre Il servizio applicativo ha verificato la disponibilità
     * della nuova aula, se diversa da quella corrente.
     * @post Se l'operazione termina correttamente, aula, tipo
     * e denominazione corrispondono ai parametri ricevuti.
     * @post Identificativo, docente, data, orari e serie restano invariati.
     * @post Le altre prenotazioni della serie restano invariate.
     *
     * I nuovi dati vengono verificati prima dell'aggiornamento,
     * evitando modifiche parziali in caso di errore.
     */
    public void aggiorna(Aula aula, String tipoAttivita,
                         String denominazioneAttivita,
                         LocalDateTime istante) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Verifica se l'istante di inizio è stato raggiunto.
     *
     * @param istante Istante da confrontare con l'inizio dell'attività.
     * @pre istante non è nullo.
     * @return true se istante è uguale o successivo all'inizio;
     * false altrimenti.
     */
    public boolean iniziata(LocalDateTime istante) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Verifica se l'istante di fine è stato raggiunto.
     *
     * @param istante Istante da confrontare con la fine dell'attività.
     * @pre istante non è nullo.
     * @return true se istante è uguale o successivo alla fine;
     * false altrimenti.
     */
    public boolean conclusa(LocalDateTime istante) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Verifica la sovrapposizione temporale con un intervallo.
     *
     * @param inizio Inizio dell'intervallo da confrontare.
     * @param fine Fine dell'intervallo da confrontare.
     *
     * @pre Gli estremi non sono nulli e fine è successivo a inizio.
     * @return true se gli intervalli condividono una porzione di tempo;
     * false altrimenti.
     *
     * La coincidenza tra la fine di un intervallo e l'inizio
     * dell'altro non costituisce sovrapposizione.
     */
    public boolean sovrapposta(LocalDateTime inizio, LocalDateTime fine) {
        throw new UnsupportedOperationException("Da implementare");
    }
}