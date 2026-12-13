/**
 * @file ArchivioService.java
 * @brief Contiene il service che coordina persistenza e ciclo di vita
 * dell'applicazione.
 *
 * @author Gruppo 22
 * @date 2026-12-07
 * @version 0.1
 */

package model.service;

import persistence.archiviooperativo.Archivio;
import model.dto.Esito;
import persistence.archiviooperativo.PersistenzaArchivio;
import java.io.UncheckedIOException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Objects;
import java.util.Optional;

/**
 * @brief Coordina caricamento, salvataggio, avvio e richiesta di chiusura
 * dell'applicazione.
 *
 * @invariant I dati caricati sostituiscono lo stato corrente solo dopo
 * essere stati validati.
 * @invariant Solo un archivio validato può essere salvato.
 * @invariant Con archivio operativo, la chiusura richiede il corretto
 * aggiornamento dello storico e il salvataggio dei dati.
 */
public class ArchivioService {

    private static final LocalTime INIZIO_BLOCCO = LocalTime.of(8, 0);
    private static final LocalTime FINE_BLOCCO = LocalTime.of(18, 35);

    private final Archivio archivio;
    private final PersistenzaArchivio persistenzaArchivio;
    private final StoricoService storico;
    private final DisponibilitaService disponibilita;
    private final Clock clock;
    private boolean operativo;

    /**
     * @brief Crea il service con l'archivio condiviso e i componenti
     * necessari alla persistenza, allo storico e al ciclo di vita
     * dell'applicazione.
     *
     * @param[in] archivio Archivio condiviso dell'applicazione.
     * @param[in] persistenzaArchivio Componente per caricare e salvare
     * l'archivio operativo.
     * @param[in] storico Service per aggiornare il ciclo di vita
     * delle prenotazioni.
     * @param[in] disponibilita Service necessario alla gestione
     * delle disponibilità.
     * @param[in] clock Riferimento temporale usato nelle verifiche.
     *
     * @pre I parametri ricevuti sono valorizzati.
     * @post Se la costruzione termina correttamente, il service conserva
     * i riferimenti ricevuti.
     */
    public ArchivioService(Archivio archivio,
                          PersistenzaArchivio persistenzaArchivio,
                          StoricoService storico,
                          DisponibilitaService disponibilita,
                          Clock clock) {
        this.archivio = Objects.requireNonNull(archivio, "archivio");
        this.persistenzaArchivio = Objects.requireNonNull(persistenzaArchivio, "persistenzaArchivio");
        this.storico = Objects.requireNonNull(storico, "storico");
        this.disponibilita = Objects.requireNonNull(disponibilita, "disponibilita");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.operativo = false;
    }

    /**
     * @brief Carica e valida i dati operativi prima di sostituire
     * lo stato corrente.
     *
     * Verifica gli identificativi, l'unicità delle e-mail e la coerenza
     * delle associazioni, i contatori operativi e l'integrità del CSV.
     * Il caricamento manuale non inizializza file mancanti.
     *
     * @return Esito dell'operazione.
     *
     * @post Se il caricamento riesce, lo stato corrente è sostituito
     * con i dati validati.
     * @post Se i dati non sono validi, lo stato corrente non viene
     * sostituito.
     */
    public Esito<Void> carica() {
        return carica(false);
    }

    /**
     * @brief Valida lo stato separatamente prima di ripristinare l'archivio condiviso.
     * @param[in] avvio Consente l'inizializzazione solo durante il primo avvio.
     * @return Esito del caricamento o dell'inizializzazione.
     */
    private Esito<Void> carica(boolean avvio) {
        try {
            Optional<Archivio> salvato = persistenzaArchivio.caricaSePresente();
            if (!salvato.isPresent() && !avvio) {
                return errore("Nessun archivio salvato da caricare.");
            }
            Archivio stato = salvato.orElseGet(Archivio::new);
            stato.verificaIntegrita();

            if (!salvato.isPresent()) {
                Esito<Void> creazione = storico.inizializzaStorico();
                if (creazione.getStato() != Esito.Stato.SUCCESSO) {
                    return creazione;
                }
            }
            Esito<Void> verifica = storico.verificaArchivio(stato);
            if (verifica.getStato() != Esito.Stato.SUCCESSO) {
                return verifica;
            }
            if (!salvato.isPresent()) {
                try {
                    persistenzaArchivio.salva(stato);
                } catch (UncheckedIOException | SecurityException errore) {
                    return errore("Storico creato, salvataggio iniziale fallito. Verificare i file.");
                }
            }
            archivio.ripristina(stato);
            operativo = !avvio;
            return new Esito<>(Esito.Stato.SUCCESSO, "Archivio caricato.", null);
        } catch (UncheckedIOException | SecurityException errore) {
            return errore("Impossibile caricare o inizializzare l'archivio. Verificare i file.");
        } catch (IllegalArgumentException | IllegalStateException errore) {
            return errore("Dati dell'archivio non validi.");
        }
    }

    /**
     * @brief Coordina il salvataggio completo dell'archivio operativo.
     *
     * In caso di errore segnala il problema e mantiene recuperabile
     * l'ultima versione salvata correttamente.
     *
     * @return Esito dell'operazione.
     *
     * @post Se il salvataggio riesce, l'archivio operativo è persistito.
     * @post Se il salvataggio fallisce, l'ultima versione salvata
     * correttamente resta recuperabile.
     */
    public Esito<Void> salva() {
        if (!operativo) {
            return errore("Archivio non disponibile. Salvataggio impedito.");
        }
        try {
            persistenzaArchivio.salva(archivio);
            return new Esito<>(Esito.Stato.SUCCESSO, "Archivio salvato.", null);
        } catch (UncheckedIOException | SecurityException errore) {
            return errore("Salvataggio fallito. Verificare i file e i permessi.");
        } catch (IllegalArgumentException | IllegalStateException errore) {
            return errore("Salvataggio impedito. Archivio non valido.");
        }
    }

    /**
     * @brief Avvia l'applicazione coordinando il caricamento e la
     * validazione dei dati operativi e storici.
     *
     * In assenza di salvataggi inizializza l'archivio e lo storico.
     * Aggiorna il ciclo di vita prima di autorizzare l'uso dei dati.
     *
     * @return Esito dell'operazione.
     *
     * @post Se l'avvio riesce, i dati operativi e storici sono validati
     * e lo storico delle prenotazioni è aggiornato.
     */
    public Esito<Void> avvia() {
        if (operativo) {
            return errore("Archivio già operativo.");
        }
        Esito<Void> caricamento = carica(true);
        if (caricamento.getStato() != Esito.Stato.SUCCESSO) {
            return caricamento;
        }
        Esito<Void> aggiornamento = storico.aggiorna();
        if (aggiornamento.getStato() != Esito.Stato.SUCCESSO) {
            return aggiornamento;
        }
        operativo = true;
        return new Esito<>(Esito.Stato.SUCCESSO, "Avvio completato.", null);
    }

    /**
     * @brief Verifica i vincoli temporali di chiusura e coordina
     * l'aggiornamento dello storico e il salvataggio dei dati.
     *
     * @return Esito dell'operazione e dell'eventuale autorizzazione
     * alla chiusura.
     *
     * @post Con archivio operativo il salvataggio viene tentato anche
     * quando l'orario impedisce la chiusura (RF0.2 e RF0.3).
     * @post Dopo un avvio fallito si verifica solo il vincolo temporale,
     * senza salvare lo stato non disponibile.
     */
    public Esito<Void> richiediChiusura() {
        if (operativo) {
            Esito<Void> aggiornamento = storico.aggiorna();
            Esito<Void> salvataggio = salva();
            if (salvataggio.getStato() != Esito.Stato.SUCCESSO) {
                return salvataggio;
            }
            if (aggiornamento.getStato() != Esito.Stato.SUCCESSO) {
                return aggiornamento;
            }
        }
        LocalDateTime adesso = LocalDateTime.now(clock);
        LocalTime ora = adesso.toLocalTime();
        if (disponibilita.giornoPrenotabile(adesso.toLocalDate())
                && !ora.isBefore(INIZIO_BLOCCO) && ora.isBefore(FINE_BLOCCO)) {
            return errore("Nei giorni prenotabili la chiusura è impedita dalle 08:00 alle 18:35.");
        }
        return new Esito<>(Esito.Stato.SUCCESSO, "Chiusura autorizzata.", null);
    }

    /** @brief Restituisce un esito negativo senza dati associati. */
    private static Esito<Void> errore(String messaggio) {
        return new Esito<>(Esito.Stato.ERRORE, messaggio, null);
    }
}