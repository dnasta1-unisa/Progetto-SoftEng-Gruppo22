/**
 * @file AnagraficaService.java
 * @brief Contiene il servizio per la consultazione e la gestione
 *        delle aule e dei docenti.
 *
 * @author Gruppo 22
 * @date 2026-12-07
 * @version 0.1
 */

package model.service;

import model.domain.aule.Aula;
import model.domain.docenti.Docente;
import model.domain.prenotazioni.Prenotazione;
import persistence.archiviooperativo.Variazione;
import persistence.archiviooperativo.Archivio;
import model.dto.DatiAula;
import model.dto.DatiDocente;
import model.dto.DatiPrenotazione;
import model.dto.Fascia;
import model.dto.Esito;
import model.dto.FiltroAule;
import model.dto.FiltroDocenti;
import model.dto.PianoCancellazione;
import model.dto.Selezione;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * @brief Gestisce le operazioni anagrafiche su aule e docenti.
 *
 * @invariant Il servizio opera sull'archivio condiviso ricevuto
 * alla costruzione.
 * @invariant I riferimenti ai servizi e all'orologio non cambiano
 * dopo la costruzione.
 */
public class AnagraficaService {

    private final Archivio archivio;
    private final DisponibilitaService disponibilita;
    private final Clock clock;

    /**
     * @brief Crea il servizio con l'archivio condiviso e i riferimenti
     * necessari.
     *
     * @param[in] archivio Archivio condiviso dell'applicazione.
     * @param[in] disponibilita Servizio usato per filtrare le aule
     * per data ed eventuale intervallo orario.
     * @param[in] clock Orologio usato per le verifiche temporali.
     *
     * @pre I riferimenti ricevuti sono validi.
     * @post Se la costruzione termina correttamente, il servizio conserva
     * i riferimenti ricevuti.
     */
    public AnagraficaService(Archivio archivio,
                             DisponibilitaService disponibilita,
                             Clock clock) {
        this.archivio = Objects.requireNonNull(archivio, "archivio");
        this.disponibilita = Objects.requireNonNull(disponibilita, "disponibilita");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /**
     * @brief Cerca le aule applicando i criteri indicati.
     *
     * Con la sola data basta una fascia libera. Se sono indicati gli orari,
     * l'aula deve essere libera per l'intero intervallo richiesto.
     *
     * @param[in] filtro Criteri di ricerca delle aule.
     * @return Esito contenente l'elenco delle aule trovate, ordinato
     * per edificio, piano e nome.
     *
     * @post L'archivio non viene modificato.
     */
    public Esito<List<DatiAula>> cercaAule(FiltroAule filtro) {
        if (filtro == null) {
            return errore("Filtro aule mancante.");
        }
        Integer codice = filtro.getCodice();
        Integer min = filtro.getCapienzaMin();
        Integer max = filtro.getCapienzaMax();
        LocalDate data = filtro.getData();
        boolean conOrari = filtro.getOraInizio() != null || filtro.getOraFine() != null;

        if (min != null && max != null && min > max) {
            return errore("La capienza minima supera la massima.");
        }
        if (conOrari && (data == null || filtro.getOraInizio() == null
                || filtro.getOraFine() == null)) {
            return errore("Indicare data, ora di inizio e ora di fine.");
        }
        if (codice != null && !archivio.trovaAula(codice).isPresent()) {
            return new Esito<>(Esito.Stato.SUCCESSO,
                    "Aula inesistente, cerca un nuovo codice",
                    Collections.emptyList());
        }
        if (data != null && !disponibilita.giornoPrenotabile(data)) {
            return errore("Giornata non prenotabile.");
        }
        LocalDateTime inizio = null;
        LocalDateTime fine = null;
        if (conOrari) {
            if (!disponibilita.intervalloValido(data, filtro.getOraInizio(), filtro.getOraFine())) {
                return errore("Intervallo orario non valido.");
            }
            inizio = data.atTime(filtro.getOraInizio());
            fine = data.atTime(filtro.getOraFine());
        }

        List<DatiAula> risultati = new ArrayList<>();
        for (Aula aula : archivio.getAule()) {
            if ((codice != null && codice != aula.getCodice())
                    || !contiene(aula.getNome(), filtro.getNome())
                    || !contiene(aula.getEdificio(), filtro.getEdificio())
                    || (min != null && aula.getCapienza() < min)
                    || (max != null && aula.getCapienza() > max)) {
                continue;
            }
            if (conOrari) {
                if (!disponibilita.aulaDisponibile(aula.getCodice(), inizio, fine, null)) {
                    continue;
                }
            } else if (data != null) {
                Esito<List<Fascia>> esito = disponibilita.disponibilita(aula.getCodice(), data);
                if (esito.getStato() != Esito.Stato.SUCCESSO) {
                    return errore(esito.getMessaggio());
                }
                if (esito.getValore().stream().allMatch(Fascia::isOccupata)) {
                    continue;
                }
            }
            risultati.add(DatiAula.convertiInDati(aula));
        }
        risultati.sort(Comparator.comparing(DatiAula::getEdificio, String.CASE_INSENSITIVE_ORDER)
                .thenComparingInt(DatiAula::getPiano)
                .thenComparing(DatiAula::getNome, String.CASE_INSENSITIVE_ORDER));
        String messaggio = risultati.isEmpty()
                ? "Nessuna aula trovata, modificare la ricerca" : "Ricerca completata.";
        return new Esito<>(Esito.Stato.SUCCESSO, messaggio, Collections.unmodifiableList(risultati));
    }

    /**
     * @brief Cerca i docenti per nome e/o cognome oppure tramite
     * e-mail istituzionale.
     *
     * @param[in] filtro Criteri di ricerca dei docenti.
     * @return Esito contenente l'elenco dei docenti trovati, ordinato
     * per cognome e nome.
     *
     * @post L'archivio non viene modificato.
     */
    public Esito<List<DatiDocente>> cercaDocenti(FiltroDocenti filtro) {
        if (filtro == null) {
            return errore("Filtro docenti mancante.");
        }
        String email = filtro.getEmail();
        List<DatiDocente> risultati = new ArrayList<>();
        if (!vuoto(email)) {
            if (!vuoto(filtro.getNome()) || !vuoto(filtro.getCognome())) {
                return errore("Cercare per e-mail oppure per nome e cognome.");
            }
            archivio.trovaDocente(email.trim()).ifPresent(d -> risultati.add(DatiDocente.convertiInDati(d)));
        } else {
            for (Docente docente : archivio.getDocenti()) {
                if (contiene(docente.getNome(), filtro.getNome())
                        && contiene(docente.getCognome(), filtro.getCognome())) {
                    risultati.add(DatiDocente.convertiInDati(docente));
                }
            }
        }
        risultati.sort(Comparator.comparing(DatiDocente::getCognome, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(DatiDocente::getNome, String.CASE_INSENSITIVE_ORDER));
        String messaggio = risultati.isEmpty()
                ? "Nessun docente trovato, modificare la ricerca" : "Ricerca completata.";
        return new Esito<>(Esito.Stato.SUCCESSO, messaggio, Collections.unmodifiableList(risultati));
    }

    /**
     * @brief Inserisce una nuova aula oppure aggiorna un'aula esistente.
     *
     * Impedisce la registrazione di aule aventi lo stesso nome,
     * edificio e piano, indipendentemente dalla capienza.
     * In caso di modifica, l'aula interessata viene esclusa
     * dal controllo di unicità.
     *
     * @param[in] codice Codice dell'aula da aggiornare; se nullo,
     * l'operazione inserisce una nuova aula.
     * @param[in] dati Dati dell'aula.
     *
     * @return Esito dell'inserimento o della modifica dell'aula.
     * @post Se l'operazione termina correttamente, l'aula è inserita
     * o aggiornata nell'archivio.
     * @post In caso di aggiornamento, le prenotazioni associate all'aula
     * restano preservate.
     * @post Se viene rilevato un duplicato, l'archivio resta invariato.
     */
    public Esito<Void> salvaAula(Integer codice, DatiAula dati) {
        if (dati == null || !Objects.equals(codice, dati.getCodice())) {
            return errore("Dati non conformi");
        }
        if (codice != null && !archivio.trovaAula(codice).isPresent()) {
            return errore("Aula inesistente, cerca un nuovo codice");
        }
        if (aulaDuplicata(codice, dati)) {
            return errore("Esiste già un'aula con lo stesso nome, edificio e piano.");
        }

        try {
            if (codice == null) {
                Aula aula = new Aula(archivio.assegnaCodiceAula(),
                        dati.getNome(), dati.getEdificio(),
                        dati.getPiano(), dati.getCapienza());
                archivio.applica(new Variazione.InserisciAula(aula));
            } else {
                archivio.applica(new Variazione.AggiornaAula(codice, dati));
            }
            return new Esito<>(Esito.Stato.SUCCESSO, "Aula salvata.", null);
        } catch (IllegalArgumentException errore) {
            return errore("Dati non conformi");
        } catch (ArithmeticException errore) {
            return errore("Codici aula esauriti.");
        }
    }

    /**
     * @brief Inserisce un nuovo docente oppure aggiorna un docente
     * identificato dalla sua e-mail.
     *
     * @param[in] email E-mail del docente da aggiornare; se nulla,
     * l'operazione inserisce un nuovo docente.
     * @param[in] dati Dati del docente.
     *
     * @return Esito dell'inserimento o della modifica del docente.
     * @post Se l'operazione termina correttamente, il docente è inserito
     * o aggiornato nell'archivio.
     * @post In caso di aggiornamento, l'e-mail del docente resta invariata.
     */
    public Esito<Void> salvaDocente(String email, DatiDocente dati) {
        if (dati == null || (email != null && !email.equals(dati.getEmail()))) {
            return errore("Dati non conformi");
        }
        try {
            if (email == null) {
                Docente docente = new Docente(dati.getNome(), dati.getCognome(), dati.getEmail());
                if (archivio.trovaDocente(docente.getEmail()).isPresent()) {
                    return errore("E-mail già assegnata a un docente.");
                }
                archivio.applica(new Variazione.InserisciDocente(docente));
            } else {
                if (!archivio.trovaDocente(email).isPresent()) {
                    return errore("Docente inesistente.");
                }
                archivio.applica(new Variazione.AggiornaDocente(email, dati));
            }
            return new Esito<>(Esito.Stato.SUCCESSO, "Docente salvato.", null);
        } catch (IllegalArgumentException errore) {
            return errore("Dati non conformi");
        }
    }

    /**
     * @brief Prepara l'eliminazione dell'entità selezionata.
     *
     * Verifica che l'aula o il docente esistano e che non abbiano attività
     * in corso né prenotazioni concluse ancora presenti nell'archivio.
     * Riepiloga le prenotazioni future, anche ricorrenti, senza applicare
     * il limite di 24 ore (RF10.5).
     *
     * @param[in] selezione Entità da eliminare.
     * @return Esito contenente il piano di cancellazione da confermare.
     *
     * @post L'archivio non viene modificato.
     */
    public Esito<PianoCancellazione> preparaEliminazione(
            Selezione selezione) {
        if (selezione == null || selezione.getIdPrenotazione() != null
                || selezione.getIdSerie() != null || selezione.getDataDa() != null) {
            return errore("Selezione non valida.");
        }
        Aula aula = null;
        Docente docente = null;
        Integer codice = selezione.getCodiceAula();
        String email = selezione.getEmail();
        if (selezione.getTipo() == Selezione.TipoSelezione.AULA && codice != null && email == null) {
            aula = archivio.trovaAula(codice).orElse(null);
            if (aula == null) {
                return errore("Aula inesistente, cerca un nuovo codice");
            }
        } else if (selezione.getTipo() == Selezione.TipoSelezione.DOCENTE
                && email != null && codice == null) {
            docente = archivio.trovaDocente(email).orElse(null);
            if (docente == null) {
                return errore("Docente inesistente.");
            }
        } else {
            return errore("Selezionare un'aula o un docente.");
        }

        LocalDateTime istante = LocalDateTime.now(clock);
        List<DatiPrenotazione> future = new ArrayList<>();
        boolean concluse = false;
        for (Prenotazione p : archivio.getPrenotazioni()) {
            if (p.getAula() != aula && p.getDocente() != docente) {
                continue;
            }
            if (p.inCorso(istante)) {
                return errore("Attività in svolgimento, impossibile eliminare "
                        + (aula != null ? "l'aula" : "il docente"));
            }
            if (p.conclusa(istante)) {
                concluse = true;
            } else {
                future.add(DatiPrenotazione.convertiInDati(p));
            }
        }
        if (concluse) {
            return errore("Attendere il completamento dell'aggiornamento dello storico.");
        }
        future.sort(Comparator.comparing(DatiPrenotazione::getData)
                .thenComparing(DatiPrenotazione::getOraInizio)
                .thenComparingLong(DatiPrenotazione::getIdPrenotazione));
        PianoCancellazione piano = new PianoCancellazione(selezione, istante, future,
                aula == null ? null : DatiAula.convertiInDati(aula),
                docente == null ? null : DatiDocente.convertiInDati(docente));
        return new Esito<>(Esito.Stato.SUCCESSO, "Eliminazione da confermare.", piano);
    }

    /**
     * @brief Elimina l'entità indicata nel piano di cancellazione
     * confermato.
     *
     * Verifica nuovamente la validità del piano e l'assenza di attività
     * in corso o concluse ancora presenti nell'archivio. Se il riepilogo
     * è cambiato, richiede una nuova preparazione senza eliminare dati.
     *
     * @param[in] piano Piano di cancellazione da eseguire.
     * @return Esito dell'eliminazione.
     *
     * @post Se l'operazione termina correttamente, l'entità e le relative
     * prenotazioni future sono rimosse dall'archivio.
     */
    public Esito<Void> elimina(PianoCancellazione piano) {
        if (piano == null || piano.getIstanteRichiesta() == null) {
            return errore("Piano di cancellazione mancante o incompleto.");
        }
        Esito<PianoCancellazione> verifica = preparaEliminazione(piano.getSelezione());
        if (verifica.getStato() != Esito.Stato.SUCCESSO) {
            return errore(verifica.getMessaggio());
        }
        PianoCancellazione attuale = verifica.getValore();
        if (!stessoPiano(piano, attuale)) {
            return errore("Il riepilogo è cambiato. Richiedere nuovamente l'eliminazione.");
        }

        List<Long> id = new ArrayList<>();
        for (DatiPrenotazione p : attuale.getPrenotazioni()) {
            id.add(p.getIdPrenotazione());
        }
        try {
            archivio.applica(new Variazione.EliminaAnagrafica(attuale.getSelezione(), id));
            return new Esito<>(Esito.Stato.SUCCESSO, "Eliminazione completata.", null);
        } catch (IllegalArgumentException errore) {
            return errore("Eliminazione non riuscita. Aggiornare il riepilogo.");
        }
    }

    /**
     * @brief Verifica se esiste un'altra aula con lo stesso nome,
     * edificio e piano.
     *
     * Il confronto testuale ignora maiuscole, minuscole e spazi
     * iniziali e finali. La capienza non partecipa al confronto.
     *
     * @param[in] codice Codice dell'aula da escludere dal confronto,
     * oppure null in caso di inserimento.
     * @param[in] dati Dati dell'aula da verificare.
     * @return true se esiste un'aula duplicata, false altrimenti.
     */
    private boolean aulaDuplicata(Integer codice, DatiAula dati) {
        if (dati.getNome() == null || dati.getEdificio() == null) {
            return false;
        }
        for (Aula aula : archivio.getAule()) {
            if ((codice == null || aula.getCodice() != codice)
                    && aula.getNome().trim().equalsIgnoreCase(dati.getNome().trim())
                    && aula.getEdificio().trim().equalsIgnoreCase(dati.getEdificio().trim())
                    && aula.getPiano() == dati.getPiano()) {
                return true;
            }
        }
        return false;
    }

    /** @brief Riconosce un criterio testuale omesso. */
    private static boolean vuoto(String testo) {
        return testo == null || testo.trim().isEmpty();
    }

    /** @brief Cerca una parte del testo ignorando maiuscole e minuscole. */
    private static boolean contiene(String testo, String criterio) {
        return vuoto(criterio)
                || testo.toLowerCase(Locale.ROOT).contains(criterio.trim().toLowerCase(Locale.ROOT));
    }

    /**
     * @brief Confronta i dati dei due riepiloghi di eliminazione.
     *
     * L'istante di preparazione viene escluso dal confronto poiché
     * il piano viene ricostruito al momento della conferma.
     *
     * @param[in] a Piano originariamente presentato al Segretario.
     * @param[in] b Piano ricostruito allo stato attuale dell'archivio.
     * @return true se l'entità e le prenotazioni interessate
     * coincidono, false altrimenti.
     */
    private static boolean stessoPiano(PianoCancellazione a,
                                       PianoCancellazione b) {
        return Objects.equals(a.getAula(), b.getAula())
                && Objects.equals(a.getDocente(), b.getDocente())
                && a.getPrenotazioni().equals(b.getPrenotazioni());
    }

    /** @brief Restituisce un esito negativo senza dati associati. */
    private static <T> Esito<T> errore(String messaggio) {
        return new Esito<>(Esito.Stato.ERRORE, messaggio, null);
    }
}