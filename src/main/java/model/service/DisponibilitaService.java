/**
 * @file DisponibilitaService.java
 * @brief Contiene il service che verifica la disponibilità di aule e docenti.
 *
 * @author Gruppo 22
 * @date 2026-12-07
 * @version 0.1
 */

package model.service;

import persistence.archiviooperativo.Archivio;
import model.domain.prenotazioni.Prenotazione;
import model.dto.DatiPrenotazione;
import model.dto.Esito;
import model.dto.Fascia;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.IntFunction;
import java.util.function.Predicate;

/**
 * @brief Verifica la validità dei giorni e degli intervalli e controlla
 * la disponibilità di aule e docenti.
 *
 * @invariant Il controllo delle sovrapposizioni applica la stessa regola
 * alle prenotazioni delle aule e agli impegni dei docenti.
 *
 * Due intervalli si sovrappongono quando l'inizio del primo precede
 * la fine del secondo e l'inizio del secondo precede la fine del primo.
 * Intervalli consecutivi, in cui la fine del primo coincide con l'inizio
 * del secondo, non costituiscono una sovrapposizione.
 */
public class DisponibilitaService {

    private static final LocalTime APERTURA = LocalTime.of(8, 30);
    private static final LocalTime CHIUSURA = LocalTime.of(18, 30);

    private final Archivio archivio;
    private final IntFunction<Set<LocalDate>> festivita;

    /**
     * @brief Crea il service con l'archivio e le date festive adottate
     * dal sistema.
     *
     * @param[in] archivio Archivio condiviso dell'applicazione.
     * @param[in] festivita Insieme delle date festive adottate dal sistema.
     *
     * @pre I parametri ricevuti sono valorizzati. Il calendario locale
     * copre tutte le date sottoposte al servizio.
     * @throws NullPointerException Se manca l'archivio o il calendario.
     * @post Se la costruzione termina correttamente, il service dispone
     * dell'archivio e delle date festive ricevuti.
     */
    public DisponibilitaService(Archivio archivio,
                                Set<LocalDate> festivita) {
        this.archivio = Objects.requireNonNull(archivio, "archivio");
        Set<LocalDate> copia = new HashSet<>(Objects.requireNonNull(festivita, "festivita"));
        this.festivita = anno -> copia;
    }

    /**
     * @brief Inizializza il calendario locale e calcola gli altri anni su richiesta.
     * @param[in] archivio Archivio condiviso.
     * @param[in] anno Anno iniziale.
     * @param[in] calendario Funzione che restituisce le festività di un anno.
     */
    public DisponibilitaService(Archivio archivio, int anno,
                                IntFunction<Set<LocalDate>> calendario) {
        this.archivio = Objects.requireNonNull(archivio, "archivio");
        Objects.requireNonNull(calendario, "calendario");
        Set<LocalDate> iniziali = new HashSet<>(calendario.apply(anno));
        this.festivita = richiesto -> richiesto == anno ? iniziali : calendario.apply(richiesto);
    }

    /**
     * @brief Verifica se la data indicata consente prenotazioni.
     *
     * @param[in] data Data da verificare.
     * @return true se la data è compresa tra lunedì e venerdì e non è
     * una festività; false altrimenti.
     *
     * @pre La data è valorizzata.
     * @post Il risultato indica se la data è prenotabile secondo i criteri
     * adottati dal sistema.
     */
    public boolean giornoPrenotabile(LocalDate data) {
        return data != null && data.getDayOfWeek() != DayOfWeek.SATURDAY
                && data.getDayOfWeek() != DayOfWeek.SUNDAY && !festivita.apply(data.getYear()).contains(data);
    }

    /**
     * @brief Verifica che il giorno e l'intervallo rispettino i vincoli
     * di prenotazione.
     *
     * L'intervallo deve occupare una o più fasce orarie consecutive
     * della durata di un'ora, tra le 08:30 e le 18:30 della stessa giornata.
     *
     * @param[in] data Data dell'intervallo.
     * @param[in] inizio Orario di inizio dell'intervallo.
     * @param[in] fine Orario di fine dell'intervallo.
     * @return true se il giorno è prenotabile e l'intervallo rispetta
     * i vincoli; false altrimenti.
     *
     * @pre I parametri ricevuti sono valorizzati. Il calendario locale
     * copre tutte le date sottoposte al servizio.
     * @throws NullPointerException Se manca l'archivio o il calendario.
     * @post Il risultato indica se l'intervallo è valido secondo
     * i vincoli temporali del sistema.
     */
    public boolean intervalloValido(LocalDate data,
                                    LocalTime inizio,
                                    LocalTime fine) {
        return giornoPrenotabile(data) && Prenotazione.intervalloDiFasceValido(inizio, fine);
    }

    /**
     * @brief Restituisce le fasce orarie occupate e disponibili per un'aula.
     *
     * @param[in] codiceAula Codice identificativo dell'aula.
     * @param[in] data Data per cui verificare la disponibilità.
     * @return In caso di successo, dieci fasce ordinate e non modificabili.
     * In caso di aula inesistente o giornata non prenotabile, un esito
     * di errore con il motivo e valore assente.
     *
     * @pre La data è valorizzata.
     * @post Le fasce restituite si riferiscono all'aula e alla data indicati.
     */
    public Esito<List<Fascia>> disponibilita(int codiceAula,
                                             LocalDate data) {
        if (!archivio.trovaAula(codiceAula).isPresent()) {
            return new Esito<>(Esito.Stato.ERRORE, "Aula inesistente, cerca un nuovo codice", null);
        }
        if (data == null) {
            return new Esito<>(Esito.Stato.ERRORE, "Selezionare una data.", null);
        }
        if (!giornoPrenotabile(data)) {
            return new Esito<>(Esito.Stato.ERRORE, "Giornata non prenotabile.", null);
        }

        List<Prenotazione> giornaliere = new ArrayList<>();
        for (Prenotazione p : archivio.getPrenotazioni()) {
            if (p.getAula().getCodice() == codiceAula && data.equals(p.getData())) {
                giornaliere.add(p);
            }
        }

        List<Fascia> fasce = new ArrayList<>();
        
        for (LocalTime ora = APERTURA; ora.isBefore(CHIUSURA); ora = ora.plusHours(1)) {
            LocalTime fine = ora.plusHours(1);
            LocalDateTime inizioFascia = data.atTime(ora);
            LocalDateTime fineFascia = data.atTime(fine);
            
            DatiPrenotazione occupante = null;
            for (Prenotazione p : giornaliere) {
                if (sovrapposta(p, inizioFascia, fineFascia)) {
                    occupante = DatiPrenotazione.convertiInDati(p);
                    break;
                }
            }
            fasce.add(new Fascia(ora, fine, occupante != null, occupante));
        }
        return new Esito<>(Esito.Stato.SUCCESSO, "Disponibilità verificata.",
                Collections.unmodifiableList(fasce));
    }

    /**
     * @brief Verifica se un'aula è libera nell'intervallo richiesto.
     *
     * L'eventuale prenotazione identificata da idDaEscludere non viene
     * considerata nel controllo delle sovrapposizioni.
     *
     * @param[in] codiceAula Codice identificativo dell'aula.
     * @param[in] inizio Istante di inizio dell'intervallo richiesto.
     * @param[in] fine Istante di fine dell'intervallo richiesto.
     * @param[in] idDaEscludere Identificativo della prenotazione da
     * escludere, oppure null se non deve essere esclusa alcuna prenotazione.
     * @return true se non risultano prenotazioni sovrapposte; false altrimenti.
     *
     * @pre La risorsa è registrata e l'intervallo è già stato validato.
     * @note Il metodo restituisce false anche per risorsa assente, estremi nulli,
     * coincidenti o invertiti.
     * @post Il risultato indica se l'aula è disponibile nell'intervallo,
     * ignorando l'eventuale prenotazione esclusa.
     */
    public boolean aulaDisponibile(int codiceAula,
                                   LocalDateTime inizio,
                                   LocalDateTime fine,
                                   Long idDaEscludere) {
        return archivio.trovaAula(codiceAula).isPresent()
                && senzaConflitti(inizio, fine, idDaEscludere,
                        p -> p.getAula().getCodice() == codiceAula);
    }

    /**
     * @brief Verifica se un docente è libero nell'intervallo richiesto.
     *
     * L'eventuale prenotazione identificata da idDaEscludere non viene
     * considerata nel controllo delle sovrapposizioni.
     *
     * @param[in] email E-mail del docente da verificare.
     * @param[in] inizio Istante di inizio dell'intervallo richiesto.
     * @param[in] fine Istante di fine dell'intervallo richiesto.
     * @param[in] idDaEscludere Identificativo della prenotazione da
     * escludere, oppure null se non deve essere esclusa alcuna prenotazione.
     * @return true se il docente non ha impegni incompatibili; false altrimenti.
     *
     * @pre La risorsa è registrata e l'intervallo è già stato validato.
     * @note Il metodo restituisce false anche per risorsa assente, estremi nulli,
     * coincidenti o invertiti.
     * @post Il risultato indica se il docente è disponibile nell'intervallo,
     * ignorando l'eventuale prenotazione esclusa.
     */
    public boolean docenteDisponibile(String email,
                                     LocalDateTime inizio,
                                     LocalDateTime fine,
                                     Long idDaEscludere) {
        return archivio.trovaDocente(email).isPresent()
                && senzaConflitti(inizio, fine, idDaEscludere,
                        p -> p.getDocente().getEmail().equals(email));
    }

    /** @brief Verifica gli impegni della risorsa, esclusa la prenotazione in modifica. */
    private boolean senzaConflitti(LocalDateTime inizio, LocalDateTime fine,
                                   Long idDaEscludere, Predicate<Prenotazione> riguardaRisorsa) {
        if (inizio == null || fine == null || !fine.isAfter(inizio)) {
            return false;
        }
        for (Prenotazione p : archivio.getPrenotazioni()) {
            if (idDaEscludere != null && p.getIdPrenotazione() == idDaEscludere.longValue()) {
                continue;
            }
            if (riguardaRisorsa.test(p) && sovrapposta(p, inizio, fine)) {
                return false;
            }
        }
        return true;
    }

    /** @brief Confronta due intervalli con inizio incluso e fine esclusa. */
    private static boolean sovrapposta(Prenotazione p, LocalDateTime inizio, LocalDateTime fine) {
        return inizio.isBefore(p.getData().atTime(p.getOraFine()))
                && p.getData().atTime(p.getOraInizio()).isBefore(fine);
    }
}