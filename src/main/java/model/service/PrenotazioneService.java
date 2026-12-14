/**
 * @file PrenotazioneService.java
 * @brief Contiene il service che coordina le operazioni sulle prenotazioni.
 *
 * @author Gruppo 22
 * @date 2026-12-07
 * @version 0.1
 */

package model.service;

import model.domain.aule.Aula;
import model.domain.docenti.Docente;
import model.domain.prenotazioni.Prenotazione;
import model.domain.prenotazioni.SeriePrenotazioni;
import persistence.archiviooperativo.Variazione;
import persistence.archiviooperativo.Archivio;
import model.dto.DatiPrenotazione;
import model.dto.Esito;
import model.dto.FiltroPrenotazioni;
import model.dto.ModificaPrenotazione;
import model.dto.PianoCancellazione;
import model.dto.Richiesta;
import model.dto.Riepilogo;
import model.dto.Selezione;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @brief Gestisce la ricerca, la verifica, la registrazione, la modifica
 * e la cancellazione delle prenotazioni.
 *
 * @invariant I controlli di disponibilità dell'aula e del docente sono
 * effettuati tramite DisponibilitaService.
 * @invariant Le verifiche temporali utilizzano il Clock ricevuto
 * dal costruttore.
 * @invariant La verifica di una richiesta non modifica l'archivio.
 */
public class PrenotazioneService {

    private final Archivio archivio;
    private final DisponibilitaService disponibilita;
    private final Clock clock;

    /**
     * @brief Crea il service con lo stato condiviso e i componenti
     * necessari per le verifiche.
     *
     * @param[in] archivio Archivio condiviso dell'applicazione.
     * @param[in] disponibilita Service per i controlli di disponibilità.
     * @param[in] clock Riferimento temporale usato nelle verifiche.
     *
     * @pre I parametri ricevuti sono valorizzati.
     * @post Se la costruzione termina correttamente, il service conserva
     * i riferimenti ricevuti.
     */
    public PrenotazioneService(Archivio archivio,
                               DisponibilitaService disponibilita,
                               Clock clock) {
        this.archivio = Objects.requireNonNull(archivio, "archivio");
        this.disponibilita = Objects.requireNonNull(disponibilita, "disponibilita");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /**
     * @brief Cerca le prenotazioni non concluse applicando i filtri
     * relativi all'aula e/o al docente.
     *
     * Il docente è identificato mediante e-mail. I risultati sono ordinati
     * per data e ora di inizio e mostrano i dati aggiornati delle entità
     * associate.
     *
     * @param[in] filtro Filtri da applicare alla ricerca.
     * @return Esito contenente l'elenco delle prenotazioni trovate.
     *
     * @pre Il filtro è valorizzato.
     * @post I risultati rispettano i filtri e sono ordinati per data
     * e ora di inizio.
     * @post La ricerca non modifica l'archivio.
     */
    public Esito<List<DatiPrenotazione>> cerca(
            FiltroPrenotazioni filtro) {
        if (filtro == null) {
            return errore("Filtro prenotazioni mancante.");
        }
        LocalDateTime ora = LocalDateTime.now(clock);
        List<DatiPrenotazione> risultati = new ArrayList<>();
        Integer codice = filtro.getCodiceAula();
        String email = filtro.getEmail();
        for (Prenotazione p : archivio.getPrenotazioni()) {
            if (!p.conclusa(ora)
                    && (codice == null || codice == p.getAula().getCodice())
                    && (email == null || email.equals(p.getDocente().getEmail()))) {
                risultati.add(DatiPrenotazione.convertiInDati(p));
            }
        }
        ordina(risultati);
        String messaggio = risultati.isEmpty() && email != null && codice == null
                ? "Nessuna prenotazione attiva per questo docente" : "Ricerca completata.";
        return new Esito<>(Esito.Stato.SUCCESSO, messaggio,
                Collections.unmodifiableList(risultati));
    }

    /**
     * @brief Verifica una richiesta di prenotazione e prepara il riepilogo
     * delle occorrenze ammissibili e di quelle escluse.
     *
     * Verifica la validità dei dati e l'esistenza dell'aula e del docente,
     * identificato mediante e-mail. Per le richieste ricorrenti genera le
     * eventuali occorrenze settimanali e controlla, per ciascuna, la
     * validità della data e degli orari, il preavviso minimo di 24 ore
     * e la disponibilità dell'aula e del docente.
     *
     * @param[in] richiesta Dati della richiesta di prenotazione.
     * @return Esito contenente il riepilogo delle occorrenze ammissibili
     * ed escluse, con date e motivazioni.
     *
     * @pre La richiesta è valorizzata.
     * @post Il riepilogo riporta le occorrenze ammissibili e quelle escluse.
     * @post La verifica non modifica l'archivio.
     */
    public Esito<Riepilogo> verifica(Richiesta richiesta) {
        return valuta(richiesta, null);
    }

    /**
     * @brief Valuta le date candidate mantenendo le esclusioni già comunicate.
     * @param[in] r Richiesta singola o settimanale.
     * @param[in] precedente Riepilogo da rivalutare, oppure null alla prima verifica.
     * @return Esito con le date e i motivi di esclusione, se determinabili.
     */
    private Esito<Riepilogo> valuta(Richiesta r, Riepilogo precedente) {
        if (r == null || r.getDataInizio() == null || r.getEmail() == null
                || !Prenotazione.intervalloDiFasceValido(r.getOraInizio(), r.getOraFine())) {
            return errore("Dati non conformi");
        }
        if (!archivio.trovaAula(r.getCodiceAula()).isPresent()
                || !archivio.trovaDocente(r.getEmail()).isPresent()) {
            return errore("Aula o docente inesistente.");
        }
        try {
            Prenotazione.verificaAttivita(r.getTipoAttivita(), r.getDenominazioneAttivita());
        } catch (IllegalArgumentException errore) {
            return errore("Dati non conformi");
        }

        LocalDate data = r.getDataInizio();
        LocalDate ultima = data;
        DayOfWeek giorno = r.getGiornoSettimana();
        if (r.isRicorrente()) {
            ultima = r.getDataFine();
            if (giorno == null || giorno == DayOfWeek.SATURDAY || giorno == DayOfWeek.SUNDAY
                    || ultima == null || ultima.isBefore(data)) {
                return errore("Dati non conformi");
            }
            data = data.with(TemporalAdjusters.nextOrSame(giorno));
        } else if (giorno != null || r.getDataFine() != null) {
            return errore("Dati non conformi");
        }
        if (data.isAfter(ultima)) {
            return errore("Il periodo non contiene il giorno selezionato.");
        }

        LocalDateTime ora = LocalDateTime.now(clock);
        List<LocalDate> ammesse = new ArrayList<>();
        Map<LocalDate, String> escluse = new LinkedHashMap<>();
        while (!data.isAfter(ultima)) {
            String motivo = precedente == null ? null : precedente.getDateEscluse().get(data);
            if (motivo == null) {
                motivo = motivoEsclusione(r, data, ora);
            }
            if (motivo == null) {
                ammesse.add(data);
            } else {
                escluse.put(data, motivo);
            }
            if (ultima.toEpochDay() - data.toEpochDay() < 7) {
                break;
            }
            data = data.plusWeeks(1);
        }
        Riepilogo risultato = new Riepilogo(r, ammesse, escluse);
        if (ammesse.isEmpty()) {
            String messaggio = r.isRicorrente() ? "Nessuna occorrenza ammissibile."
                    : escluse.get(r.getDataInizio());
            return new Esito<>(Esito.Stato.ERRORE, messaggio, risultato);
        }
        return new Esito<>(Esito.Stato.SUCCESSO, "Riepilogo da confermare.", risultato);
    }

    /**
     * @brief Rivaluta i vincoli applicativi e conferma la registrazione
     * delle occorrenze ammissibili.
     *
     * Se il riepilogo è ancora valido, registra le sole occorrenze
     * ammissibili e assegna gli identificativi necessari. Se il piano
     * è cambiato, restituisce il riepilogo aggiornato e richiede una nuova
     * conferma prima della registrazione.
     *
     * @param[in] riepilogo Riepilogo da confermare.
     * @return Esito contenente il riepilogo aggiornato o il risultato
     * della registrazione.
     *
     * @pre Il riepilogo è valorizzato.
     * @post Se il piano è confermabile e non è cambiato, le occorrenze
     * ammissibili sono registrate con i relativi identificativi.
     * @post Se il piano è cambiato, viene restituito il riepilogo aggiornato
     * senza registrare le occorrenze prima di una nuova conferma.
     */
    public Esito<Riepilogo> conferma(Riepilogo riepilogo) {
        if (riepilogo == null || riepilogo.getDateAmmissibili().isEmpty()) {
            return errore("Nessuna prenotazione da confermare.");
        }
        Richiesta r = riepilogo.getRichiesta();
        Esito<Riepilogo> verifica = valuta(r, riepilogo);
        if (verifica.getStato() != Esito.Stato.SUCCESSO) {
            return verifica;
        }
        Riepilogo attuale = verifica.getValore();
        if (!attuale.equals(riepilogo)) {
            return new Esito<>(Esito.Stato.RICONFERMA,
                    "Le date sono cambiate. Confermare il nuovo riepilogo.", attuale);
        }

        Aula aula = archivio.trovaAula(r.getCodiceAula()).orElse(null);
        Docente docente = archivio.trovaDocente(r.getEmail()).orElse(null);
        if (aula == null || docente == null) {
            return errore("Aula o docente inesistente.");
        }
        try {
            SeriePrenotazioni serie = null;
            if (r.isRicorrente()) {
                serie = new SeriePrenotazioni(archivio.assegnaIdSerie(), r.getGiornoSettimana(),
                        r.getDataInizio(), r.getDataFine(), r.getOraInizio(), r.getOraFine());
            }
            List<Prenotazione> gruppo = new ArrayList<>();
            for (LocalDate data : attuale.getDateAmmissibili()) {
                gruppo.add(new Prenotazione(archivio.assegnaIdPrenotazione(), aula, docente,
                        r.getTipoAttivita(), r.getDenominazioneAttivita(), data,
                        r.getOraInizio(), r.getOraFine(), serie));
            }
            archivio.applica(new Variazione.InserisciPrenotazioni(serie, gruppo));
        } catch (ArithmeticException | IllegalStateException errore) {
            return errore("Identificativi esauriti.");
        } catch (IllegalArgumentException errore) {
            return errore("Impossibile registrare le prenotazioni.");
        }
        return new Esito<>(Esito.Stato.SUCCESSO, "Registrazione completata.", attuale);
    }

    /**
     * @brief Modifica esclusivamente l'aula, il tipo e la denominazione
     * dell'attività di una prenotazione non ancora iniziata.
     *
     * Verifica la validità dei nuovi dati e l'assenza di sovrapposizioni.
     * Mantiene invariati docente, data, orari ed eventuale serie di
     * appartenenza, senza modificare le altre occorrenze.
     *
     * @param[in] idPrenotazione Identificativo della prenotazione da modificare.
     * @param[in] dati Nuovi dati ammessi per la prenotazione.
     * @return Esito dell'operazione.
     *
     * @pre La prenotazione identificata esiste e non è ancora iniziata.
     * @pre I dati ricevuti rispettano i vincoli previsti per la modifica.
     * @post Se l'operazione riesce, sono aggiornati solo aula, tipo
     * e denominazione dell'attività.
     * @post Docente, data, orari, serie di appartenenza e altre occorrenze
     * restano invariati.
     */
    public Esito<Void> modifica(long idPrenotazione,
                                ModificaPrenotazione dati) {
        Prenotazione p = archivio.trovaPrenotazione(idPrenotazione).orElse(null);
        if (p == null) {
            return errore("Prenotazione inesistente.");
        }
        LocalDateTime ora = LocalDateTime.now(clock);
        if (p.iniziata(ora)) {
            return errore("La prenotazione è già iniziata.");
        }
        if (dati == null || !archivio.trovaAula(dati.getCodiceAula()).isPresent()) {
            return errore("Dati non conformi");
        }
        if (dati.getCodiceAula() != p.getAula().getCodice()
                && !disponibilita.aulaDisponibile(dati.getCodiceAula(),
                        p.getData().atTime(p.getOraInizio()),
                        p.getData().atTime(p.getOraFine()), idPrenotazione)) {
            return errore("Aula già prenotata");
        }
        try {
            archivio.applica(new Variazione.ModificaPrenotazione(idPrenotazione, dati, ora));
            return new Esito<>(Esito.Stato.SUCCESSO, "Prenotazione modificata.", null);
        } catch (IllegalArgumentException errore) {
            return errore("Dati non conformi");
        }
    }

    /**
     * @brief Individua le prenotazioni interessate dalla richiesta
     * e prepara il riepilogo di quelle cancellabili.
     *
     * Distingue tra prenotazione singola, singola occorrenza e occorrenze
     * future di una serie a partire dalla data selezionata. Verifica
     * il preavviso minimo di 24 ore al momento della richiesta.
     *
     * @param[in] selezione Prenotazioni o occorrenze selezionate.
     * @return Esito contenente il riepilogo delle prenotazioni cancellabili.
     *
     * @pre La selezione è valorizzata.
     * @post Il riepilogo indica le prenotazioni interessate e cancellabili.
     * @post La preparazione del riepilogo non modifica l'archivio.
     */
    public Esito<PianoCancellazione> preparaCancellazione(
            Selezione selezione) {
        return preparaPiano(selezione, LocalDateTime.now(clock));
    }

    /**
     * @brief Ricostruisce l'intera selezione usando l'istante originario (RF9.5).
     * @param[in] s Prenotazione oppure serie da una data inclusa.
     * @param[in] richiesta Istante in cui è stata richiesta la cancellazione.
     * @return Piano completo o errore se anche una sola data viola il preavviso.
     */
    private Esito<PianoCancellazione> preparaPiano(Selezione s, LocalDateTime richiesta) {
        if (s == null || s.getCodiceAula() != null || s.getEmail() != null) {
            return errore("Selezione non valida.");
        }
        boolean singola = s.getTipo() == Selezione.TipoSelezione.PRENOTAZIONE
                && s.getIdPrenotazione() != null && s.getIdSerie() == null && s.getDataDa() == null;
        boolean serie = s.getTipo() == Selezione.TipoSelezione.SERIE_DA_DATA
                && s.getIdSerie() != null && s.getDataDa() != null && s.getIdPrenotazione() == null;
        if (!singola && !serie) {
            return errore("Selezione non valida.");
        }
        List<DatiPrenotazione> scelte = new ArrayList<>();
        for (Prenotazione p : archivio.getPrenotazioni()) {
            if (singola) {
                if (p.getIdPrenotazione() != s.getIdPrenotazione()) {
                    continue;
                }
            } else if (p.iniziata(richiesta) || p.getData().isBefore(s.getDataDa())
                    || !s.getIdSerie().equals(p.getSerie().map(SeriePrenotazioni::getIdSerie)
                            .orElse(null))) {
                continue;
            }
            if (!preavvisoValido(richiesta, p.getData().atTime(p.getOraInizio()))) {
                return errore("Impossibile cancellare la prenotazione, mancano meno di 24 ore all’attività");
            }
            scelte.add(DatiPrenotazione.convertiInDati(p));
        }
        if (scelte.isEmpty()) {
            return errore("Nessuna prenotazione da cancellare.");
        }
        ordina(scelte);
        PianoCancellazione piano = new PianoCancellazione(s, richiesta, scelte, null, null);
        return new Esito<>(Esito.Stato.SUCCESSO, "Cancellazione da confermare.", piano);
    }

    /**
     * @brief Applica il piano confermato dopo averne verificato la coerenza.
     *
     * Rimuove dall'archivio operativo esclusivamente le prenotazioni
     * interessate e ammissibili alla cancellazione. Non modifica le altre
     * prenotazioni e non genera voci nello storico.
     * Il preavviso viene rivalutato rispetto alla richiesta originaria.
     * Alla conferma nessuna prenotazione del piano deve essere iniziata.
     *
     * @param[in] piano Piano di cancellazione confermato.
     * @return Esito dell'operazione.
     *
     * @pre Il piano è valorizzato e confermato.
     * @post Se l'operazione riesce, sono rimosse solo le prenotazioni
     * previste dal piano e ammissibili alla cancellazione.
     * @post Le prenotazioni estranee al piano restano invariate.
     * @post Non vengono generate voci nello storico.
     */
    public Esito<Void> cancella(PianoCancellazione piano) {
        LocalDateTime ora = LocalDateTime.now(clock);
        if (piano == null || piano.getIstanteRichiesta() == null
                || piano.getIstanteRichiesta().isAfter(ora)) {
            return errore("Piano di cancellazione non valido.");
        }
        Esito<PianoCancellazione> verifica = preparaPiano(
                piano.getSelezione(), piano.getIstanteRichiesta());
        if (verifica.getStato() != Esito.Stato.SUCCESSO) {
            return errore(verifica.getMessaggio());
        }
        if (!piano.equals(verifica.getValore())) {
            return errore("Il riepilogo è cambiato. Ripetere la richiesta.");
        }
        List<Long> id = new ArrayList<>();
        for (DatiPrenotazione p : piano.getPrenotazioni()) {
            if (!p.getData().atTime(p.getOraInizio()).isAfter(ora)) {
                return errore("Una delle prenotazioni è già iniziata.");
            }
            id.add(p.getIdPrenotazione());
        }
        try {
            archivio.applica(new Variazione.RimuoviPrenotazioni(id));
            return new Esito<>(Esito.Stato.SUCCESSO, "Cancellazione completata.", null);
        } catch (IllegalArgumentException errore) {
            return errore("Cancellazione non riuscita. Aggiornare il riepilogo.");
        }
    }

    /** @brief Restituisce il primo vincolo violato dalla data, oppure null. */
    private String motivoEsclusione(Richiesta r, LocalDate data, LocalDateTime ora) {
        LocalDateTime inizio = data.atTime(r.getOraInizio());
        if (!inizio.isAfter(ora)) {
            return "Impossibile effettuare una prenotazione nel passato.";
        }
        if (!disponibilita.intervalloValido(data, r.getOraInizio(), r.getOraFine())) {
            return "Giornata non prenotabile.";
        }
        LocalDateTime fine = data.atTime(r.getOraFine());
        if (!preavvisoValido(ora, inizio)) {
            return "Mancano meno di 24 ore all’inizio dell’attività.";
        }
        if (!disponibilita.aulaDisponibile(r.getCodiceAula(), inizio, fine, null)) {
            return "Aula già prenotata";
        }
        if (!disponibilita.docenteDisponibile(r.getEmail(), inizio, fine, null)) {
            return "Docente già impegnato.";
        }
        return null;
    }

    /** @brief Verifica almeno 24 ore effettive nel fuso dell'orologio. */
    private boolean preavvisoValido(LocalDateTime istante, LocalDateTime inizio) {
        return !inizio.atZone(clock.getZone()).isBefore(istante.atZone(clock.getZone()).plusHours(24));
    }

    /** @brief Ordina cronologicamente, usando l'ID a parità di orario. */
    private static void ordina(List<DatiPrenotazione> dati) {
        dati.sort(Comparator.comparing(DatiPrenotazione::getData)
                .thenComparing(DatiPrenotazione::getOraInizio)
                .thenComparingLong(DatiPrenotazione::getIdPrenotazione));
    }

    /** @brief Restituisce un esito negativo senza dati associati. */
    private static <T> Esito<T> errore(String messaggio) {
        return new Esito<>(Esito.Stato.ERRORE, messaggio, null);
    }
}