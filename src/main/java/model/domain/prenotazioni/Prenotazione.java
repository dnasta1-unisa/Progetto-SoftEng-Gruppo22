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
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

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
 * I servizi applicativi controllano giorni prenotabili,
 * disponibilità, sovrapposizioni e preavviso minimo.
 *
 * @invariant Aula, docente, data e orari non sono nulli.
 * @invariant L'intervallo occupa una o più fasce consecutive di un'ora,
 * dalle 08:30 alle 18:30, con estremi alla mezz'ora esatta.
 * @invariant Il tipo di attività appartiene all'insieme dei valori
 * ammessi: Lezione, Seminario, Esame, Altro.
 * @invariant La denominazione contiene da 1 a 50 caratteri
 * e rispetta il formato previsto da NF19.
 */
public class Prenotazione implements Serializable {

    private static final long serialVersionUID = 1L;

    /** @brief Tipi di attività ammessi per una prenotazione. */
    private static final List<String> TIPI_ATTIVITA =
            Collections.unmodifiableList(Arrays.asList(
                    "Lezione", "Seminario", "Esame", "Altro"));

    private static final Pattern DENOMINAZIONE_VALIDA =
            Pattern.compile("[\\p{L}\\p{Nd} '‘’-]{1,50}");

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
     * i dati dell'attività non sono validi oppure gli orari non delimitano
     * una o più fasce prenotabili consecutive.
     */
    public Prenotazione(long idPrenotazione, Aula aula, Docente docente,
                        String tipoAttivita, String denominazioneAttivita,
                        LocalDate data, LocalTime oraInizio, LocalTime oraFine,
                        SeriePrenotazioni serie) {
        if (docente == null || data == null) {
            throw new IllegalArgumentException("Docente e data sono obbligatori.");
        }
        if (!intervalloDiFasceValido(oraInizio, oraFine)) {
            throw new IllegalArgumentException("Intervallo orario della prenotazione non valido.");
        }
        this.idPrenotazione = idPrenotazione;
        this.docente = docente;
        this.data = data;
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
        this.serie = serie;
        impostaAttivita(aula, tipoAttivita, denominazioneAttivita);
    }

    /**
     * @brief Verifica la griglia oraria comune a prenotazioni e serie (RF5, RF6.7).
     * @param[in] oraInizio Estremo iniziale dell'intervallo.
     * @param[in] oraFine Estremo finale dell'intervallo.
     * @return true se gli estremi, al minuto 30 esatto tra le 08:30 e le 18:30,
     * delimitano una o più fasce consecutive di un’ora. Restituisce
     * false anche quando uno dei due orari è null.
     */
    public static boolean intervalloDiFasceValido(LocalTime oraInizio, LocalTime oraFine) {
        return estremoDiFasciaValido(oraInizio) && estremoDiFasciaValido(oraFine)
                && oraFine.isAfter(oraInizio);
    }

    /** @brief Verifica che l'orario cada su un confine delle fasce di RF5. */
    private static boolean estremoDiFasciaValido(LocalTime ora) {
        return ora != null && ora.getHour() >= 8 && ora.getHour() <= 18
                && ora.getMinute() == 30 && ora.getSecond() == 0 && ora.getNano() == 0;
    }

    /**
     * @brief Restituisce l'identificativo della prenotazione.
     * @return L'identificativo assegnato alla creazione.
     */
    public long getIdPrenotazione() {
        return idPrenotazione;
    }

    /**
     * @brief Restituisce l'aula associata.
     * @return L'aula corrente della prenotazione.
     */
    public Aula getAula() {
        return aula;
    }

    /**
     * @brief Restituisce il docente responsabile.
     * @return Il docente associato alla prenotazione.
     */
    public Docente getDocente() {
        return docente;
    }

    /**
     * @brief Restituisce il tipo di attività.
     * @return Il tipo corrente dell'attività.
     */
    public String getTipoAttivita() {
        return tipoAttivita;
    }

    /**
     * @brief Restituisce la denominazione dell'attività.
     * @return La denominazione corrente.
     */
    public String getDenominazioneAttivita() {
        return denominazioneAttivita;
    }

    /**
     * @brief Restituisce la data della prenotazione.
     * @return Il giorno dell'attività.
     */
    public LocalDate getData() {
        return data;
    }

    /**
     * @brief Restituisce l'ora di inizio.
     * @return L'orario iniziale della prenotazione.
     */
    public LocalTime getOraInizio() {
        return oraInizio;
    }

    /**
     * @brief Restituisce l'ora di fine.
     * @return L'orario finale della prenotazione.
     */
    public LocalTime getOraFine() {
        return oraFine;
    }

    /**
     * @brief Restituisce l'eventuale serie di appartenenza.
     * @return La serie, oppure Optional.empty()
     * se la prenotazione è singola.
     */
    public Optional<SeriePrenotazioni> getSerie() {
        return Optional.ofNullable(serie);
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
        if (istante == null) {
            throw new IllegalArgumentException("L'istante di verifica è obbligatorio.");
        }
        if (iniziata(istante)) {
            throw new IllegalStateException("La prenotazione è già iniziata.");
        }
        impostaAttivita(aula, tipoAttivita, denominazioneAttivita);
    }

    /** @brief Valida tutti i dati modificabili prima di aggiornare l'occorrenza. */
    private void impostaAttivita(Aula aula, String tipoAttivita, String denominazioneAttivita) {
        if (aula == null) {
            throw new IllegalArgumentException("L'aula è obbligatoria.");
        }
        verificaAttivita(tipoAttivita, denominazioneAttivita);
        this.aula = aula;
        this.tipoAttivita = tipoAttivita;
        this.denominazioneAttivita = denominazioneAttivita;
    }

    /**
     * @brief Verifica i dati dell'attività senza creare una prenotazione.
     * @param[in] tipoAttivita Lezione, Seminario, Esame oppure Altro.
     * @param[in] denominazioneAttivita Denominazione da verificare.
     * @throws IllegalArgumentException Se il tipo non è ammesso oppure
     * la denominazione non rispetta NF19.
     */
    public static void verificaAttivita(String tipoAttivita,
                                       String denominazioneAttivita) {
        if (!TIPI_ATTIVITA.contains(tipoAttivita)) {
            throw new IllegalArgumentException("Tipo di attività non valido.");
        }
        if (denominazioneAttivita == null || denominazioneAttivita.trim().isEmpty()
                || !DENOMINAZIONE_VALIDA.matcher(denominazioneAttivita).matches()) {
            throw new IllegalArgumentException("Denominazione dell'attività non valida.");
        }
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
        return !istante.isBefore(data.atTime(oraInizio));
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
        return !istante.isBefore(data.atTime(oraFine));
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
        return iniziata(istante) && !conclusa(istante);
    }
}